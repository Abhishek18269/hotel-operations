import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { BehaviorSubject, Observable, catchError, of, tap } from 'rxjs';
import { Dashboard, EntityKind, Guest, HousekeepingTask, Reservation, Room, RoomStatus, RoomType, TaskStatus } from '../models/models';

type Resource = EntityKind | 'reservations' | 'housekeeping-tasks';
type Values = Record<string, unknown>;

interface DemoState {
  'room-types': RoomType[];
  rooms: Room[];
  guests: Guest[];
  reservations: Reservation[];
  'housekeeping-tasks': HousekeepingTask[];
}

/** Uses the REST API when available, or browser-persisted demo data when it is not. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly base = 'http://localhost:8080/api';
  private readonly demoKey = 'stayflow-demo-data-v1';
  private demo?: DemoState;
  readonly dataSource = new BehaviorSubject<'api' | 'demo'>('api');

  constructor(private readonly http: HttpClient) {}

  list<T>(resource: Resource): Observable<T[]> { return this.fallback(this.http.get<T[]>(`${this.base}/${resource}`), () => this.clone(this.state[resource]) as T[]); }
  get<T>(resource: Resource, id: number): Observable<T> { return this.fallback(this.http.get<T>(`${this.base}/${resource}/${id}`), () => this.clone((this.state[resource] as Array<{ id: number }>).find(value => value.id === id)) as T); }
  create<T>(resource: Resource, body: unknown): Observable<T> { return this.fallback(this.http.post<T>(`${this.base}/${resource}`, body), () => this.createDemo(resource, body as Values) as T); }
  update<T>(resource: Resource, id: number, body: unknown): Observable<T> { return this.fallback(this.http.put<T>(`${this.base}/${resource}/${id}`, body), () => this.updateDemo(resource, id, body as Values) as T); }
  delete(resource: Resource, id: number): Observable<void> {
    return this.fallback(this.http.delete<void>(`${this.base}/${resource}/${id}`), () => {
      this.state[resource] = (this.state[resource] as Array<{ id: number }>).filter(value => value.id !== id) as never;
      this.save();
      return undefined;
    });
  }
  dashboard(): Observable<Dashboard> { return this.fallback(this.http.get<Dashboard>(`${this.base}/dashboard`), () => this.demoDashboard()); }
  availability(from: string, to: string): Observable<Room[]> {
    const params = new HttpParams().set('from', from).set('to', to);
    return this.fallback(this.http.get<Room[]>(`${this.base}/rooms/availability`, { params }), () => this.state.rooms
      .filter(room => room.active && room.roomStatus !== 'OUT_OF_SERVICE' && room.roomStatus !== 'CLEANING')
      .filter(room => !this.state.reservations.some(reservation => reservation.roomId === room.id && this.isActive(reservation) && this.overlaps(from, to, reservation.checkInDate, reservation.checkOutDate)))
      .map(room => this.clone(room)));
  }
  reservationAction(id: number, action: 'check-in' | 'check-out' | 'cancel'): Observable<Reservation> { return this.fallback(this.http.post<Reservation>(`${this.base}/reservations/${id}/${action}`, {}), () => this.applyReservationAction(id, action)); }
  roomTypes(): Observable<RoomType[]> { return this.list<RoomType>('room-types'); }
  rooms(): Observable<Room[]> { return this.list<Room>('rooms'); }
  guests(): Observable<Guest[]> { return this.list<Guest>('guests'); }
  reservations(): Observable<Reservation[]> { return this.list<Reservation>('reservations'); }
  tasks(): Observable<HousekeepingTask[]> { return this.list<HousekeepingTask>('housekeeping-tasks'); }

  private fallback<T>(request: Observable<T>, demo: () => T): Observable<T> {
    return request.pipe(
      tap(() => this.dataSource.next('api')),
      catchError(() => {
        this.dataSource.next('demo');
        return of(demo());
      })
    );
  }

  private createDemo(resource: Resource, values: Values): unknown {
    const state = this.state;
    let created: RoomType | Room | Guest | Reservation | HousekeepingTask;
    switch (resource) {
      case 'room-types':
        created = { id: this.nextId(state['room-types']), typeName: String(values['typeName'] ?? '').trim(), description: this.text(values['description']), baseRate: this.number(values['baseRate']), maxOccupancy: this.number(values['maxOccupancy']) };
        state['room-types'].push(created);
        break;
      case 'rooms': {
        const type = this.roomType(this.number(values['roomTypeId']));
        created = { id: this.nextId(state.rooms), roomNumber: String(values['roomNumber'] ?? '').trim(), floor: this.number(values['floor']), roomTypeId: type.id, roomTypeName: type.typeName, roomStatus: (values['roomStatus'] as RoomStatus) ?? 'READY', active: values['active'] !== false };
        state.rooms.push(created);
        break;
      }
      case 'guests':
        created = { id: this.nextId(state.guests), guestCode: String(values['guestCode'] ?? '').trim(), fullName: String(values['fullName'] ?? '').trim(), phone: this.text(values['phone']), email: this.text(values['email']), address: this.text(values['address']), identityType: String(values['identityType'] ?? 'Passport'), identityReference: String(values['identityReference'] ?? '').trim() };
        state.guests.push(created);
        break;
      case 'reservations':
        created = this.reservationFrom(values, this.nextId(state.reservations));
        state.reservations.push(created);
        break;
      default:
        created = this.taskFrom(values, this.nextId(state['housekeeping-tasks']));
        state['housekeeping-tasks'].push(created);
        this.recalculateRoom(created.roomId);
    }
    this.save();
    return this.clone(created);
  }

  private updateDemo(resource: Resource, id: number, values: Values): unknown {
    const state = this.state;
    const index = (state[resource] as Array<{ id: number }>).findIndex(value => value.id === id);
    if (index < 0) throw new Error('This record is no longer available.');
    let updated: RoomType | Room | Guest | Reservation | HousekeepingTask;
    switch (resource) {
      case 'room-types':
        updated = { ...state['room-types'][index], ...values, id, baseRate: this.number(values['baseRate']), maxOccupancy: this.number(values['maxOccupancy']), description: this.text(values['description']) } as RoomType;
        state['room-types'][index] = updated;
        state.rooms = state.rooms.map(room => room.roomTypeId === id ? { ...room, roomTypeName: (updated as RoomType).typeName } : room);
        break;
      case 'rooms': {
        const type = this.roomType(this.number(values['roomTypeId']));
        updated = { ...state.rooms[index], ...values, id, floor: this.number(values['floor']), roomTypeId: type.id, roomTypeName: type.typeName, active: values['active'] !== false } as Room;
        state.rooms[index] = updated;
        break;
      }
      case 'guests':
        updated = { ...state.guests[index], ...values, id, phone: this.text(values['phone']), email: this.text(values['email']), address: this.text(values['address']) } as Guest;
        state.guests[index] = updated;
        break;
      case 'reservations':
        updated = this.reservationFrom({ ...state.reservations[index], ...values }, id);
        state.reservations[index] = updated;
        break;
      default:
        updated = this.taskFrom({ ...state['housekeeping-tasks'][index], ...values }, id);
        state['housekeeping-tasks'][index] = updated;
        this.recalculateRoom(updated.roomId);
    }
    this.save();
    return this.clone(updated);
  }

  private applyReservationAction(id: number, action: 'check-in' | 'check-out' | 'cancel'): Reservation {
    const reservation = this.state.reservations.find(value => value.id === id);
    if (!reservation) throw new Error('Reservation not found.');
    const room = this.room(reservation.roomId);
    if (action === 'check-in') { reservation.bookingStatus = 'CHECKED_IN'; room.roomStatus = 'OCCUPIED'; }
    if (action === 'check-out') {
      reservation.bookingStatus = 'CHECKED_OUT';
      room.roomStatus = 'CLEANING';
      const task = this.state['housekeeping-tasks'].find(value => value.reservationId === id && value.taskType === 'CLEANING');
      if (task) { task.taskStatus = 'PENDING'; task.taskDate = this.today(); }
      else this.state['housekeeping-tasks'].push({ id: this.nextId(this.state['housekeeping-tasks']), roomId: room.id, roomNumber: room.roomNumber, reservationId: reservation.id, reservationNumber: reservation.reservationNumber, taskDate: this.today(), taskType: 'CLEANING', assignedTo: '', taskStatus: 'PENDING', remarks: `Checkout cleaning for ${reservation.reservationNumber}` });
    }
    if (action === 'cancel') reservation.bookingStatus = 'CANCELLED';
    this.save();
    return this.clone(reservation);
  }

  private reservationFrom(values: Values, id: number): Reservation {
    const room = this.room(this.number(values['roomId']));
    const guest = this.guest(this.number(values['guestId']));
    const checkInDate = String(values['checkInDate']);
    const checkOutDate = String(values['checkOutDate']);
    const nights = this.nights(checkInDate, checkOutDate);
    const nightlyRate = this.roomType(room.roomTypeId).baseRate;
    return { id, reservationNumber: String(values['reservationNumber'] ?? `RES-${1000 + id}`).trim(), guestId: guest.id, guestName: guest.fullName, roomId: room.id, roomNumber: room.roomNumber, checkInDate, checkOutDate, guestCount: this.number(values['guestCount']), bookingStatus: (values['bookingStatus'] as Reservation['bookingStatus']) ?? 'CONFIRMED', nightlyRate, nights, totalAmount: nightlyRate * nights };
  }

  private taskFrom(values: Values, id: number): HousekeepingTask {
    const room = this.room(this.number(values['roomId']));
    const reservationId = this.optionalNumber(values['reservationId']);
    const reservation = reservationId ? this.state.reservations.find(value => value.id === reservationId) : undefined;
    return { id, roomId: room.id, roomNumber: room.roomNumber, reservationId, reservationNumber: reservation?.reservationNumber, taskDate: String(values['taskDate'] ?? this.today()), taskType: String(values['taskType'] ?? 'CLEANING'), assignedTo: this.text(values['assignedTo']), taskStatus: (values['taskStatus'] as TaskStatus) ?? 'PENDING', remarks: this.text(values['remarks']) };
  }

  private demoDashboard(): Dashboard {
    const rooms = this.state.rooms;
    return { rooms: rooms.length, readyRooms: rooms.filter(room => room.roomStatus === 'READY').length, occupiedRooms: rooms.filter(room => room.roomStatus === 'OCCUPIED').length, cleaningRooms: rooms.filter(room => room.roomStatus === 'CLEANING').length, activeReservations: this.state.reservations.filter(reservation => this.isActive(reservation)).length, pendingHousekeepingTasks: this.state['housekeeping-tasks'].filter(task => task.taskStatus === 'PENDING' || task.taskStatus === 'IN_PROGRESS').length, roomsRequiringCleaning: this.clone(rooms.filter(room => room.roomStatus === 'CLEANING')) };
  }

  private recalculateRoom(roomId: number): void {
    const room = this.state.rooms.find(value => value.id === roomId);
    const hasOpenTask = this.state['housekeeping-tasks'].some(task => task.roomId === roomId && (task.taskStatus === 'PENDING' || task.taskStatus === 'IN_PROGRESS'));
    if (room && room.roomStatus === 'CLEANING' && !hasOpenTask) room.roomStatus = 'READY';
  }

  private get state(): DemoState {
    if (!this.demo) {
      try { const saved = localStorage.getItem(this.demoKey); this.demo = saved ? JSON.parse(saved) as DemoState : this.seed(); }
      catch { this.demo = this.seed(); }
    }
    return this.demo;
  }
  private save(): void { localStorage.setItem(this.demoKey, JSON.stringify(this.state)); }
  private roomType(id: number): RoomType { const type = this.state['room-types'].find(value => value.id === id); if (!type) throw new Error('Choose a valid room type.'); return type; }
  private room(id: number): Room { const room = this.state.rooms.find(value => value.id === id); if (!room) throw new Error('Choose a valid room.'); return room; }
  private guest(id: number): Guest { const guest = this.state.guests.find(value => value.id === id); if (!guest) throw new Error('Choose a valid guest.'); return guest; }
  private nextId(items: Array<{ id: number }>): number { return Math.max(0, ...items.map(item => item.id)) + 1; }
  private number(value: unknown): number { return Number(value) || 0; }
  private optionalNumber(value: unknown): number | undefined { const result = Number(value); return Number.isFinite(result) && result > 0 ? result : undefined; }
  private text(value: unknown): string | undefined { const text = String(value ?? '').trim(); return text || undefined; }
  private isActive(reservation: Reservation): boolean { return reservation.bookingStatus === 'CONFIRMED' || reservation.bookingStatus === 'CHECKED_IN'; }
  private overlaps(from: string, to: string, checkIn: string, checkOut: string): boolean { return checkIn < to && checkOut > from; }
  private nights(from: string, to: string): number { const start = new Date(`${from}T00:00:00`).getTime(); const end = new Date(`${to}T00:00:00`).getTime(); return Math.max(1, Math.round((end - start) / 86_400_000)); }
  private clone<T>(value: T): T { return JSON.parse(JSON.stringify(value)) as T; }
  private today(offset = 0): string { const date = new Date(); date.setDate(date.getDate() + offset); return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`; }

  private seed(): DemoState {
    const roomTypes: RoomType[] = [
      { id: 1, typeName: 'Standard Queen', description: 'Comfortable queen room with a workspace', baseRate: 2700, maxOccupancy: 2 },
      { id: 2, typeName: 'Deluxe King', description: 'King bed and city-view seating area', baseRate: 4200, maxOccupancy: 2 },
      { id: 3, typeName: 'Family Suite', description: 'Two-room suite for families and groups', baseRate: 6500, maxOccupancy: 4 }
    ];
    const rooms: Room[] = [
      { id: 1, roomNumber: '101', floor: 1, roomTypeId: 1, roomTypeName: 'Standard Queen', roomStatus: 'READY', active: true },
      { id: 2, roomNumber: '102', floor: 1, roomTypeId: 2, roomTypeName: 'Deluxe King', roomStatus: 'OCCUPIED', active: true },
      { id: 3, roomNumber: '201', floor: 2, roomTypeId: 3, roomTypeName: 'Family Suite', roomStatus: 'CLEANING', active: true },
      { id: 4, roomNumber: '202', floor: 2, roomTypeId: 2, roomTypeName: 'Deluxe King', roomStatus: 'READY', active: true }
    ];
    const guests: Guest[] = [
      { id: 1, guestCode: 'GST-001', fullName: 'Aarav Sharma', phone: '+91 90000 00001', email: 'aarav@example.test', address: 'Mumbai', identityType: 'Passport', identityReference: 'P-10001' },
      { id: 2, guestCode: 'GST-002', fullName: 'Maya Iyer', phone: '+91 90000 00002', email: 'maya@example.test', address: 'Bengaluru', identityType: 'National ID', identityReference: 'ID-10002' },
      { id: 3, guestCode: 'GST-003', fullName: 'Rohan Kapoor', phone: '+91 90000 00003', email: 'rohan@example.test', address: 'Delhi', identityType: 'Driver Licence', identityReference: 'DL-10003' }
    ];
    const reservations: Reservation[] = [
      { id: 1, reservationNumber: 'RES-2001', guestId: 1, guestName: 'Aarav Sharma', roomId: 2, roomNumber: '102', checkInDate: this.today(-1), checkOutDate: this.today(2), guestCount: 2, bookingStatus: 'CHECKED_IN', nightlyRate: 4200, nights: 3, totalAmount: 12600 },
      { id: 2, reservationNumber: 'RES-2002', guestId: 2, guestName: 'Maya Iyer', roomId: 3, roomNumber: '201', checkInDate: this.today(-4), checkOutDate: this.today(-1), guestCount: 3, bookingStatus: 'CHECKED_OUT', nightlyRate: 6500, nights: 3, totalAmount: 19500 },
      { id: 3, reservationNumber: 'RES-2003', guestId: 3, guestName: 'Rohan Kapoor', roomId: 1, roomNumber: '101', checkInDate: this.today(5), checkOutDate: this.today(7), guestCount: 1, bookingStatus: 'CONFIRMED', nightlyRate: 2700, nights: 2, totalAmount: 5400 }
    ];
    return { 'room-types': roomTypes, rooms, guests, reservations, 'housekeeping-tasks': [{ id: 1, roomId: 3, roomNumber: '201', reservationId: 2, reservationNumber: 'RES-2002', taskDate: this.today(), taskType: 'CLEANING', assignedTo: 'Priya Nair', taskStatus: 'PENDING', remarks: 'Checkout cleaning and inspection' }] };
  }
}
