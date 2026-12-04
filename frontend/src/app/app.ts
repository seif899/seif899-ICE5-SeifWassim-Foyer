import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { catchError, of, switchMap, timer } from 'rxjs';
import { ApiService } from './api.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly api = inject(ApiService);
  protected readonly status = signal('...');

  constructor() {
    timer(0, 10000)
      .pipe(
        switchMap(() => this.api.health().pipe(catchError(() => of({ status: 'DOWN' })))),
        takeUntilDestroyed(),
      )
      .subscribe((h) => this.status.set(h.status));
  }
}
