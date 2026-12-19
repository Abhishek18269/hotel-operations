import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
@Component({
  selector: 'app-root', standalone: true, imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `<div class="shell"><aside><a class="brand" routerLink="/"><span>◆</span> StayFlow<small>HOTEL OPERATIONS</small></a><nav>
    <a routerLink="/" [routerLinkActiveOptions]="{exact:true}" routerLinkActive="active">Dashboard</a>
    <p>MASTER DATA</p><a routerLink="/room-types" routerLinkActive="active">Room types</a><a routerLink="/rooms" routerLinkActive="active">Rooms</a><a routerLink="/guests" routerLinkActive="active">Guests</a>
    <p>WORKFLOWS</p><a routerLink="/reservations" routerLinkActive="active">Reservations</a><a routerLink="/housekeeping" routerLinkActive="active">Housekeeping</a>
  </nav><div class="sidebar-footer">Single property workspace<br><span>API connected</span></div></aside><main><header><div><p class="eyebrow">FRONT DESK CONSOLE</p><h1>Hotel operations</h1></div><div class="today">Manage rooms, stays and readiness</div></header><router-outlet></router-outlet></main></div>`
})
export class AppComponent {}
