import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, errorMessage } from './api.service';
import { Etudiant } from './models';

@Component({
  selector: 'app-etudiants',
  imports: [FormsModule],
  template: `
    <section class="card">
      <h2>{{ form.idEtudiant ? 'Edit student #' + form.idEtudiant : 'New student' }}</h2>
      <form (ngSubmit)="save()" class="form">
        <label>Last name
          <input name="nomEtudiant" [(ngModel)]="form.nomEtudiant" required />
        </label>
        <label>First name
          <input name="prenomEtudiant" [(ngModel)]="form.prenomEtudiant" required />
        </label>
        <label>CIN (8 digits)
          <input name="cinEtudiant" type="number" [(ngModel)]="form.cinEtudiant" required />
        </label>
        <label>Date of birth
          <input name="dateNaissance" type="date" [(ngModel)]="form.dateNaissance" />
        </label>
        <div class="actions">
          <button type="submit">{{ form.idEtudiant ? 'Update' : 'Create' }}</button>
          @if (form.idEtudiant) {
            <button type="button" class="secondary" (click)="reset()">Cancel</button>
          }
        </div>
      </form>
      @if (error()) { <p class="msg error">{{ error() }}</p> }
      @if (info()) { <p class="msg ok">{{ info() }}</p> }
    </section>

    <section class="card">
      <h2>Students ({{ etudiants().length }})</h2>
      <table>
        <thead><tr><th>ID</th><th>Last name</th><th>First name</th><th>CIN</th><th>Born</th><th></th></tr></thead>
        <tbody>
          @for (e of etudiants(); track e.idEtudiant) {
            <tr>
              <td>{{ e.idEtudiant }}</td>
              <td>{{ e.nomEtudiant }}</td>
              <td>{{ e.prenomEtudiant }}</td>
              <td>{{ e.cinEtudiant }}</td>
              <td>{{ e.dateNaissance ? e.dateNaissance.substring(0, 10) : '' }}</td>
              <td class="row-actions">
                <button class="secondary" (click)="edit(e)">Edit</button>
                <button class="danger" (click)="remove(e)">Delete</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="6" class="empty">No student yet.</td></tr>
          }
        </tbody>
      </table>
    </section>
  `,
})
export class Etudiants implements OnInit {
  private readonly api = inject(ApiService);

  readonly etudiants = signal<Etudiant[]>([]);
  readonly error = signal('');
  readonly info = signal('');
  form: Etudiant = this.empty();

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.getEtudiants().subscribe({
      next: (list) => this.etudiants.set(list),
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  save(): void {
    this.error.set('');
    const updating = !!this.form.idEtudiant;
    const request = updating ? this.api.updateEtudiant(this.form) : this.api.addEtudiant(this.form);
    request.subscribe({
      next: () => {
        this.info.set(`Student ${updating ? 'updated' : 'created'}.`);
        this.reset();
        this.load();
      },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  edit(etudiant: Etudiant): void {
    this.form = { ...etudiant, dateNaissance: etudiant.dateNaissance?.substring(0, 10) ?? null };
    this.info.set('');
    this.error.set('');
  }

  remove(etudiant: Etudiant): void {
    if (!etudiant.idEtudiant || !confirm(`Delete ${etudiant.prenomEtudiant} ${etudiant.nomEtudiant}?`)) {
      return;
    }
    this.api.deleteEtudiant(etudiant.idEtudiant).subscribe({
      next: () => {
        this.info.set('Student deleted.');
        this.load();
      },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  reset(): void {
    this.form = this.empty();
  }

  private empty(): Etudiant {
    return { nomEtudiant: '', prenomEtudiant: '', cinEtudiant: 0, dateNaissance: null };
  }
}
