import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, TitleCasePipe } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { HousekeepingTask, Reservation, Room } from '../../models/models';

@Component({ selector: 'app-housekeeping', standalone: true, imports: [NgFor, NgIf, TitleCasePipe, ReactiveFormsModule], templateUrl: './housekeeping.component.html' })
export class HousekeepingComponent implements OnInit {
  tasks: HousekeepingTask[] = []; rooms: Room[] = []; reservations: Reservation[] = []; editingId?: number; error = ''; success = '';
  form: FormGroup = this.fb.group({ roomId: ['', Validators.required], reservationId: [''], taskDate: ['', Validators.required], taskType: ['CLEANING', Validators.required], assignedTo: [''], taskStatus: ['PENDING', Validators.required], remarks: [''] });
  constructor(private readonly fb: FormBuilder, private readonly api: ApiService) {}
  ngOnInit(): void { this.load(); this.newTask(); }
  load(): void { this.api.tasks().subscribe({ next: x => this.tasks = x, error: e => this.error = this.message(e) }); this.api.rooms().subscribe(x => this.rooms = x); this.api.reservations().subscribe(x => this.reservations = x); }
  newTask(): void { this.editingId = undefined; this.form.reset({ taskDate: new Date().toISOString().slice(0, 10), taskType: 'CLEANING', taskStatus: 'PENDING' }); }
  save(): void { if (this.form.invalid) { this.form.markAllAsTouched(); return; } const request = this.editingId ? this.api.update<HousekeepingTask>('housekeeping-tasks', this.editingId, this.form.getRawValue()) : this.api.create<HousekeepingTask>('housekeeping-tasks', this.form.getRawValue()); request.subscribe({ next: () => { this.success = 'Task saved.'; this.newTask(); this.load(); }, error: e => this.error = this.message(e) }); }
  edit(task: HousekeepingTask): void { this.editingId = task.id; this.form.patchValue(task); window.scrollTo({ top: 0, behavior: 'smooth' }); }
  complete(task: HousekeepingTask): void { const body = { ...task, taskStatus: 'COMPLETED' }; this.api.update<HousekeepingTask>('housekeeping-tasks', task.id, body).subscribe({ next: () => { this.success = `Task completed; room ${task.roomNumber} readiness was recalculated.`; this.load(); }, error: e => this.error = this.message(e) }); }
  remove(task: HousekeepingTask): void { if (!confirm('Delete this task?')) return; this.api.delete('housekeeping-tasks', task.id).subscribe({ next: () => this.load(), error: e => this.error = this.message(e) }); }
  get openTasks(): number { return this.tasks.filter(task => task.taskStatus === 'PENDING' || task.taskStatus === 'IN_PROGRESS').length; }
  get completedTasks(): number { return this.tasks.filter(task => task.taskStatus === 'COMPLETED').length; }
  get cleaningTasks(): number { return this.tasks.filter(task => task.taskType === 'CLEANING' && task.taskStatus !== 'COMPLETED' && task.taskStatus !== 'CANCELLED').length; }
  private message(error: { error?: { message?: string } }): string { return error.error?.message ?? 'The request could not be completed.'; }
}
