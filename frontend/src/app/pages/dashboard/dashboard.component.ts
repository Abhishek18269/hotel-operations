import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgFor, NgIf } from '@angular/common';
import { ApiService } from '../../core/api.service';
import { Dashboard } from '../../models/models';

@Component({ selector: 'app-dashboard', standalone: true, imports: [NgIf, NgFor, RouterLink], templateUrl: './dashboard.component.html' })
export class DashboardComponent implements OnInit {
  data?: Dashboard;
  error = '';
  loading = true;
  lastUpdated = '';

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void { this.refresh(); }

  refresh(): void {
    this.loading = true;
    this.error = '';
    this.api.dashboard().subscribe({
      next: data => {
        this.data = data;
        this.loading = false;
        this.lastUpdated = new Intl.DateTimeFormat('en', { hour: 'numeric', minute: '2-digit' }).format(new Date());
      },
      error: error => {
        this.error = error.error?.message ?? 'Unable to load dashboard. Is the API running?';
        this.loading = false;
      }
    });
  }

  roomPercentage(count: number): number {
    return this.data?.rooms ? Math.round((count / this.data.rooms) * 100) : 0;
  }

  get otherRooms(): number {
    if (!this.data) return 0;
    return Math.max(0, this.data.rooms - this.data.readyRooms - this.data.occupiedRooms - this.data.cleaningRooms);
  }
}
