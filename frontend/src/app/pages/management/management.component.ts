import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CurrencyPipe, NgFor, NgIf } from '@angular/common';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { EntityKind, RoomType } from '../../models/models';

type Row = Record<string, unknown>;
@Component({ selector: 'app-management', standalone: true, imports: [NgIf, NgFor, FormsModule, ReactiveFormsModule, CurrencyPipe], templateUrl: './management.component.html' })
export class ManagementComponent implements OnInit {
  kind: EntityKind = 'room-types'; title = 'Room types'; items: Row[] = []; roomTypes: RoomType[] = [];
  editingId?: number; search = ''; error = ''; saved = false;
  form: FormGroup = this.fb.group({ typeName: [''], description: [''], baseRate: [100], maxOccupancy: [2], roomNumber: [''], floor: [1], roomTypeId: [''], roomStatus: ['READY'], active: [true], guestCode: [''], fullName: [''], phone: [''], email: [''], address: [''], identityType: ['Passport'], identityReference: [''] });
  constructor(private readonly fb: FormBuilder, private readonly api: ApiService, private readonly route: ActivatedRoute) {}
  ngOnInit(): void { this.kind = this.route.snapshot.data['kind'] as EntityKind; this.title = this.kind === 'room-types' ? 'Room types' : this.kind === 'rooms' ? 'Rooms' : 'Guests'; this.configure(); this.load(); if (this.kind === 'rooms') this.api.roomTypes().subscribe(x => this.roomTypes = x); }
  get rows(): Row[] { const term = this.search.toLowerCase().trim(); return !term ? this.items : this.items.filter(item => Object.values(item).some(v => String(v ?? '').toLowerCase().includes(term))); }
  get isRoomType(): boolean { return this.kind === 'room-types'; } get isRoom(): boolean { return this.kind === 'rooms'; } get isGuest(): boolean { return this.kind === 'guests'; }
  get sectionKicker(): string { return this.isRoomType ? 'PROPERTY SETUP' : this.isRoom ? 'INVENTORY CONTROL' : 'GUEST DIRECTORY'; }
  get pageDescription(): string { return this.isRoomType ? 'Set the rates and capacity that power your room inventory.' : this.isRoom ? 'Manage every room, its assigned type and current operational status.' : 'Keep guest profiles accurate and ready for the next reservation.'; }
  get singularTitle(): string { return this.title.slice(0, -1); }
  load(): void { this.api.list<Row>(this.kind).subscribe({ next: x => this.items = x, error: e => this.error = this.message(e) }); }
  newRecord(): void { this.editingId = undefined; this.saved = false; this.error = ''; this.form.reset(this.defaults()); }
  edit(row: Row): void { this.editingId = row['id'] as number; this.saved = false; this.error = ''; this.form.patchValue(row); window.scrollTo({ top: 0, behavior: 'smooth' }); }
  submit(): void { if (this.form.invalid) { this.form.markAllAsTouched(); return; } const data = this.form.getRawValue(); const request = this.editingId ? this.api.update<Row>(this.kind, this.editingId, data) : this.api.create<Row>(this.kind, data); request.subscribe({ next: () => { this.newRecord(); this.saved = true; this.load(); }, error: e => this.error = this.message(e) }); }
  remove(row: Row): void { if (!confirm(`Delete this ${this.title.slice(0, -1).toLowerCase()}?`)) return; this.api.delete(this.kind, row['id'] as number).subscribe({ next: () => this.load(), error: e => this.error = this.message(e) }); }
  toggleRoom(row: Row): void { const update = { ...row, active: !row['active'] }; this.api.update<Row>('rooms', row['id'] as number, update).subscribe({ next: () => this.load(), error: e => this.error = this.message(e) }); }
  rate(row: Row): number { return Number(row['baseRate']); }
  fieldInvalid(name: string): boolean { const c = this.form.get(name); return !!c && c.invalid && (c.dirty || c.touched); }
  private configure(): void { const required = (names: string[]) => names.forEach(n => this.form.get(n)?.setValidators([Validators.required])); if (this.isRoomType) required(['typeName', 'baseRate', 'maxOccupancy']); if (this.isRoom) required(['roomNumber', 'floor', 'roomTypeId', 'roomStatus']); if (this.isGuest) { required(['guestCode', 'fullName', 'identityType', 'identityReference']); this.form.get('email')?.setValidators([Validators.email]); } this.form.updateValueAndValidity(); this.newRecord(); }
  private defaults(): Row { return this.isRoomType ? { baseRate: 100, maxOccupancy: 2 } : this.isRoom ? { floor: 1, roomStatus: 'READY', active: true } : { identityType: 'Passport' }; }
  private message(error: { error?: { message?: string } }): string { return error.error?.message ?? 'The request could not be completed.'; }
}
