<script lang="ts">
  import { onMount } from 'svelte';
  import { goto } from '$app/navigation';

  let nickname = $state('');
  let tableCode = $state('');
  let sessionId = $state<number | null>(null);

  onMount(() => {
    const sessionData = localStorage.getItem('guestSession');
    if (sessionData) {
      try {
        const session = JSON.parse(sessionData);
        nickname = session.nickname || 'Gast';
        tableCode = session.tableCode || '';
        sessionId = session.id;
      } catch (e) {
        console.error('Failed to parse guestSession', e);
        nickname = 'Gast';
      }
    } else {
      nickname = 'Gast';
    }
  });

  function handleLogout() {
    if (confirm('Möchten Sie sich wirklich abmelden?')) {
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
    
    {#if sessionId}
      <!-- Logged In View -->
      <div class="bg-gradient-to-br from-gray-500 via-gray-500 to-white-500 rounded-2xl p-6 shadow-lg relative overflow-hidden">
        <div class="absolute top-0 right-0 w-32 h-32 bg-white/20 rounded-full -mr-10 -mt-10 blur-2xl"></div>
        <div class="absolute bottom-0 left-0 w-24 h-24 bg-black/5 rounded-full -ml-10 -mb-10 blur-xl"></div>
        
        <div class="flex flex-col items-center text-center relative z-10">
          <div class="w-24 h-24 bg-white/20 backdrop-blur-sm rounded-full flex items-center justify-center mb-4 border-2 border-white/30 shadow-inner">
            <span class="material-symbols-outlined text-white text-5xl drop-shadow-md">face</span>
          </div>
          
          <h2 class="text-2xl font-bold text-white mb-1 drop-shadow-sm">{nickname}</h2>
          <p class="text-white/90 text-sm font-medium">Gast</p>
        </div>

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

      <!-- Actions -->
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
      <!-- Guest View (Original) -->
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


<footer class="fixed bottom-0 left-0 right-0 max-w-sm mx-auto z-10 p-4">
<nav class="relative bg-surface-dark rounded-full h-16 border border-border-dark flex items-center justify-around">
<a class="nav-link text-text-dark-secondary" href="#/">
<div class="relative w-14 h-14 flex items-center justify-center">
<span class="material-symbols-outlined text-2xl z-10">home</span>
<span class="nav-text absolute bottom-1.5 text-xs">Home</span>
</div>
</a>
<a class="nav-link text-text-dark-secondary" href="#/menu">
<div class="relative w-14 h-14 flex items-center justify-center">
<span class="material-symbols-outlined text-2xl z-10">restaurant_menu</span>
<span class="nav-text absolute bottom-1.5 text-xs">Menü</span>
</div>
</a>
<a class="nav-link text-text-dark-secondary" href="#/order">
<div class="relative w-14 h-14 flex items-center justify-center">
<span class="material-symbols-outlined text-2xl z-10">receipt_long</span>
<span class="nav-text absolute bottom-1.5 text-xs">Bestellungen</span>
</div>
</a>
<a class="nav-link active text-background-dark" href="#/me">
<div class="relative w-14 h-14 flex items-center justify-center">
<div class="nav-icon-bg absolute inset-0 bg-primary rounded-full transition-all duration-300 ease-in-out opacity-0 scale-75"></div>
<span class="material-symbols-outlined fill text-2xl z-10">person</span>
<span class="nav-text absolute bottom-1.5 text-xs font-semibold">Mein</span>
</div>
</a>
</nav>
</footer>
</div>
