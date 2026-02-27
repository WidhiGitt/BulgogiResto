<template>
  <ion-page>
    <ion-header class="ion-no-border">
      <ion-toolbar color="light">
        <ion-title>Dashboard</ion-title>
        <ion-buttons slot="end">
          <ion-button @click="handleLogout">
            <iconify-icon icon="fluent:sign-out-24-regular" style="font-size: 24px;"></iconify-icon>
          </ion-button>
        </ion-buttons>
      </ion-toolbar>
    </ion-header>

    <ion-content class="bg-gray">
      <ion-refresher slot="fixed" @ionRefresh="load($event)">
        <ion-refresher-content />
      </ion-refresher>

      <div class="range-tabs">
        <button v-for="r in ranges" :key="r.key" 
          :class="['range-btn', range === r.key ? 'active' : '']" 
          @click="range = r.key; loadStats()">
          {{ r.label }}
        </button>
      </div>

      <div v-if="loading" class="center-state">
        <ion-spinner name="crescent" color="danger" />
      </div>

      <div v-else class="dashboard-body">
        <div class="stats-grid">
          <div class="stat-card hero">
            <p class="stat-label">Total Pesanan</p>
            <h3 class="stat-val">{{ stats.total_orders }}</h3>
          </div>
          <div class="stat-card">
            <p class="stat-label">Omzet</p>
            <h3 class="stat-val">{{ formatRpShort(stats.revenue) }}</h3>
          </div>
        </div>

        <div v-if="stats.low_stock?.length > 0" class="alert-card">
          <div class="alert-header">
            <iconify-icon icon="fluent:warning-24-filled" style="color: #cf0202;"></iconify-icon>
            <h4 class="alert-title">Stok Hampir Habis</h4>
          </div>
          <div v-for="item in stats.low_stock" :key="item.id_menu" class="alert-row">
            <span>{{ item.name }}</span>
            <span class="stock-num">{{ item.stock }} sisa</span>
          </div>
        </div>

        <div class="card" v-if="stats.top_menus?.length > 0">
          <h4 class="card-title">Menu Terlaris</h4>
          <div v-for="(item, i) in stats.top_menus" :key="i" class="top-row">
            <span class="rank">{{ i + 1 }}</span>
            <span class="top-name">{{ item.menu_name }}</span>
            <div class="bar-wrap">
              <div class="bar" :style="{ width: barWidth(item.total_sold, stats.top_menus[0].total_sold) }" />
            </div>
          </div>
        </div>

        <h4 class="section-title">Manajemen</h4>
        <div class="nav-grid">
          <div class="nav-card" @click="router.push('/admin/OrdersPage')">
            <iconify-icon icon="fluent:clipboard-text-24-regular" class="nav-icon"></iconify-icon>
            <span>Pesanan</span>
          </div>
          <div class="nav-card" @click="router.push('/admin/MenusPage')">
            <iconify-icon icon="fluent:food-24-regular" class="nav-icon"></iconify-icon>
            <span>Menu</span>
          </div>
          <div class="nav-card" @click="router.push('/admin/TablesPage')">
            <iconify-icon icon="fluent:table-24-regular" class="nav-icon"></iconify-icon>
            <span>Meja</span>
          </div>
          <div class="nav-card" @click="router.push('/admin/StockPage')">
            <iconify-icon icon="fluent:box-24-regular" class="nav-icon"></iconify-icon>
            <span>Stok</span>
          </div>
        </div>
      </div>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { 
  IonPage, IonHeader, IonToolbar, IonTitle, IonButtons, 
  IonButton, IonContent, IonSpinner, IonRefresher, 
  IonRefresherContent 
} from '@ionic/vue';
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { statsAPI } from '@/api';
import { useAuth } from '@/composables/useAuth';
import 'iconify-icon';

const router = useRouter();
const { logout } = useAuth();
const stats = ref<any>({});
const loading = ref(true);
const range = ref('today');
const ranges = [
  { key: 'today', label: 'Hari Ini' }, 
  { key: 'week', label: '7 Hari' }, 
  { key: 'month', label: '30 Hari' }
];

