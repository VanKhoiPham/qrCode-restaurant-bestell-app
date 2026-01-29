
<script lang="ts">
  import { onMount } from 'svelte';
  import { Download, Calendar, Loader2, AlertCircle } from 'lucide-svelte';
  import { 
    fetchRevenueReport, 
    type RevenueReport, 
    type ReportPeriod,
    ManagerApiError 
  } from '$lib/managerApi';

  // State variables
  let report: RevenueReport | null = null;
  let selectedPeriod: ReportPeriod = 'week';
  let isLoading = true;
  let error: string | null = null;

  // Chart data transformed from backend
  let chartData: { name: string; revenue: number; orders: number; }[] = [];
  let maxRevenue = 1;
  let maxOrders = 1;
  
  // Summary statistics
  let grossRevenue = 0;
  let totalOrders = 0;
  let avgTicket = 0;

  onMount(async () => {
    await loadReport();
  });

  async function loadReport() {
    try {
      isLoading = true;
      error = null;
      report = await fetchRevenueReport(selectedPeriod);
      
      // Transform dailyBreakdown to chart format
      if (report?.dailyBreakdown && report.dailyBreakdown.length > 0) {
        chartData = report.dailyBreakdown.map(day => ({
          name: new Date(day.date).toLocaleDateString('en-US', { weekday: 'short' }),
          revenue: day.revenue,
          orders: day.billCount
        }));
      } else {
        chartData = [];
      }
      
      // Calculate max values for chart scaling
      maxRevenue = chartData.length > 0 ? Math.max(...chartData.map(d => d.revenue)) : 1;
      maxOrders = chartData.length > 0 ? Math.max(...chartData.map(d => d.orders)) : 1;
      
      // Calculate summary stats
      grossRevenue = report?.totalRevenue || 0;
      totalOrders = chartData.reduce((sum, d) => sum + d.orders, 0);
      avgTicket = report?.averageBillAmount || 0;
      
    } catch (e) {
      if (e instanceof ManagerApiError) {
        error = `Failed to load report: ${e.message}`;
      } else {
        error = 'Failed to load revenue report. Please try again.';
      }
      console.error('Error loading report:', e);
      chartData = [];
    } finally {
      isLoading = false;
    }
  }

  async function handlePeriodChange() {
    await loadReport();
  }
</script>

