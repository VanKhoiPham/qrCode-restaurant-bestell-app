<script lang="ts">
  import { goto } from '$app/navigation';
  import { page } from '$app/stores';
  import { setTableId } from '$lib/session';
  import { createBillForGuest } from '$lib/managerApi';
  import { API_BASE_URL } from '$lib/api';

  let nickname = $state('');
  let isLoading = $state(false);

  // Get table code from URL params
  let tableCode = $derived($page.params.code || '');

  async function continueToMenu() {
    if (!nickname.trim()) {
      alert('Bitte geben Sie Ihren Namen ein');
      return;
    }

    isLoading = true;
    const apiUrl = `${API_BASE_URL}/api/tables/${tableCode}/guest-sessions`;
    // DEBUG: Remove this after fixing
    // alert(`Attempting to fetch: ${apiUrl}`); 

    try {
      const response = await fetch(apiUrl, {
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
        // Store guest session ID for API calls
        setTableId(data.id);
        // Also store full session data if needed
        localStorage.setItem('guestSession', JSON.stringify(data));
        
        // ✨ NEW WORKFLOW: Auto-create empty bill for guest
        // Backend will auto-add orders when Kitchen marks them DONE
        try {
          await createBillForGuest(data.id);
          console.log('Bill created for guest session:', data.id);
        } catch (billError) {
          console.warn('Could not create bill (may already exist):', billError);
          // Don't block user - bill might already exist
        }
        
        goto('/menu');
      } else {
        const errorText = await response.text();
        alert(`Server Error: ${response.status}\nURL: ${apiUrl}\nDetails: ${errorText}`);
      }
    } catch (error) {
      console.error('Error creating guest session:', error);
      // Show full error details for debugging
      alert(`Network Error!\n\nFetching: ${apiUrl}\n\nError: ${error instanceof Error ? error.message : String(error)}\n\nPlease check:\n1. Backend is running\n2. Phone and PC are on same WiFi\n3. Windows Firewall allows port 8080`);
    } finally {
      isLoading = false;
    }
  }
</script>

<svelte:head>
  <title>Willkommen - Ngon Ngon</title>
</svelte:head>

<div class="min-h-screen flex items-center justify-center p-4">
  <div class="w-full max-w-sm">
    
    <!-- Welcome Card -->
    <div class="bg-surface-dark rounded-3xl shadow-2xl overflow-hidden border border-border-dark">
      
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
        <div class="bg-background-dark rounded-2xl p-6 mb-6 text-center border-2 border-primary-text/50">
          <div class="flex items-center justify-center gap-3 mb-2">
            <span class="material-symbols-outlined text-primary-text">
              table_restaurant
            </span>
            <p class="text-text-dark-secondary text-sm font-medium">
              Sie sind am Tisch
            </p>
          </div>
          <p class="text-3xl font-bold text-text-dark-primary">
            {tableCode || 'T1'}
          </p>
        </div>

        <!-- Input Field -->
        <div class="mb-6">
          <label class="block mb-2">
            <p class="text-text-dark-primary text-sm font-semibold mb-2 flex items-center gap-2">
              <span class="material-symbols-outlined text-primary-text text-lg">
                person
              </span>
              Ihr Name oder Spitzname
            </p>
            <input
              bind:value={nickname}
              type="text"
              class="w-full px-4 py-4 rounded-xl border-2 border-border-dark bg-background-dark text-text-dark-primary placeholder:text-text-dark-secondary focus:border-primary-text focus:ring-4 focus:ring-primary-text/20 transition-all font-medium"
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
          class="w-full bg-gradient-to-r from-yellow-400 via-amber-400 to-orange-400 hover:from-yellow-500 hover:via-amber-500 hover:to-orange-500 text-background-dark font-bold py-4 px-6 rounded-xl shadow-lg hover:shadow-xl transition-all duration-300 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2 text-lg"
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
        <p class="text-center text-text-dark-secondary text-xs mt-6">
          Mit dem Fortfahren akzeptieren Sie unsere Nutzungsbedingungen
        </p>
      </div>
    </div>

    <!-- Footer -->
    <div class="text-center mt-6">
      <p class="text-text-dark-secondary text-sm flex items-center justify-center gap-2">
        <span class="material-symbols-outlined text-primary-text text-lg">restaurant</span>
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
