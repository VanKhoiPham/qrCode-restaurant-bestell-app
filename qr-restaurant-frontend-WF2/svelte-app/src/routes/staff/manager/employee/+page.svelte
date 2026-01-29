
<script lang="ts">
  import { onMount } from 'svelte';
  import { 
    UserPlus, 
    Search, 
    Shield, 
    Mail, 
    Lock,
    Loader2,
    AlertCircle,
    CheckCircle
  } from 'lucide-svelte';
  import {
    fetchAllStaff,
    createStaffMember,
    updateStaffMember,
    deleteStaffMember,
    type StaffMember,
    type CreateStaffRequest,
    ManagerApiError
  } from '$lib/managerApi';

  let staff: StaffMember[] = [];
  let showModal = false;
  let editingStaff: Partial<StaffMember> & { password?: string } = {};
  let searchTerm = '';
  
  // Loading and error states
  let isLoading = true;
  let isSaving = false;
  let error: string | null = null;
  let successMessage: string | null = null;

  onMount(async () => {
    await loadStaff();
  });

  async function loadStaff() {
    try {
      isLoading = true;
      error = null;
      staff = await fetchAllStaff();
    } catch (e) {
      if (e instanceof ManagerApiError) {
        error = `Failed to load staff: ${e.message}`;
      } else {
        error = 'Failed to load staff. Please try again.';
      }
      console.error('Error loading staff:', e);
    } finally {
      isLoading = false;
    }
  }

  async function handleSave() {
    if (!editingStaff.displayName || !editingStaff.username || !editingStaff.email || !editingStaff.role) {
      alert('Please fill in all required fields');
      return;
    }

    try {
      isSaving = true;
      
      if (editingStaff.id) {
        // Update existing staff
        const updated = await updateStaffMember(editingStaff.id, {
          username: editingStaff.username,
          displayName: editingStaff.displayName,
          email: editingStaff.email,
          role: editingStaff.role,
          password: editingStaff.password
        });
        staff = staff.map(s => s.id === editingStaff.id ? updated : s);
        showSuccess('Staff member updated successfully');
      } else {
        // Create new staff
        const requestData: CreateStaffRequest = {
          username: editingStaff.username,
          password: editingStaff.password || 'changeme123',
          displayName: editingStaff.displayName,
          email: editingStaff.email,
          role: editingStaff.role,
          active: true
        };
        const newStaff = await createStaffMember(requestData);
        staff = [...staff, newStaff];
        showSuccess('Staff member created successfully');
      }
      
      showModal = false;
      editingStaff = {};
    } catch (e) {
      if (e instanceof ManagerApiError) {
        showError(`Failed to save staff: ${e.message}`);
      } else {
        showError('Failed to save staff. Please try again.');
      }
      console.error('Error saving staff:', e);
    } finally {
      isSaving = false;
    }
  }

  async function handleToggleActive(id: number, currentActive: boolean) {
    try {
      const updated = await updateStaffMember(id, { active: !currentActive });
      staff = staff.map(s => s.id === id ? updated : s);
      showSuccess(`Staff member ${updated.active ? 'activated' : 'deactivated'}`);
    } catch (e) {
      if (e instanceof ManagerApiError) {
        showError(`Failed to toggle status: ${e.message}`);
      } else {
        showError('Failed to toggle status. Please try again.');
      }
      console.error('Error toggling staff status:', e);
    }
  }

  async function handleDelete(id: number) {
    if (!confirm('Are you sure you want to delete this staff member?')) return;
    
    try {
      await deleteStaffMember(id);
      staff = staff.filter(s => s.id !== id);
      showSuccess('Staff member deleted successfully');
    } catch (e) {
      if (e instanceof ManagerApiError) {
        showError(`Failed to delete staff: ${e.message}`);
      } else {
        showError('Failed to delete staff. Please try again.');
      }
      console.error('Error deleting staff:', e);
    }
  }

  function handleEdit(member: StaffMember) {
    editingStaff = { ...member, password: '' };
    showModal = true;
  }

  function openNew() {
    editingStaff = { role: 'WAITER', password: '' };
    showModal = true;
  }

  function showSuccess(message: string) {
    successMessage = message;
    setTimeout(() => successMessage = null, 3000);
  }

  function showError(message: string) {
    error = message;
    setTimeout(() => error = null, 5000);
  }

  $: filteredStaff = staff.filter(s => 
    s.displayName.toLowerCase().includes(searchTerm.toLowerCase()) || 
    s.email.toLowerCase().includes(searchTerm.toLowerCase())
  );
