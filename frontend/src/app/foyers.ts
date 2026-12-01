import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, errorMessage } from './api.service';
import { Foyer } from './models';

@Component({
  selector: 'app-foyers',
  imports: [FormsModule],
  template: `
    <section class="card">
      <h2>{{ form.idFoyer ? 'Edit foyer #' + form.idFoyer : 'New foyer' }}</h2>
      <form (ngSubmit)="save()" class="form">
        <label>Name
          <input name="nomFoyer" [(ngModel)]="form.nomFoyer" required />
        </label>
        <label>Capacity
          <input name="capaciteFoyer" type="number" min="1" [(ngModel)]="form.capaciteFoyer" required />
        </label>
        <div class="actions">
          <button type="submit">{{ form.idFoyer ? 'Update' : 'Create' }}</button>
          @if (form.idFoyer) {
            <button type="button" class="secondary" (click)="reset()">Cancel</button>
          }
        </div>
      </form>
      @if (error()) { <p class="msg error">{{ error() }}</p> }
      @if (info()) { <p class="msg ok">{{ info() }}</p> }
    </section>

    <section class="card">
      <h2>Foyers ({{ foyers().length }})</h2>
      <table>
        <thead><tr><th>ID</th><th>Name</th><th>Capacity</th><th></th></tr></thead>
        <tbody>
          @for (f of foyers(); track f.idFoyer) {
            <tr>
              <td>{{ f.idFoyer }}</td>
              <td>{{ f.nomFoyer }}</td>
              <td>{{ f.capaciteFoyer }}</td>
              <td class="row-actions">
                <button class="secondary" (click)="edit(f)">Edit</button>
                <button class="danger" (click)="remove(f)">Delete</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="4" class="empty">No foyer yet.</td></tr>
          }
        </tbody>
      </table>
    </section>
  `,
})
export class Foyers implements OnInit {
  private readonly api = inject(ApiService);

  readonly foyers = signal<Foyer[]>([]);
  readonly error = signal('');
  readonly info = signal('');
  form: Foyer = { nomFoyer: '', capaciteFoyer: 1 };

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.api.getFoyers().subscribe({
      next: (list) => this.foyers.set(list),
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  save(): void {
    this.error.set('');
    const request = this.form.idFoyer ? this.api.updateFoyer(this.form) : this.api.addFoyer(this.form);
    const verb = this.form.idFoyer ? 'updated' : 'created';
    request.subscribe({
      next: () => {
        this.info.set(`Foyer ${verb}.`);
        this.reset();
        this.load();
      },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  edit(foyer: Foyer): void {
    this.form = { ...foyer };
    this.info.set('');
    this.error.set('');
  }

  remove(foyer: Foyer): void {
    if (!foyer.idFoyer || !confirm(`Delete foyer "${foyer.nomFoyer}"?`)) {
      return;
    }
    this.api.deleteFoyer(foyer.idFoyer).subscribe({
      next: () => {
        this.info.set('Foyer deleted.');
        this.load();
      },
      error: (e) => this.error.set(errorMessage(e)),
    });
  }

  reset(): void {
    this.form = { nomFoyer: '', capaciteFoyer: 1 };
  }
}
