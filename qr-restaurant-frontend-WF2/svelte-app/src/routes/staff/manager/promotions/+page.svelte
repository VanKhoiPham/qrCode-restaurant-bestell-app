
<script lang="ts">
  import { onMount } from 'svelte';
  import { 
    Tag, 
    Plus, 
    Calendar, 
    Clock,
    Loader2,
    AlertCircle,
    CheckCircle,
    X,
    Pencil,
    Trash2
  } from 'lucide-svelte';
  import { 
    fetchAllPromotions, 
    createPromotion, 
    updatePromotion, 
    deletePromotion, 
    togglePromotionStatus,
    type Promotion,
    type CreatePromotionRequest, 
    ManagerApiError
  } from '$lib/managerApi';

  let promos: Promotion[] = [];
  let isLoading = true;
  let error: string | null = null;
  let successMessage: string | null = null;
  let isProcessing = false;

  // Create/Edit Modal State
  let showCreateModal = false;
  let editingId: number | null = null; // Track if we are editing
  let targetInput = ''; 
  let newPromo: CreatePromotionRequest = {
      name: '',
      description: '',
      code: '',
      discountType: 'PERCENTAGE',
      discountValue: 0,
      scope: 'GLOBAL',
      minOrderValue: 0,
      startDate: new Date().toISOString().slice(0, 16),
      endDate: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString().slice(0, 16),
      isActive: true,
      targets: []
  };

  onMount(loadData);

  async function loadData() {
    try {
      isLoading = true;
      promos = await fetchAllPromotions();
    } catch (e) {
      error = 'Failed to load promotions';
      console.error(e);
    } finally {
      isLoading = false;
    }
  }

  async function toggleActive(promo: Promotion) {
    if (isProcessing) return;
    try {
      const originalState = promo.isActive;
      // Optimistic update
      promos = promos.map(p => p.id === promo.id ? { ...p, isActive: !p.isActive } : p);
      
      await togglePromotionStatus(promo.id, !promo.isActive);
      showSuccess(`Promotion "${promo.name}" ${!originalState ? 'activated' : 'deactivated'}`);
    } catch (e) {
        // Revert
        promos = promos.map(p => p.id === promo.id ? { ...p, isActive: promo.isActive } : p);
        showError('Failed to update status');
        console.error(e);
    }
  }



  async function handleDelete(id: number) {
      if (!confirm('Are you sure you want to delete this promotion?')) return;
      try {
          isProcessing = true;
          await deletePromotion(id);
          promos = promos.filter(p => p.id !== id);
          showSuccess('Promotion deleted');
      } catch (e) {
          showError('Failed to delete promotion');
          console.error(e);
      } finally {
          isProcessing = false;
      }
  }

  function handleCreate() {
      editingId = null;
      newPromo = {
          name: '',
          description: '',
          code: '',
          discountType: 'PERCENTAGE',
          discountValue: 0,
          scope: 'GLOBAL',
          minOrderValue: 0,
          startDate: new Date().toISOString().slice(0, 16),
          endDate: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString().slice(0, 16),
          isActive: true,
          targets: []
      };
      targetInput = '';
      showCreateModal = true;
  }
  
  function handleEdit(promo: Promotion) {
      editingId = promo.id;
      // Populate form
      newPromo = {
          name: promo.name,
          description: promo.description,
          code: (promo as any).code || '', // Assuming code might be missing in type but present in obj
          discountType: promo.discountType,
          discountValue: promo.discountValue,
          scope: (promo as any).scope || 'GLOBAL',
          minOrderValue: (promo as any).minOrderValue || 0,
          startDate: new Date(promo.startDate).toISOString().slice(0, 16),
          endDate: new Date(promo.endDate).toISOString().slice(0, 16),
          isActive: promo.isActive,
          targets: (promo as any).targets || []
      };

      // Handle Targets Input
      if (newPromo.targets && newPromo.targets.length > 0) {
          targetInput = newPromo.targets[0].targetId;
      } else {
          targetInput = '';
      }

      showCreateModal = true;
  }

  async function handleSubmit() {
      if (!newPromo.name || !newPromo.code) {
          alert('Please fill in Name and Code');
          return;
      }

      isProcessing = true;
      try {
          // Prepare payload
          const payload: CreatePromotionRequest = {
              ...newPromo,
              startDate: new Date(newPromo.startDate).toISOString(),
              endDate: new Date(newPromo.endDate).toISOString(),
              targets: []
          };

          if (newPromo.scope !== 'GLOBAL' && targetInput.trim()) {
              payload.targets = [{
                  targetType: newPromo.scope as 'ITEM' | 'CATEGORY' | 'TABLE',
                  targetId: targetInput.trim()
              }];
          }

          if (editingId) {
              const updated = await updatePromotion(editingId, payload);
              promos = promos.map(p => p.id === editingId ? updated : p);
              showSuccess('Promotion updated successfully');
          } else {
              const created = await createPromotion(payload);
              promos = [...promos, created];
              showSuccess('Promotion created successfully');
          }
          
          showCreateModal = false;
      } catch (e) {
          console.error(e);
          showError(editingId ? 'Failed to update promotion' : 'Failed to create promotion');
      } finally {
          isProcessing = false;
      }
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
  <div class="flex justify-between items-center">
    <div>
      <h2 class="text-2xl font-bold text-slate-800">Promotions</h2>
      <p class="text-slate-500">Create happy hours, discounts, and vouchers.</p>
    </div>
    <button 
        on:click={handleCreate}
        class="flex items-center gap-2 bg-pink-600 hover:bg-pink-700 text-white px-4 py-2 rounded-lg transition-colors shadow-sm"
    >
      <Plus size={20} /> New Promotion
    </button>
  </div>

  {#if successMessage}
    <div class="bg-green-50 border border-green-200 text-green-800 px-4 py-3 rounded-lg flex items-center gap-2 animate-fade-in">
      <CheckCircle size={20} />
      <span>{successMessage}</span>
    </div>
  {/if}

  {#if error}
    <div class="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded-lg flex items-center gap-2 animate-fade-in">
      <AlertCircle size={20} />
      <span>{error}</span>
    </div>
  {/if}
  
  {#if isLoading}
    <div class="flex items-center justify-center py-12">
        <Loader2 class="animate-spin text-pink-600" size={40} />
    </div>
  {:else if promos.length === 0}
      <div class="text-center py-12 bg-white rounded-xl border border-slate-100 shadow-sm">
          <p class="text-slate-500">No promotions found. Create one to get started!</p>
      </div>
  {:else}
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {#each promos as promo (promo.id)}
          <div class="bg-white rounded-xl shadow-sm border border-slate-100 overflow-hidden relative group hover:shadow-md transition-shadow">
            <div class={`h-2 w-full ${promo.isActive ? 'bg-pink-500' : 'bg-slate-300'}`}></div>
            <div class="p-6">
              <div class="flex justify-between items-start mb-4">
                <span class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-medium bg-pink-50 text-pink-700 border border-pink-100">
                  <Tag size={12} />
                  {promo.discountType === 'PERCENTAGE' ? 'Percentage' : 'Fixed Amount'}
                </span>
                
                <!-- Toggle Switch -->
                <button 
                    on:click={() => toggleActive(promo)}
                    class={`relative inline-flex h-6 w-11 items-center rounded-full transition-colors focus:outline-none focus:ring-2 focus:ring-pink-500 focus:ring-offset-2 ${promo.isActive ? 'bg-pink-600' : 'bg-slate-200'}`}
                    role="switch"
                    aria-checked={promo.isActive}
                >
                    <span class="sr-only">Enable promotion</span>
                    <span
                        class={`inline-block h-4 w-4 transform rounded-full bg-white transition-transform ${promo.isActive ? 'translate-x-6' : 'translate-x-1'}`}
                    />
                </button>
              </div>

              <h3 class="text-xl font-bold text-slate-800 mb-2 truncate" title={promo.name}>{promo.name}</h3>
              <p class="text-slate-500 text-sm mb-4 min-h-[40px] line-clamp-2" title={promo.description}>{promo.description}</p>
              
              <div class="flex items-center gap-2 mb-4">
                <div class="bg-slate-100 px-3 py-1.5 rounded-lg text-slate-700 font-bold text-sm">
                   {promo.discountType === 'PERCENTAGE' ?  promo.discountValue + '%' : '€' + promo.discountValue} OFF
                </div>
              </div>

              <div class="flex items-center gap-4 text-xs text-slate-500 border-t border-slate-100 pt-4">
                <div class="flex items-center gap-1">
                  <Calendar size={14} />
                  {new Date(promo.startDate).toLocaleDateString()} - {new Date(promo.endDate).toLocaleDateString()}
                </div>
              </div>
            </div>
            
            <!-- Hover Actions -->
            <div class="absolute inset-x-0 bottom-0 bg-white/95 border-t border-slate-100 p-4 flex items-center justify-end gap-2 translate-y-full group-hover:translate-y-0 transition-transform duration-200">
               <button 
                  on:click={() => handleEdit(promo)}
                  class="flex items-center gap-1 px-3 py-1.5 bg-slate-100 text-slate-700 rounded-lg text-sm font-medium hover:bg-slate-200"
                >
                  <Pencil size={14} /> Edit
               </button>
               <button 
                  on:click={() => handleDelete(promo.id)}
                  class="flex items-center gap-1 px-3 py-1.5 bg-red-50 text-red-600 rounded-lg text-sm font-medium hover:bg-red-100"
                >
                  <Trash2 size={14} /> Delete
               </button>
            </div>
          </div>
        {/each}

        <!-- Placeholder for Add New -->
        <button 
            on:click={handleCreate}
            class="border-2 border-dashed border-slate-200 rounded-xl p-6 flex flex-col items-center justify-center text-slate-400 hover:border-pink-300 hover:text-pink-500 hover:bg-pink-50 transition-all group min-h-[250px]"
        >
           <div class="w-12 h-12 rounded-full bg-slate-100 group-hover:bg-white flex items-center justify-center mb-3 transition-colors">
              <Plus size={24} />
           </div>
           <span class="font-medium">Create New Promotion</span>
        </button>
      </div>
  {/if}

  <!-- Create/Edit Modal -->
  {#if showCreateModal}
      <div class="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/50 backdrop-blur-sm">
          <div class="bg-white rounded-xl shadow-xl w-full max-w-2xl max-h-[90vh] overflow-y-auto">
              <div class="p-6 border-b border-slate-100 flex justify-between items-center bg-slate-50/50">
                  <h3 class="text-xl font-bold text-slate-800">{editingId ? 'Edit Promotion' : 'New Promotion'}</h3>
                  <button on:click={() => showCreateModal = false} class="text-slate-400 hover:text-slate-600">
                      <X size={24} />
                  </button>
              </div>
              
              <div class="p-6 space-y-4">
                  <div class="grid grid-cols-2 gap-4">
                      <div class="space-y-1">
                          <label class="text-sm font-medium text-slate-700">Name</label>
                          <input type="text" bind:value={newPromo.name} class="w-full rounded-lg border border-slate-300 text-slate-800 focus:ring-pink-500 focus:border-pink-500" placeholder="e.g. Happy Hour" />
                      </div>
                      <div class="space-y-1">
                          <label class="text-sm font-medium text-slate-700">Code</label>
                          <input type="text" bind:value={newPromo.code} class="w-full rounded-lg border border-slate-300 text-slate-800 focus:ring-pink-500 focus:border-pink-500 uppercase" placeholder="e.g. SUMMER2024" />
                      </div>
                  </div>

                  <div class="space-y-1">
                      <label class="text-sm font-medium text-slate-700">Description</label>
                      <textarea bind:value={newPromo.description} class="w-full rounded-lg border border-slate-300 text-slate-800 focus:ring-pink-500 focus:border-pink-500" rows="2" placeholder="Describe the promotion..."></textarea>
                  </div>

                  <div class="grid grid-cols-2 gap-4">
                      <div class="space-y-1">
                          <label class="text-sm font-medium text-slate-700">Discount Type</label>
                          <select bind:value={newPromo.discountType} class="w-full rounded-lg border border-slate-300 text-slate-800 focus:ring-pink-500 focus:border-pink-500">
                              <option value="PERCENTAGE">Percentage (%)</option>
                              <option value="FIXED_AMOUNT">Fixed Amount (€)</option>
                          </select>
                      </div>
                      <div class="space-y-1">
                          <label class="text-sm font-medium text-slate-700">Value</label>
                          <input type="number" bind:value={newPromo.discountValue} class="w-full rounded-lg border border-slate-300 text-slate-800 focus:ring-pink-500 focus:border-pink-500" min="0" />
                      </div>
                  </div>

                   <div class="grid grid-cols-2 gap-4">
                      <div class="space-y-1">
                          <label class="text-sm font-medium text-slate-700">Start Date</label>
                          <input type="datetime-local" bind:value={newPromo.startDate} class="w-full rounded-lg border border-slate-300 text-slate-800 focus:ring-pink-500 focus:border-pink-500" />
                      </div>
                      <div class="space-y-1">
                          <label class="text-sm font-medium text-slate-700">End Date</label>
                          <input type="datetime-local" bind:value={newPromo.endDate} class="w-full rounded-lg border border-slate-300 text-slate-800 focus:ring-pink-500 focus:border-pink-500" />
                      </div>
                  </div>

                  <div class="space-y-1">
                      <label class="text-sm font-medium text-slate-700">Scope</label>
                       <select bind:value={newPromo.scope} class="w-full rounded-lg border border-slate-300 text-slate-800 focus:ring-pink-500 focus:border-pink-500">
                          <option value="GLOBAL">Global (All orders)</option>
                          <option value="ITEM">Specific Item</option>
                          <option value="CATEGORY">Category</option>
                          <option value="TABLE">Specific Table</option>
                      </select>
                  </div>
                  
                  {#if newPromo.scope !== 'GLOBAL'}
                      <div class="space-y-1 p-4 bg-slate-50 rounded-lg border border-slate-300">
                          <label class="text-sm font-medium text-slate-700 block mb-2">Target ID {newPromo.scope === 'TABLE' ? '(Table ID)' : newPromo.scope === 'ITEM' ? '(Item ID)' : '(Category Name)'}</label>
                          <input type="text" bind:value={targetInput} class="w-full rounded-lg border border-slate-300 text-slate-800 focus:ring-pink-500 focus:border-pink-500" placeholder={`Enter ${newPromo.scope.toLowerCase()} ID/Name`} />
                          <p class="text-xs text-slate-500 mt-1">Currently supports single target.</p>
                      </div>
                  {/if}

                  <div class="space-y-1">
                      <label class="text-sm font-medium text-slate-700">Min Order Value</label>
                      <input type="number" bind:value={newPromo.minOrderValue} class="w-full rounded-lg border border-slate-300 text-slate-800 focus:ring-pink-500 focus:border-pink-500" min="0" />
                  </div>

                   <div class="flex items-center gap-2 pt-2">
                      <input type="checkbox" bind:checked={newPromo.isActive} id="isActive" class="rounded border-slate-300 text-pink-600 focus:ring-pink-500" />
                      <label for="isActive" class="text-sm font-medium text-slate-700">Active status</label>
                  </div>

              </div>

              <div class="p-6 border-t border-slate-100 bg-slate-50/50 flex justify-end gap-3">
                  <button on:click={() => showCreateModal = false} class="px-4 py-2 bg-white border border-slate-300 text-slate-700 rounded-lg font-medium hover:bg-slate-50">Cancel</button>
                   <button on:click={handleSubmit} disabled={isProcessing} class="px-4 py-2 bg-pink-600 text-white rounded-lg font-medium hover:bg-pink-700 disabled:opacity-50 flex items-center gap-2">
                      {#if isProcessing}
                          <Loader2 class="animate-spin" size={18} />
                      {/if}
                      {editingId ? 'Update Promotion' : 'Create Promotion'}
                  </button>
              </div>
          </div>
      </div>
  {/if}
</div>
