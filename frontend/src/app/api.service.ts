import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Etudiant, Foyer } from './models';

/** All calls go through the dev-server proxy (see proxy.conf.js): /api -> Spring Boot application. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api';

  health() {
    return this.http.get<{ status: string }>('/actuator/health');
  }

  // ---- Foyer ----
  getFoyers() {
    return this.http.get<Foyer[]>(`${this.base}/foyers/getAll`);
  }
  addFoyer(foyer: Foyer) {
    return this.http.post<Foyer>(`${this.base}/foyers/add`, foyer);
  }
  updateFoyer(foyer: Foyer) {
    return this.http.put<Foyer>(`${this.base}/foyers/update`, foyer);
  }
  deleteFoyer(id: number) {
    return this.http.delete<void>(`${this.base}/foyers/delete/${id}`);
  }

  // ---- Etudiant ----
  getEtudiants() {
    return this.http.get<Etudiant[]>(`${this.base}/etudiants/getAll`);
  }
  addEtudiant(etudiant: Etudiant) {
    return this.http.post<Etudiant>(`${this.base}/etudiants/add`, etudiant);
  }
  updateEtudiant(etudiant: Etudiant) {
    return this.http.put<Etudiant>(`${this.base}/etudiants/update`, etudiant);
  }
  deleteEtudiant(id: number) {
    return this.http.delete<void>(`${this.base}/etudiants/delete/${id}`);
  }
}

/** Turns an HTTP error from the API (validation errors, 404, 409...) into a readable message. */
export function errorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'API unreachable. Is the Spring Boot application running?';
    }
    const body = err.error as { message?: string; errors?: Record<string, string> } | null;
    if (body?.errors) {
      return Object.values(body.errors).join(' - ');
    }
    if (body?.message) {
      return body.message;
    }
    return `Request failed (HTTP ${err.status})`;
  }
  return 'Unexpected error';
}
