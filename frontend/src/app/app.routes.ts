import { Routes } from '@angular/router';
import { LandingComponent } from './components/landing/landing.component';
import { CollaborationComponent } from './components/collaboration/collaboration.component';

export const routes: Routes = [
  { path: '', component: LandingComponent },
  { path: 'collaborate', component: CollaborationComponent },
  { path: '**', redirectTo: '' }
];

