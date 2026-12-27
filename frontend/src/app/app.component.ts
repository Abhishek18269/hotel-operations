import { Component } from '@angular/core';
import { AsyncPipe } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ApiService } from './core/api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, AsyncPipe],
  template: `
    <div class="app-shell" [class.menu-open]="menuOpen">
      <button class="mobile-scrim" type="button" aria-label="Close navigation" (click)="closeMenu()"></button>

      <aside class="sidebar" aria-label="Primary navigation">
        <a class="brand" routerLink="/" (click)="closeMenu()" aria-label="StayFlow dashboard">
          <span class="brand-mark" aria-hidden="true">S</span>
          <span>StayFlow<small>HOTEL OPERATIONS</small></span>
        </a>

        <nav class="side-nav">
          <p class="nav-label">Overview</p>
          <a routerLink="/" [routerLinkActiveOptions]="{exact:true}" routerLinkActive="active" (click)="closeMenu()">
            <span class="nav-icon icon-grid" aria-hidden="true"></span><span>Dashboard</span>
          </a>

          <p class="nav-label">Manage property</p>
          <a routerLink="/reservations" routerLinkActive="active" (click)="closeMenu()">
            <span class="nav-icon icon-calendar" aria-hidden="true"></span><span>Reservations</span>
          </a>
          <a routerLink="/housekeeping" routerLinkActive="active" (click)="closeMenu()">
            <span class="nav-icon icon-sparkle" aria-hidden="true"></span><span>Housekeeping</span>
          </a>

          <p class="nav-label">Setup</p>
          <a routerLink="/rooms" routerLinkActive="active" (click)="closeMenu()">
            <span class="nav-icon icon-door" aria-hidden="true"></span><span>Rooms</span>
          </a>
          <a routerLink="/room-types" routerLinkActive="active" (click)="closeMenu()">
            <span class="nav-icon icon-layers" aria-hidden="true"></span><span>Room types</span>
          </a>
          <a routerLink="/guests" routerLinkActive="active" (click)="closeMenu()">
            <span class="nav-icon icon-users" aria-hidden="true"></span><span>Guests</span>
          </a>
        </nav>

        <div class="sidebar-bottom">
          <div class="property-card">
            <span class="property-dot" aria-hidden="true"></span>
            <div><strong>Single property</strong><small>Operations workspace</small></div>
          </div>
          <div class="account-card">
            <span class="avatar" aria-hidden="true">FD</span>
            <div><strong>Front desk</strong><small>Online now</small></div>
            <span class="account-more" aria-hidden="true">•••</span>
          </div>
        </div>
      </aside>

      <main class="main-content">
        <header class="topbar">
          <div class="topbar-title">
            <button class="menu-toggle" type="button" [attr.aria-expanded]="menuOpen" aria-label="Toggle navigation" (click)="toggleMenu()"><span></span><span></span><span></span></button>
            <div><p class="eyebrow">OPERATIONS CENTER</p><h1>Hotel operations</h1></div>
          </div>
          <div class="topbar-actions">
            <span class="connection-chip" [class.demo]="(api.dataSource | async) === 'demo'">{{ (api.dataSource | async) === 'demo' ? 'Demo workspace' : 'Live API' }}</span>
            <span class="date-chip"><span class="calendar-dot" aria-hidden="true"></span>Today</span>
            <a routerLink="/reservations" class="topbar-cta">New reservation <span aria-hidden="true">+</span></a>
          </div>
        </header>
        <router-outlet></router-outlet>
      </main>
    </div>
  `
})
export class AppComponent {
  menuOpen = false;
  constructor(readonly api: ApiService) {}

  toggleMenu(): void { this.menuOpen = !this.menuOpen; }
  closeMenu(): void { this.menuOpen = false; }
}
