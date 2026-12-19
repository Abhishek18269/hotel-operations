import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Dashboard, Guest, HousekeepingTask, Reservation, Room, RoomType } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly base = 'http://localhost:8080/api';
  constructor(private readonly http: HttpClient) {}
  list<T>(resource: string): Observable<T[]> { return this.http.get<T[]>(`${this.base}/${resource}`); }
  get<T>(resource: string, id: number): Observable<T> { return this.http.get<T>(`${this.base}/${resource}/${id}`); }
  create<T>(resource: string, body: unknown): Observable<T> { return this.http.post<T>(`${this.base}/${resource}`, body); }
  update<T>(resource: string, id: number, body: unknown): Observable<T> { return this.http.put<T>(`${this.base}/${resource}/${id}`, body); }
  delete(resource: string, id: number): Observable<void> { return this.http.delete<void>(`${this.base}/${resource}/${id}`); }
  dashboard(): Observable<Dashboard> { return this.http.get<Dashboard>(`${this.base}/dashboard`); }
  availability(from: string, to: string): Observable<Room[]> { return this.http.get<Room[]>(`${this.base}/rooms/availability`, { params: new HttpParams().set('from', from).set('to', to) }); }
  reservationAction(id: number, action: 'check-in' | 'check-out' | 'cancel'): Observable<Reservation> { return this.http.post<Reservation>(`${this.base}/reservations/${id}/${action}`, {}); }
  roomTypes(): Observable<RoomType[]> { return this.list<RoomType>('room-types'); }
  rooms(): Observable<Room[]> { return this.list<Room>('rooms'); }
  guests(): Observable<Guest[]> { return this.list<Guest>('guests'); }
  reservations(): Observable<Reservation[]> { return this.list<Reservation>('reservations'); }
  tasks(): Observable<HousekeepingTask[]> { return this.list<HousekeepingTask>('housekeeping-tasks'); }
}