</script>

<div class="space-y-6">
  <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
    <div>
      <h2 class="text-2xl font-bold text-slate-800">Staff Management</h2>
      <p class="text-slate-500">Manage accounts, roles, and access permissions.</p>
    </div>
    <button 
      on:click={openNew}
      class="flex items-center justify-center gap-2 bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2 rounded-lg transition-colors"
    >
      <UserPlus size={20} />
      New Staff Account
    </button>
  </div>

  <!-- Success Message -->
  {#if successMessage}
    <div class="bg-green-50 border border-green-200 text-green-800 px-4 py-3 rounded-lg flex items-center gap-2">
      <CheckCircle size={20} />
      <span>{successMessage}</span>
    </div>
  {/if}

  <!-- Error Message -->
  {#if error}
    <div class="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded-lg flex items-center gap-2">
      <AlertCircle size={20} />
      <span>{error}</span>
    </div>
  {/if}

  <!-- Loading State -->
  {#if isLoading}
    <div class="flex items-center justify-center py-12">
      <div class="text-center">
        <Loader2 class="animate-spin text-blue-600 mx-auto mb-2" size={40} />
        <p class="text-slate-500">Loading staff members...</p>
      </div>
    </div>
  {:else}
  <div class="bg-white rounded-xl shadow-sm border border-slate-100 overflow-hidden">
    <!-- Toolbar -->
    <div class="p-4 border-b border-slate-100 flex gap-4">
      <div class="relative flex-1 max-w-md">
        <Search class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
        <input 
          type="text" 
          bind:value={searchTerm}
          placeholder="Search by name or email..." 
          class="pl-10 pr-4 py-2 w-full border border-slate-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
        />
      </div>
    </div>

    <!-- Table -->
    <div class="overflow-x-auto">
      <table class="w-full text-left border-collapse">
        <thead>
          <tr class="bg-slate-50 text-slate-500 text-sm border-b border-slate-100">
            <th class="px-6 py-3 font-medium">Employee</th>
            <th class="px-6 py-3 font-medium">Role</th>
            <th class="px-6 py-3 font-medium">Status</th>
            <th class="px-6 py-3 font-medium text-right">Actions</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-slate-100">
          {#each filteredStaff as member (member.id)}
            <tr class="hover:bg-slate-50 transition-colors">
              <td class="px-6 py-4">
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 rounded-full bg-slate-200 flex items-center justify-center text-slate-600 font-bold">
                    {member.displayName.charAt(0)}
                  </div>
                  <div>
                    <p class="font-medium text-slate-800">{member.displayName}</p>
                    <p class="text-xs text-slate-500">{member.email}</p>
                  </div>
                </div>
              </td>
              <td class="px-6 py-4">
                <span class={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-medium border ${
                  member.role === 'MANAGER' ? 'bg-purple-50 text-purple-700 border-purple-200' :
                  member.role === 'KITCHEN' ? 'bg-orange-50 text-orange-700 border-orange-200' :
                  'bg-blue-50 text-blue-700 border-blue-200'
                }`}>
                  <Shield size={12} />
                  {member.role}
                </span>
              </td>
              <td class="px-6 py-4">
                <span class={`px-2 py-1 rounded-full text-xs font-bold ${
                  member.active ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                }`}>
                  {member.active ? 'Active' : 'Deactivated'}
                </span>
              </td>
              <td class="px-6 py-4 text-right">
                <div class="flex justify-end gap-2">
                  <button 
                    on:click={() => handleEdit(member)}
                    class="text-slate-400 hover:text-indigo-600 p-2 hover:bg-indigo-50 rounded"
                  >
                    Edit
                  </button>
                  <button 
                    on:click={() => handleToggleActive(member.id, member.active)}
                    class="text-slate-400 hover:text-slate-600 p-2 hover:bg-slate-100 rounded"
                  >
                     {member.active ? 'Block' : 'Unblock'}
                  </button>
                  <button 
                    on:click={() => handleDelete(member.id)}
                    class="text-slate-400 hover:text-red-600 p-2 hover:bg-red-50 rounded"
                  >
                    Delete
                  </button>
                </div>
              </td>
            </tr>
          {/each}
        </tbody>
      </table>
    </div>
  </div>
  {/if}

  <!-- Modal -->
  {#if showModal}
    <div class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-xl shadow-xl w-full max-w-md">
        <div class="px-6 py-4 border-b border-slate-100 flex justify-between items-center">
          <h3 class="font-bold text-lg">{editingStaff.id ? 'Edit Staff' : 'Add New Staff'}</h3>
          <button on:click={() => showModal = false} class="text-slate-400 hover:text-slate-600">&times;</button>
        </div>
        <form on:submit|preventDefault={handleSave} class="p-6 space-y-4">
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">Display Name</label>
            <input 
              required
              type="text" 
              bind:value={editingStaff.displayName}
              class="w-full border border-slate-300 rounded-lg px-3 py-2 focus:ring-2 focus:ring-indigo-500 outline-none"
            />
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">Username</label>
            <input 
              required
              type="text" 
              bind:value={editingStaff.username}
              class="w-full border border-slate-300 rounded-lg px-3 py-2 focus:ring-2 focus:ring-indigo-500 outline-none"
            />
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">Email</label>
            <div class="relative">
              <Mail class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
              <input 
                required
                type="email" 
                bind:value={editingStaff.email}
                class="w-full pl-10 pr-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-indigo-500 outline-none"
              />
            </div>
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">Role</label>
            <select 
              bind:value={editingStaff.role}
              required
              class="w-full border border-slate-300 rounded-lg px-3 py-2 focus:ring-2 focus:ring-indigo-500 outline-none"
            >
              <option value="KITCHEN">Kitchen</option>
              <option value="WAITER">Waiter</option>
              <option value="MANAGER">Manager</option>
            </select>
          </div>

          {#if !editingStaff.id}
             <div>
                <label class="block text-sm font-medium text-slate-700 mb-1">Password</label>
                <div class="relative">
                  <Lock class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                  <input 
                    type="password" 
                    bind:value={editingStaff.password}
                    placeholder="Default: changeme123"
                    class="w-full pl-10 pr-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-indigo-500 outline-none"
                  />
                </div>
                <p class="text-xs text-slate-500 mt-1">Leave blank for default password (changeme123)</p>
             </div>
          {/if}

          <div class="flex justify-end gap-3 pt-4">
            <button 
              type="button"
              on:click={() => showModal = false}
              disabled={isSaving}
              class="px-4 py-2 text-slate-600 hover:bg-slate-100 rounded-lg transition-colors disabled:opacity-50"
            >
              Cancel
            </button>
            <button 
              type="submit"
              disabled={isSaving}
              class="px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 transition-colors flex items-center gap-2 disabled:opacity-50"
            >
              {#if isSaving}
                <Loader2 class="animate-spin" size={16} />
              {/if}
              {isSaving ? 'Saving...' : 'Save Account'}
            </button>
          </div>
        </form>
      </div>
    </div>
  {/if}
</div>