<div class="space-y-6">
  <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
    <div>
      <h2 class="text-2xl font-bold text-slate-800">Revenue Reports</h2>
      <p class="text-slate-500">Analyze financial performance.</p>
    </div>
    <div class="flex gap-2">
       <button class="flex items-center gap-2 bg-white border border-slate-300 text-slate-700 px-4 py-2 rounded-lg hover:bg-slate-50">
          <Calendar size={18} />
          <span>Last 7 Days</span>
       </button>
       <button class="flex items-center gap-2 bg-emerald-600 hover:bg-emerald-700 text-white px-4 py-2 rounded-lg transition-colors">
        <Download size={18} />
        Export CSV
      </button>
    </div>
  </div>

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
        <p class="text-slate-500">Loading report...</p>
      </div>
    </div>
  {:else}
  <!-- Summary Cards -->
  <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
     <div class="bg-white p-6 rounded-xl shadow-sm border border-slate-100">
        <h4 class="text-slate-500 text-sm font-medium mb-1">Gross Revenue</h4>
        <p class="text-3xl font-bold text-slate-800">€{grossRevenue.toFixed(2)}</p>
        <span class="text-xs text-slate-400 font-medium">{report?.startDate || ''} - {report?.endDate || ''}</span>
     </div>
     <div class="bg-white p-6 rounded-xl shadow-sm border border-slate-100">
        <h4 class="text-slate-500 text-sm font-medium mb-1">Total Bills</h4>
        <p class="text-3xl font-bold text-slate-800">{totalOrders}</p>
        <span class="text-xs text-slate-400 font-medium">{report?.billCount || 0} bills</span>
     </div>
     <div class="bg-white p-6 rounded-xl shadow-sm border border-slate-100">
        <h4 class="text-slate-500 text-sm font-medium mb-1">Avg. Ticket Size</h4>
        <p class="text-3xl font-bold text-slate-800">€{avgTicket.toFixed(2)}</p>
        <span class="text-xs text-slate-400 font-medium">Per bill</span>
     </div>
  </div>

  <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
    <!-- Revenue Chart (CSS Implementation) -->
    <div class="bg-white p-6 rounded-xl shadow-sm border border-slate-100 h-96 flex flex-col">
      <h3 class="font-bold text-lg text-slate-800 mb-6">Revenue Over Time</h3>
      <div class="flex-1 flex gap-4">
        <!-- Y-axis labels -->
        <div class="flex flex-col justify-between text-xs text-slate-400 pr-2 w-12 text-right">
          <span>3200</span>
          <span>2400</span>
          <span>1600</span>
          <span>800</span>
          <span>0</span>
        </div>
        
        <!-- Chart area -->
        <div class="flex-1 flex items-end justify-between gap-2 h-full">
          {#each chartData as data}
            <div class="flex flex-col items-center gap-2 flex-1 h-full group relative justify-end">
              <div class="bg-blue-500 w-full rounded-t-sm hover:bg-blue-600 transition-all relative" style="height: {(data.revenue / maxRevenue) * 100}%; min-height: 4px;">
                <!-- Tooltip -->
                <div class="absolute bottom-full left-1/2 -translate-x-1/2 mb-2 bg-slate-800 text-white text-xs py-1 px-2 rounded opacity-0 group-hover:opacity-100 transition-opacity whitespace-nowrap z-10">
                  €{data.revenue}
                </div>
              </div>
              <span class="text-xs text-slate-500">{ data.name}</span>
            </div>
          {/each}
        </div>
      </div>
    </div>

    <!-- Orders Chart (Line Chart with Y-axis) -->
    <div class="bg-white p-6 rounded-xl shadow-sm border border-slate-100 h-96 flex flex-col">
      <h3 class="font-bold text-lg text-slate-800 mb-6">Order Volume</h3>
      <div class="flex-1 flex gap-4">
        <!-- Y-axis labels -->
        <div class="flex flex-col justify-between text-xs text-slate-400 pr-2 w-12 text-right">
          <span>120</span>
          <span>90</span>
          <span>60</span>
          <span>30</span>
          <span>0</span>
        </div>
        
        <!-- Chart area -->
        <div class="flex-1 flex items-end justify-between gap-2 relative">
          <!-- Grid lines -->
          <div class="absolute inset-0 flex flex-col justify-between pointer-events-none">
            <div class="border-b border-slate-100 w-full"></div>
            <div class="border-b border-slate-100 w-full"></div>
            <div class="border-b border-slate-100 w-full"></div>
            <div class="border-b border-slate-100 w-full"></div>
            <div class="border-b border-slate-100 w-full"></div>
          </div>
          
          {#each chartData as data, i}
            <div class="flex flex-col items-center flex-1 h-full justify-end z-10 group relative">
              <div class="relative w-full flex justify-center h-full">
                <!-- Data point -->
                <div class="absolute w-3 h-3 bg-purple-500 rounded-full border-2 border-white shadow-sm hover:scale-125 transition-transform z-20" 
                     style="bottom: calc({(data.orders / maxOrders) * 100}% - 6px)">
                  <!-- Tooltip -->
                  <div class="absolute bottom-full left-1/2 -translate-x-1/2 mb-2 bg-slate-800 text-white text-xs py-1 px-2 rounded opacity-0 group-hover:opacity-100 transition-opacity whitespace-nowrap">
                    {data.orders} Orders
                  </div>
                </div>
                
                <!-- Connecting line to next point (using CSS gradient trick) -->
                {#if i < chartData.length - 1}
                  <svg class="absolute top-0 left-1/2 w-full h-full pointer-events-none" style="overflow: visible;">
                    <line 
                      x1="0" 
                      y1="{100 - (data.orders / maxOrders) * 100}%" 
                      x2="100%" 
                      y2="{100 - (chartData[i + 1].orders / maxOrders) * 100}%" 
                      stroke="#a855f7" 
                      stroke-width="2"
                    />
                  </svg>
                {/if}
              </div>
              <span class="text-xs text-slate-500 mt-2">{data.name}</span>
            </div>
          {/each}
        </div>
      </div>
    </div>
  </div>

  <!-- Breakdown by Category -->
  <div class="bg-white rounded-xl shadow-sm border border-slate-100 overflow-hidden">
    <div class="p-6 border-b border-slate-100">
       <h3 class="font-bold text-lg text-slate-800">Category Performance</h3>
    </div>
    <div class="p-6">
       <div class="space-y-4">
          {#if report?.revenueByCategory && report.revenueByCategory.length > 0}
            {@const categoryTotal = report.revenueByCategory.reduce((sum, cat) => sum + cat.revenue, 0)}
            {#each report.revenueByCategory as item, index}
              {@const colors = ['bg-blue-500', 'bg-indigo-500', 'bg-orange-500', 'bg-purple-500', 'bg-green-500']}
              {@const percentNum = categoryTotal > 0 ? (item.revenue / categoryTotal) * 100 : 0}
              {@const percentDisplay = percentNum.toFixed(1)}
              <div>
                 <div class="flex justify-between text-sm mb-1">
                    <span class="font-medium text-slate-700">{item.category}</span>
                    <span class="text-slate-500">€{item.revenue.toLocaleString()} ({percentDisplay}%)</span>
                 </div>
                 <div class="w-full bg-slate-100 rounded-full h-2.5">
                    <div class={`${colors[index % colors.length]} h-2.5 rounded-full`} style="width: {percentNum}%"></div>
                 </div>
              </div>
            {/each}
          {:else}
            <p class="text-slate-400 text-sm text-center py-4">No category data available</p>
          {/if}
       </div>
    </div>
  </div>
  {/if}
</div>

