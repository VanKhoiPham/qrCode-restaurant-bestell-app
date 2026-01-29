<script lang="ts">
  import { page } from '$app/stores';
  import { enhance } from '$app/forms';
  import type { Snippet } from 'svelte';

  interface Props {
    children: Snippet;
  }

  let { children }: Props = $props();

  let isAuthPage = $derived($page.url.pathname === '/staff/auth');
  let user = $derived($page.data.user);
</script>

<div class="min-h-screen bg-background-light dark:bg-background-dark">
  {#if user && !isAuthPage}
    <!-- Shared header for staff area -->
    <header
      class="flex items-center justify-between p-4 border-b border-gray-200 dark:border-gray-800"
    >
      <div class="flex items-center gap-4">
        <div class="bg-yellow-400 w-12 h-12 rounded-full flex items-center justify-center">
          <span class="material-icons-outlined text-black text-3xl">restaurant</span>
        </div>
        <div>
          <h1 class="text-2xl font-bold text-gray-900 dark:text-white">
            Ngon Ngon Staff
          </h1>
          <p class="text-sm text-gray-500 dark:text-gray-400">
            {user.username} ({user.role})
          </p>
        </div>
      </div>

      <form action="/staff/auth?/logout" method="POST" use:enhance>
          <button
            type="submit"
            class="px-4 py-2 bg-red-500/10 text-red-400 rounded-lg hover:bg-red-500/20 transition-colors"
          >
            Logout
          </button>
      </form>
    </header>
  {/if}

  {@render children()}
</div>
