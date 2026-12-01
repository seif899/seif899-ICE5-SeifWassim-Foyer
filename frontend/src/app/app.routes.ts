import { Routes } from '@angular/router';
import { Etudiants } from './etudiants';
import { Foyers } from './foyers';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'foyers' },
  { path: 'foyers', component: Foyers },
  { path: 'etudiants', component: Etudiants },
];
