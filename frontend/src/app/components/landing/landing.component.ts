import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [FormsModule, CommonModule],
  styleUrls: ['./landing.component.css'],
  template: `
    <div class="landing-container">
      <div class="landing-card">
        <h1>Welcome to Collaborator</h1>
        <p class="subtitle">Enter your name to start collaborating</p>
        <div class="input-group">
          <input
            type="text"
            [(ngModel)]="userName"
            placeholder="Enter your name"
            class="name-input"
            (keyup.enter)="joinSession()"
            autofocus
          />
          <button (click)="joinSession()" class="join-button" [disabled]="!userName.trim()">
            Join Session
          </button>
        </div>
      </div>
    </div>
  `
})
export class LandingComponent {
  userName: string = '';

  constructor(private router: Router) {
    console.log('LandingComponent initialized');
  }

  joinSession() {
    if (this.userName.trim()) {
      this.router.navigate(['/collaborate'], {
        queryParams: { name: this.userName.trim() }
      });
    }
  }
}

