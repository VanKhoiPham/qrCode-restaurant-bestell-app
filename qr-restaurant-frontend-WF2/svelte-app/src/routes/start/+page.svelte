<script lang="ts">
  import { goto } from '$app/navigation';

  let nickname = $state('');
  let isLoading = $state(false);

  function continueToMenu() {
    if (!nickname.trim()) {
      alert('Enter your name or nickname');
      return;
    }
    isLoading = true;
    setTimeout(() => {
      localStorage.setItem('nickname', nickname.trim());
      goto('/menu');
    }, 500);
  }
</script>

<svelte:head>
  <title>Welcome</title>
</svelte:head>

<div class="relative flex h-auto min-h-screen w-full flex-col items-center justify-center p-4">
  <div class="flex w-full max-w-md flex-col items-center">
    
    <div class="py-6">
      <div class="flex h-16 w-16 items-center justify-center rounded-full bg-primary/20">
        <span class="material-symbols-outlined text-4xl text-primary">
          restaurant
        </span>
      </div>
    </div>

    <div class="w-full text-center">
      <h1 class="tracking-tight text-3xl font-bold leading-tight pb-2 pt-4 text-white dark:text-white">
        Welcome to Ngon Ngon
      </h1>
      <p class="text-base font-normal leading-normal pb-6 text-gray-300 dark:text-gray-300">
        Enter your name to start your order.
      </p>
    </div>

    <div class="w-full px-4 pb-3 pt-1">
      <div class="flex flex-col w-full">
        <div class="flex w-full items-center justify-center min-w-0 flex-1 py-4">
          <p class="text-2xl font-bold leading-normal text-white dark:text-white">
            You are at Table 1
          </p>
        </div>
      </div>
    </div>

    <div class="w-full px-4 py-3">
      <label class="flex w-full flex-col">
        <p class="text-base font-medium leading-normal pb-2 text-white dark:text-white">
          Your Name or Nickname
        </p>
        <input
          bind:value={nickname}
          class="form-input flex w-full min-w-0 flex-1 resize-none overflow-hidden rounded-lg border-gray-300/50 bg-gray-100 dark:border-white/20 dark:bg-[#493f22] p-4 text-base font-normal leading-normal text-black dark:text-white placeholder:text-gray-600 dark:placeholder:text-[#cbbc90] focus:border-primary focus:ring-2 focus:ring-primary/50"
          placeholder="Enter your name or nickname" />
      </label>
    </div>

    <div class="w-full px-4 py-3">
      <button
        on:click={continueToMenu}
        disabled={isLoading}
        class="flex w-full min-w-[84px] cursor-pointer items-center justify-center overflow-hidden rounded-lg h-12 px-5 bg-primary text-background-dark text-base font-bold leading-normal tracking-[0.015em]">
        <span class="truncate">Continue to Menu</span>
      </button>
    </div>
    
  </div>
</div>
