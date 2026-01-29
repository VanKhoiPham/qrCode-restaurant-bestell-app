<script lang="ts">
	import { enhance } from '$app/forms';
	import type { ActionData } from './$types';

	let { form }: { form: ActionData } = $props();
    let loading = $state(false);

    function handleSubmit() {
        loading = true;
        return async ({ update }: { update: () => Promise<void> }) => {
            await update();
            loading = false;
        };
    }
</script>

<div class="min-h-screen flex items-center justify-center p-4">
  <div
    class="bg-white dark:bg-zinc-800 rounded-2xl p-8 max-w-md w-full shadow-lg border border-gray-200 dark:border-zinc-700"
  >
    <!-- Header -->
    <div class="text-center mb-8">
      <div
        class="bg-primary w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4"
      >
        <div class="bg-yellow-400 w-12 h-12 rounded-full flex items-center justify-center">
          <span class="material-icons-outlined text-black text-3xl">restaurant</span>
        </div>
      </div>
      <h1 class="text-3xl font-bold text-gray-900 dark:text-white mb-2">
        Kitchen Login
      </h1>
      <p class="text-gray-500 dark:text-gray-400">
        Melden Sie sich an, um fortzufahren
      </p>
    </div>

    <!-- Error Message -->
    {#if form?.message}
      <div
        class="bg-red-500/10 border border-red-500/50 rounded-lg p-3 mb-4"
      >
        <p class="text-red-400 text-sm">{form.message}</p>
      </div>
    {/if}

    <!-- Login Form -->
    <form action="?/login" method="POST" use:enhance={handleSubmit}>
      <!-- Username -->
      <div class="mb-4">
        <label
          for="username"
          class="block text-gray-700 dark:text-gray-300 text-sm font-medium mb-2"
        >
          Benutzername
        </label>
        <input
          id="username"
          name="username"
          type="text"
          class="w-full px-4 py-3 bg-gray-50 dark:bg-zinc-900 text-gray-900 dark:text-white
                 border border-gray-300 dark:border-zinc-600 rounded-lg
                 focus:outline-none focus:border-primary focus:ring-2 focus:ring-primary/20
                 placeholder:text-gray-400 dark:placeholder:text-zinc-500"
          placeholder="username"
        />
      </div>

      <!-- Password -->
      <div class="mb-6">
        <label
          for="password"
          class="block text-gray-700 dark:text-gray-300 text-sm font-medium mb-2"
        >
          Passwort
        </label>
        <input
          id="password"
          name="password"
          type="password"
          class="w-full px-4 py-3 bg-gray-50 dark:bg-zinc-900 text-gray-900 dark:text-white
                 border border-gray-300 dark:border-zinc-600 rounded-lg
                 focus:outline-none focus:border-primary focus:ring-2 focus:ring-primary/20
                 placeholder:text-gray-400 dark:placeholder:text-zinc-500"
          placeholder="••••••••"
        />
      </div>

      <!-- Submit Button -->
      <button
        type="submit"
        disabled={loading}
        class="w-full bg-primary hover:bg-yellow-500 text-black font-bold py-3 rounded-lg
               transition-all duration-200
               disabled:opacity-50 disabled:cursor-not-allowed"
      >
        {loading ? 'Wird geladen...' : 'Anmelden'}
      </button>
    </form>

    <!-- Demo Credentials Hint -->
    <div class="mt-6 text-center">
      <p class="text-xs text-gray-500 dark:text-gray-400">
        Demo: kitchen / test123
      </p>
    </div>
  </div>
</div>
