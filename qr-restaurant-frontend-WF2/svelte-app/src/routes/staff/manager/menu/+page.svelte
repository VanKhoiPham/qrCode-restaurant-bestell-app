

<script lang="ts">
  import { onMount } from 'svelte';
  import { 
    Plus, 
    Search, 
    Filter, 
    Edit, 
    Trash2, 
    Eye, 
    EyeOff, 
    Image as ImageIcon,
    Loader2,
    AlertCircle
  } from 'lucide-svelte';
  import { 
    fetchAllMenuItems,
    createMenuItem,
    updateMenuItem,
    deleteMenuItem,
    toggleMenuItemStatus,
    type ManagerMenuItem,
    type CreateMenuItemRequest,
    ManagerApiError
  } from '$lib/managerApi';
  import { MenuCategory } from '$lib/types';

  let items: ManagerMenuItem[] = [];
  let isEditing = false;
  let currentItem: Partial<ManagerMenuItem> = {};
  let filterCategory = 'ALL';
  let searchTerm = '';
  
  // Loading and error states
  let isLoading = true;
  let isSaving = false;
  let error: string | null = null;
  let successMessage: string | null = null;

  $: filteredItems = items.filter(item => {
    const matchesCategory = filterCategory === 'ALL' || item.category === filterCategory;
    const matchesSearch = item.name.toLowerCase().includes(searchTerm.toLowerCase());
    return matchesCategory && matchesSearch;
  });

  // Load menu items on component mount
  onMount(async () => {
    await loadMenuItems();
  });

  async function loadMenuItems() {
    try {
      isLoading = true;
      error = null;
      items = await fetchAllMenuItems();
    } catch (e) {
      if (e instanceof ManagerApiError) {
        error = `Failed to load menu items: ${e.message}`;
      } else {
        error = 'Failed to load menu items. Please try again.';
      }
      console.error('Error loading menu items:', e);
    } finally {
      isLoading = false;
    }
  }

  async function handleDelete(id: number) {
    if (!confirm('Are you sure you want to delete this item?')) return;
    
    try {
      await deleteMenuItem(id);
      items = items.filter(i => i.id !== id);
      showSuccess('Menu item deleted successfully');
    } catch (e) {
      if (e instanceof ManagerApiError) {
        showError(`Failed to delete item: ${e.message}`);
      } else {
        showError('Failed to delete item. Please try again.');
      }
      console.error('Error deleting menu item:', e);
    }
  }

  async function handleToggleStatus(id: number) {
    const item = items.find(i => i.id === id);
    if (!item) return;
    
    try {
      const updated = await toggleMenuItemStatus(id, !item.active);
      items = items.map(i => i.id === id ? updated : i);
      showSuccess(`Menu item ${updated.active ? 'activated' : 'deactivated'}`);
    } catch (e) {
      if (e instanceof ManagerApiError) {
        showError(`Failed to toggle status: ${e.message}`);
      } else {
        showError('Failed to toggle status. Please try again.');
      }
      console.error('Error toggling menu item status:', e);
    }
  }

  async function handleSave() {
    if (!currentItem.name || !currentItem.price || !currentItem.category) {
      alert('Please fill in all required fields');
      return;
    }

    try {
      isSaving = true;
      
      if (currentItem.id) {
        // Update existing item
        const updated = await updateMenuItem(currentItem.id, {
          name: currentItem.name,
          category: currentItem.category,
          description: currentItem.description,
          price: currentItem.price,
          imageUrl: currentItem.imageUrl,
          tags: currentItem.tags,
          active: currentItem.active
        });
        items = items.map(i => i.id === currentItem.id ? updated : i);
        showSuccess('Menu item updated successfully');
      } else {
        // Create new item
        const requestData: CreateMenuItemRequest = {
          name: currentItem.name,
          category: currentItem.category,
          description: currentItem.description || '',
          price: currentItem.price,
          imageUrl: currentItem.imageUrl,
          tags: currentItem.tags || [],
          active: true
        };
        const newItem = await createMenuItem(requestData);
        items = [...items, newItem];
        showSuccess('Menu item created successfully');
      }
      
      isEditing = false;
      currentItem = {};
    } catch (e) {
      if (e instanceof ManagerApiError) {
        showError(`Failed to save item: ${e.message}`);
      } else {
        showError('Failed to save item. Please try again.');
      }
      console.error('Error saving menu item:', e);
    } finally {
      isSaving = false;
    }
  }

  function openEdit(item: ManagerMenuItem) {
    currentItem = { ...item };
    isEditing = true;
  }

  function openNew() {
    currentItem = { category: 'Main', tags: [], active: true };
    isEditing = true;
  }

  function showSuccess(message: string) {
    successMessage = message;
    setTimeout(() => successMessage = null, 3000);
  }

  function showError(message: string) {
    error = message;
    setTimeout(() => error = null, 5000);
  }
