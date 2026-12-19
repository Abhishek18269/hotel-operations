import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgFor, NgIf } from '@angular/common';
import { ApiService } from '../../core/api.service';
import { Dashboard } from '../../models/models';
@Component({ selector: 'app-dashboard', standalone: true, imports: [NgIf, NgFor, RouterLink], templateUrl: './dashboard.component.html' })
export class DashboardComponent implements OnInit {
  data?: Dashboard; error = '';
  constructor(private readonly api: ApiService) {}
  ngOnInit(): void { this.api.dashboard().subscribe({ next: d => this.data = d, error: e => this.error = e.error?.message ?? 'Unable to load dashboard. Is the API running?' }); }
}
