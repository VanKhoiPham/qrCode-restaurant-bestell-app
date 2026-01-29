<script lang="ts">
  import { onMount } from 'svelte';
  import type { StaffMember, StaffRole } from '$lib/types/staff';
  import { fetchAllStaff, createStaff, updateStaff, toggleStaffStatus } from '$lib/api/staffApi';

  // State Management with Svelte 5 Runes
  let staffList = $state<StaffMember[]>([]);
  let filteredRole = $state<StaffRole | 'ALL'>('ALL');
  let isLoading = $state(false);
  let error = $state<string | null>(null);
  
  // Modal State
  let showForm = $state(false);
  let editingStaff = $state<StaffMember | null>(null);

  // Form State
  let formData = $state({
    username: '',
    password: '',
    displayName: '',
    email: '',
    role: 'WAITER' as StaffRole
  });

  onMount(async () => {
    await loadStaff();
  });

  async function loadStaff() {
    isLoading = true;
    error = null;
    try {
      staffList = await fetchAllStaff();
    } catch (e: any) {
      error = e.message || 'Failed to load staff';
    } finally {
      isLoading = false;
    }
  }

  async function handleSubmit() {
    isLoading = true;
    error = null;
    try {
        if (editingStaff) {
            await updateStaff(editingStaff.id, {
                username: formData.username,
                displayName: formData.displayName,
                email: formData.email,
                role: formData.role,
                ...(formData.password ? { password: formData.password } : {})
            });
        } else {
            await createStaff({
                username: formData.username,
                displayName: formData.displayName,
                email: formData.email,
                role: formData.role,
                password: formData.password,
                active: true
            });
        }
        await loadStaff(); // Reload only after success
        closeForm();
    } catch (e: any) {
        error = e.message || 'Operation failed';
    } finally {
        isLoading = false;
    }
  }

  function openCreateForm() {
    editingStaff = null;
    formData = {
        username: '',
        password: '',
        displayName: '',
        email: '',
        role: 'WAITER'
    };
    showForm = true;
    error = null;
  }

  function openEditForm(staff: StaffMember) {
    editingStaff = staff;
    formData = {
        username: staff.username,
        password: '', // Reset password field
        displayName: staff.displayName,
        email: staff.email,
        role: staff.role
    };
    showForm = true;
    error = null;
  }

  function closeForm() {
    showForm = false;
    editingStaff = null;
    error = null;
  }

  async function handleToggleStatus(staff: StaffMember) {
    // Optimistic update could go here, but let's stick to safe load
    try {
        await toggleStaffStatus(staff.id, !staff.active);
        await loadStaff();
    } catch (e: any) {
        error = e.message || 'Failed to update status';
    }
  }

  // Derived state for filtering
  // Correct Svelte 5 syntax for derived values
  const filteredStaff = $derived(
    filteredRole === 'ALL' 
        ? staffList 
        : staffList.filter(s => s.role === filteredRole)
  );

  const roleColors: Record<StaffRole, string> = {
    MANAGER: 'bg-purple-100 text-purple-800',
    KITCHEN: 'bg-green-100 text-green-800',
    WAITER: 'bg-blue-100 text-blue-800'
  };
</script>

