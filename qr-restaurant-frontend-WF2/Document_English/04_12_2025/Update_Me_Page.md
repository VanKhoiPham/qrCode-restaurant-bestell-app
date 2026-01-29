# Update /me Page - 04/12/2025

## Change Summary

1.  **Display User Information**:
    -   Updated `/me` page to display the current user's nickname, table code, and session ID.
    -   Data is retrieved from `localStorage` (`guestSession` object).

2.  **Redesign Interface (UI)**:
    -   Implemented a modern card layout for the user profile.
    -   Added a yellow/amber gradient background (`from-yellow-500 via-amber-500 to-orange-500`) for the profile card.
    -   Improved typography and spacing.

3.  **Logout Functionality**:
    -   Added an "Abmelden" (Logout) button.
    -   Clicking logout clears the session and redirects the user back to the start page with their table code (e.g., `#/start/T1`).

4.  **Guest State Handling (Not Logged In)**:
    -   Implemented conditional rendering.
    -   If the user is not logged in, display the original simple layout.
    -   If logged in, display the new profile card.

## Final Source Code: `src/routes/me/+page.svelte`

Changes and additions are marked with `// [NEW]` or `<!-- [NEW] -->`.

```svelte
<script lang="ts">
  import { onMount } from 'svelte';
  import { goto } from '$app/navigation'; // [NEW] Add import goto for navigation

  // [NEW] State variables for user info
  let nickname = $state('');
  let tableCode = $state('');
  let sessionId = $state<number | null>(null);

  onMount(() => {
    // [NEW] Get session data from localStorage
    const sessionData = localStorage.getItem('guestSession');
    if (sessionData) {
      try {
        const session = JSON.parse(sessionData);
        nickname = session.nickname || 'Guest';
        tableCode = session.tableCode || '';
        sessionId = session.id;
      } catch (e) {
        console.error('Failed to parse guestSession', e);
        nickname = 'Guest';
      }
    } else {
      nickname = 'Guest';
    }
  });

  // [NEW] Logout handler
  function handleLogout() {
    if (confirm('Möchten Sie sich wirklich abmelden?')) {
      // Redirect to start page with table code if available
      const targetUrl = tableCode ? `/start/${tableCode}` : '/';
      localStorage.removeItem('guestSession');
      localStorage.removeItem('nickname');
      goto(targetUrl);
    }
  }
</script>

<div class="max-w-sm mx-auto flex flex-col min-h-dvh bg-background-dark">
  <!-- Header -->
  <header class="sticky top-0 bg-background-dark/95 backdrop-blur-sm z-10 px-6 pt-6 pb-2">
    <div class="flex justify-between items-center">
      <h1 class="text-2xl font-bold text-text-dark-primary">Mein Profil</h1>
      <div class="w-8 h-8 rounded-full bg-surface-dark border border-border-dark flex items-center justify-center">
        <span class="material-symbols-outlined text-primary text-xl">person</span>
      </div>
    </div>
  </header>

  <main class="flex-grow px-4 py-6 pb-28 space-y-6">
    
    <!-- [NEW] Check login state -->
    {#if sessionId}
      <!-- [NEW] UI when LOGGED IN -->
      <div class="bg-gradient-to-br from-yellow-500 via-amber-500 to-orange-500 rounded-2xl p-6 shadow-lg relative overflow-hidden">
        <!-- Background effects -->
        <div class="absolute top-0 right-0 w-32 h-32 bg-white/20 rounded-full -mr-10 -mt-10 blur-2xl"></div>
        <div class="absolute bottom-0 left-0 w-24 h-24 bg-black/5 rounded-full -ml-10 -mb-10 blur-xl"></div>
        
        <!-- Main info -->
        <div class="flex flex-col items-center text-center relative z-10">
          <div class="w-24 h-24 bg-white/20 backdrop-blur-sm rounded-full flex items-center justify-center mb-4 border-2 border-white/30 shadow-inner">
            <span class="material-symbols-outlined text-white text-5xl drop-shadow-md">face</span>
          </div>
          
          <h2 class="text-2xl font-bold text-white mb-1 drop-shadow-sm">{nickname}</h2>
          <p class="text-white/90 text-sm font-medium">Gast</p>
        </div>

        <!-- Table and Session Details -->
        <div class="mt-8 grid grid-cols-2 gap-4">
          <div class="bg-black/10 backdrop-blur-md rounded-xl p-3 text-center border border-white/10">
            <p class="text-xs text-white/80 uppercase tracking-wider mb-1">Tisch</p>
            <p class="text-lg font-bold text-white">{tableCode || '-'}</p>
          </div>
          <div class="bg-black/10 backdrop-blur-md rounded-xl p-3 text-center border border-white/10">
            <p class="text-xs text-white/80 uppercase tracking-wider mb-1">Session ID</p>
            <p class="text-lg font-bold text-white font-mono">#{sessionId || '-'}</p>
          </div>
        </div>
      </div>

      <!-- [NEW] Action Buttons -->
      <div class="space-y-3">
        <button 
          class="w-full bg-surface-dark hover:bg-surface-dark-alt text-text-dark-primary p-4 rounded-xl flex items-center justify-between transition-colors border border-border-dark group"
          onclick={() => goto('/order')}
        >
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-blue-500/10 flex items-center justify-center">
              <span class="material-symbols-outlined text-blue-500">receipt_long</span>
            </div>
            <span class="font-medium">Bestellhistorie</span>
          </div>
          <span class="material-symbols-outlined text-text-dark-secondary group-hover:translate-x-1 transition-transform">chevron_right</span>
        </button>

        <!-- Logout Button -->
        <button 
          class="w-full bg-surface-dark hover:bg-surface-dark-alt text-red-400 p-4 rounded-xl flex items-center justify-between transition-colors border border-border-dark group"
          onclick={handleLogout}
        >
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-full bg-red-500/10 flex items-center justify-center">
              <span class="material-symbols-outlined text-red-500">logout</span>
            </div>
            <span class="font-medium">Abmelden</span>
          </div>
        </button>
      </div>
    {:else}
      <!-- [NEW] Guest Interface (Not Logged In) - Keep old layout -->
      <section class="flex flex-col items-center justify-center space-y-4">
        <div class="bg-surface-dark rounded-xl p-6 text-center w-full">
          <h2 class="text-2xl font-semibold mb-2 text-text-dark-primary">Mein Profil</h2>
          <p class="text-text-dark-secondary">Verwalte deine Kontodaten und Einstellungen.</p>
          <div class="bg-primary-text/10 rounded-full p-8 mt-4 inline-block">
            <span class="material-symbols-outlined text-primary-text text-4xl">person</span>
          </div>
        </div>
      </section>
    {/if}

    <!-- App Info -->
    <div class="text-center pt-4">
      <p class="text-xs text-text-dark-secondary">Ngon Ngon App v1.0.0</p>
    </div>

  </main>

  <!-- Footer Navigation (Keep unchanged) -->
  <footer class="fixed bottom-0 left-0 right-0 max-w-sm mx-auto z-10 p-4">
    <!-- ... (Footer content unchanged) ... -->
  </footer>
</div>
```
