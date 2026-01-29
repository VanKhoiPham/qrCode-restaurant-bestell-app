<script lang="ts">
  import { goto } from '$app/navigation';
  import { page } from '$app/stores';
  import { onMount } from 'svelte';

  let nickname = $state('');
  let isLoading = $state(false);

  // Get table code from URL params
  let tableCode = $derived($page.params.code || '');

  async function continueToMenu() {
    if (!nickname.trim()) {
      alert('Enter your name or nickname');
      return;
    }

    isLoading = true;
    try {
      const response = await fetch(`http://localhost:8080/api/tables/${tableCode}/guest-sessions`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          nickname: nickname.trim()
        }),
      });

      if (response.ok) {
        const data = await response.json();
        // Store session data
        localStorage.setItem('guestSession', JSON.stringify(data));
        goto('/menu');
      } else {
        const error = await response.text();
        alert(`Error: ${response.status} - ${error}`);
      }
    } catch (error) {
      console.error('Error creating guest session:', error);
      alert('Network error contacting server');
    } finally {
      isLoading = false;
    }
  }
</script>

<svelte:head>
  <title>Willkommen - Ngon Ngon</title>
</svelte:head>

<!-- Keep layout only, remove custom background -->
<div class="min-h-screen flex items-center justify-center p-4">
  <div class="w-full max-w-md">
    
    <!-- Welcome Card -->
    <div class="bg-gray-800 rounded-3xl shadow-2xl overflow-hidden border border-gray-700">
      
      <!-- Header with gradient -->
      <div class="bg-gradient-to-r from-yellow-400 via-amber-400 to-orange-400 p-8 text-center">
        <div class="inline-flex items-center justify-center w-20 h-20 bg-white/20 backdrop-blur-sm rounded-full mb-4">
          <span class="material-symbols-outlined fill text-6xl text-white">
            storefront
          </span>
        </div>
        <h1 class="text-3xl font-bold text-white mb-2">
          Willkommen bei<br/>Ngon Ngon
        </h1>
        <p class="text-white/90 text-sm">
          Geben Sie Ihren Namen ein, um zu beginnen
        </p>
      </div>

      <!-- Content -->
      <div class="p-8">
        
        <!-- Table Info -->
        <div class="bg-gradient-to-br from-gray-700 to-gray-600 rounded-2xl p-6 mb-6 text-center border-2 border-yellow-400/50">
          <div class="flex items-center justify-center gap-3 mb-2">
            <span class="material-symbols-outlined text-yellow-400">
              table_restaurant
            </span>
            <p class="text-gray-300 text-sm font-medium">
              Sie sind am Tisch
            </p>
          </div>
          <p class="text-3xl font-bold text-white">
            {tableCode || 'T1'}
          </p>
        </div>

        <!-- Input Field -->
        <div class="mb-6">
          <label class="block mb-2">
            <p class="text-gray-200 text-sm font-semibold mb-2 flex items-center gap-2">
              <span class="material-symbols-outlined text-yellow-400 text-lg">
                person
              </span>
              Ihr Name oder Spitzname
            </p>
            <input
              bind:value={nickname}
              type="text"
              class="w-full px-4 py-4 rounded-xl border-2 border-gray-600 bg-gray-700 text-white placeholder:text-gray-500 focus:border-yellow-400 focus:ring-4 focus:ring-yellow-400/20 transition-all font-medium"
              placeholder="z.B. Max Mustermann"
              required
              onkeypress={(e) => e.key === 'Enter' && continueToMenu()}
            />
          </label>
        </div>

        <!-- Continue Button -->
        <button
          onclick={continueToMenu}
          disabled={isLoading || !nickname.trim()}
          class="w-full bg-gradient-to-r from-yellow-400 via-amber-400 to-orange-400 hover:from-yellow-500 hover:via-amber-500 hover:to-orange-500 text-white font-bold py-4 px-6 rounded-xl shadow-lg hover:shadow-xl transition-all duration-300 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2 text-lg"
        >
          {#if isLoading}
            <span class="animate-spin material-symbols-outlined">refresh</span>
            <span>Moment bitte...</span>
          {:else}
            <span>Zum Menü</span>
            <span class="material-symbols-outlined">arrow_forward</span>
          {/if}
        </button>

        <!-- Info Text -->
        <p class="text-center text-gray-400 text-xs mt-6">
          Mit dem Fortfahren akzeptieren Sie unsere Nutzungsbedingungen
        </p>
      </div>
    </div>

    <!-- Footer -->
    <div class="text-center mt-6">
      <p class="text-gray-400 text-sm flex items-center justify-center gap-2">
        <span class="material-symbols-outlined text-yellow-500 text-lg">restaurant</span>
        <span>Genießen Sie Ihr Essen!</span>
      </p>
    </div>

  </div>
</div>

<style>
  .material-symbols-outlined.fill {
    font-variation-settings: 'FILL' 1;
  }
</style>