<div class="max-w-6xl mx-auto p-6">
  <!-- Header & Actions -->
  <div class="flex justify-between items-center mb-6">
    <h1 class="text-3xl font-bold text-gray-900">Mitarbeiterverwaltung</h1>
    <button
      onclick={openCreateForm}
      class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors shadow-sm flex items-center gap-2"
    >
        <span class="material-symbols-outlined text-sm">add</span>
        Neuer Mitarbeiter
    </button>
  </div>

  <!-- Error Alert -->
  {#if error}
    <div class="bg-red-50 border-l-4 border-red-500 p-4 mb-4" role="alert">
        <p class="text-red-700">{error}</p>
    </div>
  {/if}

  <!-- Filters -->
  <div class="mb-6 flex flex-wrap gap-2">
    {#each ['ALL', 'MANAGER', 'KITCHEN', 'WAITER'] as role}
        <button
            onclick={() => (filteredRole = role as any)}
            class="px-4 py-2 rounded-md text-sm font-medium transition-colors {filteredRole === role
                ? 'bg-blue-600 text-white shadow-md'
                : 'bg-white text-gray-700 hover:bg-gray-100 border border-gray-200'}"
        >
            {role === 'ALL' ? 'Alle' : role}
        </button>
    {/each}
  </div>

  <!-- Loading State -->
  {#if isLoading && staffList.length === 0}
    <div class="flex justify-center p-12">
        <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
    </div>
  {:else}
      <!-- Staff Table -->
      <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
        <div class="overflow-x-auto">
            <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
                <tr>
                {#each ['Username', 'Name', 'Email', 'Rolle', 'Status', 'Aktionen'] as header}
                    <th class="px-6 py-3 text-left text-xs font-semibold text-gray-500 uppercase tracking-wider">
                        {header}
                    </th>
                {/each}
                </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
                {#each filteredStaff as staff (staff.id)}
                <tr class="hover:bg-gray-50 transition-colors">
                    <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{staff.username}</td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{staff.displayName}</td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{staff.email}</td>
                    <td class="px-6 py-4 whitespace-nowrap">
                        <span class="px-2.5 py-0.5 rounded-full text-xs font-medium {roleColors[staff.role]}">
                            {staff.role}
                        </span>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap">
                        <button 
                            onclick={() => handleToggleStatus(staff)}
                            class="relative inline-flex h-6 w-11 flex-shrink-0 cursor-pointer rounded-full border-2 border-transparent transition-colors duration-200 ease-in-out focus:outline-none focus:ring-2 focus:ring-blue-600 focus:ring-offset-2 {staff.active ? 'bg-green-500' : 'bg-gray-200'}"
                            role="switch"
                            aria-checked={staff.active}
                        >
                            <span class="sr-only">Toggle status</span>
                            <span 
                                aria-hidden="true" 
                                class="pointer-events-none inline-block h-5 w-5 transform rounded-full bg-white shadow ring-0 transition duration-200 ease-in-out {staff.active ? 'translate-x-5' : 'translate-x-0'}"
                            ></span>
                        </button>
                    </td>
                    <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                        <button
                            onclick={() => openEditForm(staff)}
                            class="text-blue-600 hover:text-blue-900 font-medium"
                        >
                            Bearbeiten
                        </button>
                    </td>
                </tr>
                {/each}
                
                {#if filteredStaff.length === 0}
                    <tr>
                        <td colspan="6" class="px-6 py-12 text-center text-gray-500">
                            <span class="material-symbols-outlined text-4xl mb-2 text-gray-400">group_off</span>
                            <p>Keine Mitarbeiter gefunden</p>
                        </td>
                    </tr>
                {/if}
            </tbody>
            </table>
        </div>
      </div>
  {/if}
</div>

<!-- Modal Dialog -->
{#if showForm}
  <div class="fixed inset-0 z-50 overflow-y-auto" aria-labelledby="modal-title" role="dialog" aria-modal="true">
    <!-- Backdrop -->
    <div class="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity" onclick={closeForm}></div>

    <div class="flex min-h-full items-end justify-center p-4 text-center sm:items-center sm:p-0">
      <div class="relative transform overflow-hidden rounded-lg bg-white text-left shadow-xl transition-all sm:my-8 sm:w-full sm:max-w-lg">
        <div class="bg-white px-4 pb-4 pt-5 sm:p-6 sm:pb-4">
            <h3 class="text-xl font-semibold leading-6 text-gray-900 mb-4" id="modal-title">
                {editingStaff ? 'Mitarbeiter bearbeiten' : 'Neuer Mitarbeiter'}
            </h3>
            
            <form id="staffForm" onsubmit={(e) => { e.preventDefault(); handleSubmit(); }} class="space-y-4">
                {#each [
                    { id: 'username', label: 'Username', type: 'text', required: true },
                    { id: 'password', label: 'Passwort', type: 'password', required: !editingStaff, placeholder: editingStaff ? 'Leer lassen wenn unverändert' : '' },
                    { id: 'displayName', label: 'Anzeigename', type: 'text', required: true },
                    { id: 'email', label: 'Email Adresse', type: 'email', required: true }
                ] as field}
                    <div>
                        <label for={field.id} class="block text-sm font-medium text-gray-700">{field.label}</label>
                        <input
                            id={field.id}
                            type={field.type}
                            required={field.required}
                            bind:value={formData[field.id as keyof typeof formData]}
                            placeholder={field.placeholder || ''}
                            class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500 sm:text-sm px-3 py-2 border text-gray-900 placeholder:text-gray-400"
                        />
                    </div>
                {/each}

                <div>
                    <label for="role" class="block text-sm font-medium text-gray-700">Rolle</label>
                    <select
                        id="role"
                        bind:value={formData.role}
                        class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500 sm:text-sm px-3 py-2 border text-gray-900"
                    >
                        <option value="MANAGER">Manager</option>
                        <option value="KITCHEN">Küche</option>
                        <option value="WAITER">Kellner</option>
                    </select>
                </div>
            </form>
        </div>
        <div class="bg-gray-50 px-4 py-3 sm:flex sm:flex-row-reverse sm:px-6">
            <button
                type="submit"
                form="staffForm"
                disabled={isLoading}
                class="inline-flex w-full justify-center rounded-md bg-blue-600 px-3 py-2 text-sm font-semibold text-white shadow-sm hover:bg-blue-500 sm:ml-3 sm:w-auto disabled:opacity-50"
            >
                {isLoading ? 'Speichern...' : 'Speichern'}
            </button>
            <button
                type="button"
                onclick={closeForm}
                class="mt-3 inline-flex w-full justify-center rounded-md bg-white px-3 py-2 text-sm font-semibold text-gray-900 shadow-sm ring-1 ring-inset ring-gray-300 hover:bg-gray-50 sm:mt-0 sm:w-auto"
            >
                Abbrechen
            </button>
        </div>
      </div>
    </div>
  </div>
{/if}