// Helper untuk memformat Rupiah
const formatRpShort = (n: any): string => {
  const num = Number(n);
  if (num >= 1_000_000) return 'Rp ' + (num / 1_000_000).toFixed(1) + 'jt';
  if (num >= 1_000) return 'Rp ' + (num / 1_000).toFixed(0) + 'rb';
  return 'Rp ' + num.toLocaleString('id-ID');
};

// Helper untuk lebar bar chart (Fixed)
const barWidth = (val: any, max: any): string => {
  const v = Number(val);
  const m = Number(max);
  
  if (!m || isNaN(m) || m === 0) return '0%';
  
  const percentage = Math.round((v / m) * 100);
  return `${percentage}%`;
};

// Fungsi Load Data
const loadStats = async () => {
  loading.value = true;
  try { 
    // Debug: Cek apakah range yang dikirim benar
    console.log("Mengambil data untuk range:", range.value); 
    
    const res = await statsAPI.get(range.value); 
    
    // Debug: Cek respon dari server
    console.log("Data diterima dari server:", res.data);
    
    // Pastikan struktur data sesuai (jika res.data adalah objek stats)
    stats.value = res.data; 
  } catch (err) {
    console.error("Gagal memuat stats", err);
  } finally {
    loading.value = false;
  }
};

const handleLogout = () => { 
  logout(); 
  router.replace('/login'); 
};

const load = async (e?: any) => { 
  await loadStats(); 
  e?.target?.complete(); 
};

onMounted(loadStats);
</script>

<style scoped>
.bg-gray { --background: #f8f9fa; }
.dashboard-body { padding: 20px; }

/* Filter Tabs */
.range-tabs { display: flex; gap: 10px; padding: 20px 20px 0; }
.range-btn { flex: 1; padding: 10px; border: none; border-radius: 8px; background: #eee; font-weight: 600; font-size: 13px; color: #666; transition: 0.2s; }
.range-btn.active { background: #cf0202; color: white; }

/* Stat Cards */
.stats-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 15px; margin-bottom: 20px; }
.stat-card { background: white; padding: 20px; border-radius: 16px; box-shadow: 0 4px 12px rgba(0,0,0,0.04); }
.stat-card.hero { background: #cf0202; color: white; }
.stat-card.hero .stat-label { color: #ffcccc; }
.stat-label { font-size: 12px; color: #999; margin: 0 0 5px; text-transform: uppercase; }
.stat-val { font-size: 24px; font-weight: 800; margin: 0; }

/* Alert */
.alert-card { background: white; border-left: 4px solid #cf0202; padding: 15px; border-radius: 12px; margin-bottom: 20px; box-shadow: 0 4px 12px rgba(0,0,0,0.04); }
.alert-header { display: flex; align-items: center; gap: 8px; margin-bottom: 10px; }
.alert-title { font-size: 14px; font-weight: 700; color: #cf0202; margin: 0; }
.alert-row { display: flex; justify-content: space-between; font-size: 13px; color: #333; margin-top: 5px; }

/* Chart */
.card { background: white; padding: 20px; border-radius: 16px; margin-bottom: 20px; box-shadow: 0 4px 12px rgba(0,0,0,0.04); }
.card-title { margin: 0 0 15px; font-weight: 700; }
.top-row { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; }
.bar-wrap { flex: 1; background: #eee; height: 6px; border-radius: 3px; }
.bar { height: 6px; background: #cf0202; border-radius: 3px; }

/* Nav */
.section-title { font-size: 16px; font-weight: 700; margin-bottom: 15px; }
.nav-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 15px; }
.nav-card { background: white; padding: 20px; border-radius: 16px; display: flex; flex-direction: column; align-items: center; gap: 10px; box-shadow: 0 4px 12px rgba(0,0,0,0.04); font-weight: 600; cursor: pointer; }
.nav-icon { font-size: 28px; color: #cf0202; }
</style>