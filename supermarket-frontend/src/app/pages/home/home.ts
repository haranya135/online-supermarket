import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="bg-green-50 px-6 py-20">
      <div class="mx-auto max-w-7xl">
        <div class="grid items-center gap-10 md:grid-cols-2">

          <div>
            <p class="mb-4 font-semibold text-green-700">
              FRESHNESS DELIVERED TO YOUR DOOR
            </p>

            <h1 class="text-4xl font-bold leading-tight text-gray-900 md:text-6xl">
              Fresh groceries,
              <span class="text-green-600">just a click away.</span>
            </h1>

            <p class="mt-6 max-w-lg text-lg text-gray-600">
              Shop your daily essentials, fresh vegetables,
              fruits and groceries from the comfort of your home.
            </p>

            <div class="mt-8 flex flex-wrap gap-4">
              <a
                routerLink="/groceries"
                class="rounded-lg bg-green-600 px-7 py-3 font-semibold text-white hover:bg-green-700"
              >
                Shop Now
              </a>

              <a
                routerLink="/register"
                class="rounded-lg border border-green-600 px-7 py-3 font-semibold text-green-700 hover:bg-green-100"
              >
                Create Account
              </a>
            </div>
          </div>

          <div class="flex justify-center">
            <div class="rounded-3xl bg-white p-12 text-center shadow-lg">
              <div class="text-8xl">🛒</div>
              <h2 class="mt-5 text-2xl font-bold text-green-700">
                Your Daily Supermarket
              </h2>
              <p class="mt-2 text-gray-500">
                Everything you need in one place.
              </p>
            </div>
          </div>

        </div>
      </div>
    </section>

    <section class="mx-auto max-w-7xl px-6 py-16">
      <h2 class="text-center text-3xl font-bold text-gray-900">
        Why Shop With Us?
      </h2>

      <div class="mt-10 grid gap-6 md:grid-cols-3">

        <div class="rounded-xl border p-6 text-center">
          <div class="text-4xl">🥬</div>
          <h3 class="mt-4 text-xl font-semibold">Fresh Products</h3>
          <p class="mt-2 text-gray-600">
            Quality groceries for your everyday needs.
          </p>
        </div>

        <div class="rounded-xl border p-6 text-center">
          <div class="text-4xl">🚚</div>
          <h3 class="mt-4 text-xl font-semibold">Easy Shopping</h3>
          <p class="mt-2 text-gray-600">
            Browse and order groceries conveniently.
          </p>
        </div>

        <div class="rounded-xl border p-6 text-center">
          <div class="text-4xl">💳</div>
          <h3 class="mt-4 text-xl font-semibold">Simple Billing</h3>
          <p class="mt-2 text-gray-600">
            Review your cart and checkout with ease.
          </p>
        </div>

      </div>
    </section>
  `
})
export class HomeComponent {}