import { Component, OnInit } from '@angular/core';
import { CurrencyPipe, NgFor, NgIf } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { Guest, Reservation, Room, RoomType } from '../../models/models';

@Component({ selector: 'app-reservations', standalone: true, imports: [NgIf, NgFor, CurrencyPipe, ReactiveFormsModule], templateUrl: './reservations.component.html' })
export class ReservationsComponent implements OnInit {
  guests: Guest[] = []; rooms: Room[] = []; roomTypes: RoomType[] = []; availableRooms: Room[] = []; reservations: Reservation[] = [];
  editingId?: number; error = ''; success = ''; searched = false;
  form: FormGroup = this.fb.group({ reservationNumber: ['RES-', Validators.required], guestId: ['', Validators.required], roomId: ['', Validators.required], checkInDate: ['', Validators.required], checkOutDate: ['', Validators.required], guestCount: [1, [Validators.required, Validators.min(1)]], bookingStatus: ['CONFIRMED'] });
  constructor(private readonly fb: FormBuilder, private readonly api: ApiService) {}
  ngOnInit(): void { this.load(); }
  load(): void { this.api.guests().subscribe(x => this.guests = x); this.api.rooms().subscribe(x => this.rooms = x); this.api.roomTypes().subscribe(x => this.roomTypes = x); this.api.reservations().subscribe({ next: x => this.reservations = x, error: e => this.error = this.message(e) }); }
  findAvailability(): void { const { checkInDate, checkOutDate } = this.form.getRawValue(); if (!checkInDate || !checkOutDate) { this.error = 'Choose both dates before checking availability.'; return; } this.api.availability(checkInDate as string, checkOutDate as string).subscribe({ next: x => { this.availableRooms = x; this.form.patchValue({ roomId: '' }); this.searched = true; this.error = x.length ? '' : 'No rooms are available for those dates.'; }, error: e => this.error = this.message(e) }); }
  save(): void { if (this.form.invalid) { this.form.markAllAsTouched(); return; } const request = this.editingId ? this.api.update<Reservation>('reservations', this.editingId, this.form.getRawValue()) : this.api.create<Reservation>('reservations', this.form.getRawValue()); request.subscribe({ next: () => { this.success = 'Reservation saved. The stay amount was calculated from the room rate and nights.'; this.cancelEdit(); this.load(); }, error: e => this.error = this.message(e) }); }
  edit(reservation: Reservation): void { this.editingId = reservation.id; this.availableRooms = this.rooms.filter(x => x.id === reservation.roomId); this.searched = true; this.form.patchValue(reservation); window.scrollTo({ top: 0, behavior: 'smooth' }); }
  cancelEdit(): void { this.editingId = undefined; this.searched = false; this.availableRooms = []; this.form.reset({ reservationNumber: 'RES-', guestCount: 1, bookingStatus: 'CONFIRMED' }); }
  action(reservation: Reservation, action: 'check-in' | 'check-out' | 'cancel'): void { if (!confirm(`${action.replace('-', ' ')} ${reservation.reservationNumber}?`)) return; this.api.reservationAction(reservation.id, action).subscribe({ next: () => { this.success = action === 'check-out' ? 'Checkout completed. A cleaning task has been added to the housekeeping board.' : `Reservation ${action} completed.`; this.load(); }, error: e => this.error = this.message(e) }); }
  remove(reservation: Reservation): void { if (!confirm(`Delete ${reservation.reservationNumber}?`)) return; this.api.delete('reservations', reservation.id).subscribe({ next: () => this.load(), error: e => this.error = this.message(e) }); }
  invalid(name: string): boolean { const c = this.form.get(name); return !!c && c.invalid && (c.dirty || c.touched); }
  get selectedRoom(): Room | undefined { const id = Number(this.form.get('roomId')?.value); return [...this.availableRooms, ...this.rooms].find(room => room.id === id); }
  get nightlyRate(): number { const room = this.selectedRoom; return room ? this.roomTypes.find(type => type.id === room.roomTypeId)?.baseRate ?? 0 : 0; }
  get stayNights(): number { return this.nightsBetween(this.form.get('checkInDate')?.value, this.form.get('checkOutDate')?.value); }
  get totalAmount(): number { return this.nightlyRate * this.stayNights; }
  roomRate(room: Room): number { return this.roomTypes.find(type => type.id === room.roomTypeId)?.baseRate ?? 0; }
  roomRateById(roomId: number): number { const room = this.rooms.find(item => item.id === roomId); return room ? this.roomRate(room) : 0; }
  reservationNights(reservation: Reservation): number { return reservation.nights ?? this.nightsBetween(reservation.checkInDate, reservation.checkOutDate); }
  private nightsBetween(from?: string, to?: string): number { if (!from || !to) return 0; const start = new Date(`${from}T00:00:00`).getTime(); const end = new Date(`${to}T00:00:00`).getTime(); return Number.isFinite(start) && Number.isFinite(end) ? Math.max(0, Math.round((end - start) / 86_400_000)) : 0; }
  private message(error: { error?: { message?: string } }): string { return error.error?.message ?? 'The request could not be completed.'; }
}
