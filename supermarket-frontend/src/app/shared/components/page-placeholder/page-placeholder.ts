import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-page-placeholder',
  standalone: true,
  template: `
    <section class="mx-auto max-w-7xl px-6 py-20 text-center">
      <h1 class="text-3xl font-bold text-green-700">
        {{ title }}
      </h1>

      <p class="mt-4 text-gray-600">
        This page will be implemented in the upcoming stage.
      </p>
    </section>
  `
})
export class PagePlaceholderComponent {
  private route = inject(ActivatedRoute);

  title = this.route.snapshot.data['title'] ?? 'Coming Soon';
}