</script>


<div class="space-y-6">
  <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
    <div>
      <h2 class="text-2xl font-bold text-slate-800">Menu Management</h2>
      <p class="text-slate-500">Manage dishes, prices, and availability.</p>
    </div>
    <button 
      on:click={openNew}
      class="flex items-center justify-center gap-2 bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg transition-colors"
    >
      <Plus size={20} />
      Add New Item
    </button>
  </div>

  <!-- Success Message -->
  {#if successMessage}
    <div class="bg-green-50 border border-green-200 text-green-800 px-4 py-3 rounded-lg flex items-center gap-2">
      <svg class="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
        <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd"/>
      </svg>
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
        <p class="text-slate-500">Loading menu items...</p>
      </div>
    </div>
  {:else}
  <!-- Filters -->
  <div class="bg-white p-4 rounded-xl shadow-sm border border-slate-100 flex flex-wrap gap-3 items-center">
    <div class="flex items-center gap-2 text-slate-500 mr-2">
      <Filter size={18} />
      <span class="text-sm font-medium">Filter:</span>
    </div>
    <button 
      on:click={() => filterCategory = 'ALL'}
      class={`px-3 py-1.5 rounded-full text-sm font-medium transition-colors ${filterCategory === 'ALL' ? 'bg-slate-800 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'}`}
    >
      All
    </button>
    {#each Object.values(MenuCategory) as cat}
      <button 
        on:click={() => filterCategory = cat}
        class={`px-3 py-1.5 rounded-full text-sm font-medium transition-colors ${filterCategory === cat ? 'bg-blue-600 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'}`}
      >
        {cat}
      </button>
    {/each}
    
    <div class="ml-auto relative hidden sm:block">
      <Search class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
      <input 
        type="text" 
        bind:value={searchTerm}
        placeholder="Search items..." 
        class="pl-10 pr-4 py-1.5 border border-slate-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-blue-500 w-64"
      />
    </div>
  </div>

  <!-- List -->
  <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
    {#each filteredItems as item (item.id)}
      <div class={`bg-white rounded-xl shadow-sm border overflow-hidden flex flex-col ${item.active ? 'border-slate-100' : 'border-slate-200 opacity-75'}`}>
        <div class="h-40 w-full bg-slate-100 relative">
          {#if item.imageUrl}
            <img src={item.imageUrl} alt={item.name} class="w-full h-full object-cover" />
          {:else}
            <div class="w-full h-full flex items-center justify-center text-slate-400">
              <ImageIcon size={32} />
            </div>
          {/if}
          <div class="absolute top-2 right-2 flex gap-1">
             <span class={`px-2 py-1 rounded text-xs font-bold ${item.active ? 'bg-green-500 text-white' : 'bg-gray-500 text-white'}`}>
               {item.active ? 'Active' : 'Inactive'}
             </span>
          </div>
        </div>
        
        <div class="p-4 flex-1 flex flex-col">
          <div class="flex justify-between items-start mb-2">
            <span class="text-xs font-semibold text-blue-600 bg-blue-50 px-2 py-0.5 rounded">{item.category}</span>
            <span class="font-bold text-slate-800">€{item.price.toFixed(2)}</span>
          </div>
          <h3 class="font-bold text-slate-800 mb-1">{item.name}</h3>
          <p class="text-sm text-slate-500 line-clamp-2 mb-3 flex-1">{item.description}</p>
          
          <div class="flex flex-wrap gap-1 mb-4">
            {#each item.tags as tag}
               <span class="text-xs bg-slate-100 text-slate-600 px-1.5 py-0.5 rounded">#{tag}</span>
            {/each}
          </div>

          <div class="flex items-center gap-2 pt-3 border-t border-slate-100">
            <button 
              on:click={() => openEdit(item)}
              class="flex-1 flex items-center justify-center gap-1.5 text-slate-600 hover:text-blue-600 hover:bg-blue-50 py-1.5 rounded transition-colors text-sm font-medium"
            >
              <Edit size={16} /> Edit
            </button>
            <button 
              on:click={() => handleToggleStatus(item.id)}
              class="p-2 text-slate-600 hover:text-orange-600 hover:bg-orange-50 rounded transition-colors"
              title={item.active ? "Deactivate" : "Activate"}
            >
              {#if item.active}
                <EyeOff size={16} />
              {:else}
                <Eye size={16} />
              {/if}
            </button>
            <button 
               on:click={() => handleDelete(item.id)}
               class="p-2 text-slate-600 hover:text-red-600 hover:bg-red-50 rounded transition-colors"
            >
              <Trash2 size={16} />
            </button>
          </div>
        </div>
      </div>
    {/each}
  </div>

  <!-- Edit/Create Modal -->
  {#if isEditing}
    <div class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-xl shadow-xl w-full max-w-lg overflow-hidden">
        <div class="px-6 py-4 border-b border-slate-100 flex justify-between items-center">
          <h3 class="font-bold text-lg">{currentItem.id ? 'Edit Item' : 'New Menu Item'}</h3>
          <button on:click={() => isEditing = false} class="text-slate-400 hover:text-slate-600">&times;</button>
        </div>
        <form on:submit|preventDefault={handleSave} class="p-6 space-y-4">
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">Name</label>
            <input 
              required
              type="text" 
              bind:value={currentItem.name}
              class="w-full border border-slate-300 rounded-lg px-3 py-2 focus:ring-2 focus:ring-blue-500 outline-none text-slate-900"
            />
          </div>
          
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1">Category</label>
              <select 
                bind:value={currentItem.category}
                class="w-full border border-slate-300 rounded-lg px-3 py-2 focus:ring-2 focus:ring-blue-500 outline-none text-slate-900"
              >
                {#each Object.values(MenuCategory) as c}
                  <option value={c}>{c}</option>
                {/each}
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1">Price (€)</label>
              <input 
                required
                type="number" 
                step="0.01"
                bind:value={currentItem.price}
                class="w-full border border-slate-300 rounded-lg px-3 py-2 focus:ring-2 focus:ring-blue-500 outline-none text-slate-900"
              />
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">Description</label>
            <textarea 
              bind:value={currentItem.description}
              rows="3"
              class="w-full border border-slate-300 rounded-lg px-3 py-2 focus:ring-2 focus:ring-blue-500 outline-none text-slate-900"
            ></textarea>
          </div>

          <div>
             <label class="block text-sm font-medium text-slate-700 mb-1">Image URL (Optional)</label>
             <input 
              type="text" 
              bind:value={currentItem.imageUrl}
              class="w-full border border-slate-300 rounded-lg px-3 py-2 focus:ring-2 focus:ring-blue-500 outline-none text-sm text-slate-900"
              placeholder="https://..."
            />
          </div>

          <div class="flex justify-end gap-3 pt-4">
            <button 
              type="button"
              on:click={() => isEditing = false}
              class="px-4 py-2 text-slate-600 hover:bg-slate-100 rounded-lg transition-colors"
            >
              Cancel
            </button>
            <button 
              type="submit"
              class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
            >
              Save Item
            </button>
          </div>
        </form>
      </div>
    </div>
  {/if}
  
  {#if isSaving}
    <div class="fixed inset-0 bg-black/30 flex items-center justify-center z-50">
      <div class="bg-white rounded-lg p-6 shadow-xl flex items-center gap-3">
        <Loader2 class="animate-spin text-blue-600" size={24} />
        <span class="text-slate-700">Saving...</span>
      </div>
    </div>
  {/if}
  {/if}
</div>
