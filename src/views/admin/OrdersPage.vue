<template>
  <ion-page>
    <ion-header>
      <ion-toolbar>
        <ion-buttons slot="start">
          <ion-back-button default-href="/admin/DashboardPage" color="danger" text="" />
        </ion-buttons>
        <ion-title>Kelola Pesanan</ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="bg-cream">
      <ion-refresher slot="fixed" @ionRefresh="load($event)"><ion-refresher-content /></ion-refresher>

      <div class="filter-scroll">
        <button v-for="s in statusFilters" :key="s.key" :class="['filter-chip', filterStatus === s.key ? 'active' : '']" @click="filterStatus = s.key; loadOrders()">
          {{ s.label }}
        </button>
      </div>

      <div v-if="loading" class="center-state"><ion-spinner name="crescent" color="primary" /></div>
      <div v-else-if="orders.length === 0" class="center-state"><p>Tidak ada pesanan</p></div>

      <div v-else class="orders-list">
        <div v-for="order in orders" :key="order.id_order" class="order-card">
          <div class="order-head">
            <div>
              <span class="order-code">{{ order.order_code }}</span>
              <p class="order-time">{{ formatDate(order.created_at) }}</p>
            </div>
            <span :class="['status-chip', order.order_status]">{{ statusLabel(order.order_status) }}</span>
          </div>

          <p class="customer-name">👤 {{ order.customer_name || 'Guest' }}</p>
          <p class="order-type">{{ order.order_type === 'dine_in' ? `🍽 Dine In - Meja ${order.table_number || '-'}` : '🥡 Take Away' }}</p>
          <p class="order-pay">{{ order.payment_method?.toUpperCase() || '-' }} · {{ order.payment_status === 'paid' ? '✅ Lunas' : '⏳ Belum Bayar' }}</p>

          <div class="items-preview">
            <span v-for="item in (order.items || []).slice(0,3)" :key="item.id_item" class="item-pill">{{ item.menu_name }} ×{{ item.quantity }}</span>
          </div>

          <div class="order-foot">
            <span class="order-total">{{ formatRp(order.total_price) }}</span>
            <div class="action-btns">
              <ion-button v-if="order.payment_status !== 'paid'" size="small" fill="outline" color="success" @click="markPaid(order)">
                Lunas
              </ion-button>
              <ion-button v-if="nextStatus(order.order_status)" size="small" class="next-btn" @click="updateStatus(order, nextStatus(order.order_status)!)">
                {{ nextLabel(order.order_status) }}
              </ion-button>
              <ion-button v-if="!['done','cancelled'].includes(order.order_status)" size="small" fill="outline" color="danger" @click="updateStatus(order, 'cancelled')">
                Batal
              </ion-button>
            </div>
          </div>
        </div>
      </div>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import {
  IonPage, IonHeader, IonToolbar, IonTitle, IonButtons, IonBackButton,
  IonContent, IonButton, IonSpinner, IonRefresher, IonRefresherContent,
} from '@ionic/vue';
import { ref, onMounted } from 'vue';
import { orderAPI } from '@/api';

const orders       = ref<any[]>([]);
const loading      = ref(true);
const filterStatus = ref('');

const statusFilters = [
  { key: '', label: 'Semua' },
  { key: 'pending', label: 'Baru' },
  { key: 'confirmed', label: 'Dikonfirmasi' },
  { key: 'preparing', label: 'Dimasak' },
  { key: 'ready', label: 'Siap' },
  { key: 'done', label: 'Selesai' },
];

const formatRp   = (n: any) => 'Rp ' + Number(n).toLocaleString('id-ID');
const formatDate = (d: string) => d ? new Date(d).toLocaleString('id-ID', { day:'2-digit', month:'short', hour:'2-digit', minute:'2-digit' }) : '-';

const statusLabel = (s: string) => ({ pending:'Baru', confirmed:'Dikonfirmasi', preparing:'Dimasak', ready:'Siap', done:'Selesai', cancelled:'Dibatalkan' }[s] || s);

const nextStatus = (s: string): string | null => ({ pending:'confirmed', confirmed:'preparing', preparing:'ready', ready:'done' }[s] || null);
const nextLabel  = (s: string) => ({ pending:'Konfirmasi', confirmed:'Masak', preparing:'Siap', ready:'Selesai' }[s] || '');

const loadOrders = async () => {
  loading.value = true;
  try {
    const params: any = {};
    if (filterStatus.value) params.status = filterStatus.value;
    const res = await orderAPI.getAll(params);
    // Perbaikan: Memastikan data yang diterima adalah array
    orders.value = Array.isArray(res.data) ? res.data : [];
  } catch (err) {
    console.error("Gagal load order:", err);
    orders.value = [];
  } finally {
    // Perbaikan: Memastikan loading berhenti apapun yang terjadi
    loading.value = false;
  }
};

const updateStatus = async (order: any, status: string) => {
  try {
    await orderAPI.updateStatus({ id_order: order.id_order, order_status: status });
    order.order_status = status;
  } catch (err) {
    console.error("Gagal update status:", err);
  }
};

const markPaid = async (order: any) => {
  try {
    await orderAPI.updateStatus({ id_order: order.id_order, order_status: order.order_status, payment_status: 'paid' });
    order.payment_status = 'paid';
  } catch (err) {
    console.error("Gagal update payment:", err);
  }
};

const load = async (e?: any) => { await loadOrders(); e?.target?.complete(); };
onMounted(loadOrders);
</script>

<style scoped>
.filter-scroll { display: flex; gap: 8px; padding: 12px 16px; overflow-x: auto; }
.filter-scroll::-webkit-scrollbar { display: none; }
.filter-chip   { padding: 7px 14px; border-radius: 999px; border: 2px solid var(--bulgogi-border); background: white; font-size: 12px; font-weight: 600; cursor: pointer; white-space: nowrap; color: var(--bulgogi-gray); }
.filter-chip.active { border-color: var(--bulgogi-red); color: var(--bulgogi-red); background: #fff0f0; }
.center-state  { display: flex; align-items: center; justify-content: center; height: 60vh; color: var(--bulgogi-gray); }
.orders-list   { padding: 8px 16px 32px; display: flex; flex-direction: column; gap: 12px; }
.order-card    { background: white; border-radius: 16px; padding: 14px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.order-head    { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 8px; }
.order-code    { font-weight: 800; font-size: 15px; color: var(--bulgogi-dark); letter-spacing: 1px; }
.order-time    { font-size: 11px; color: var(--bulgogi-gray); margin: 2px 0 0; }
.customer-name { font-size: 13px; color: var(--bulgogi-dark); margin: 0 0 4px; }
.order-type    { font-size: 13px; color: var(--bulgogi-gray); margin: 0 0 2px; }
.order-pay     { font-size: 12px; color: var(--bulgogi-gray); margin: 0 0 10px; }
.items-preview { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 12px; }
.item-pill     { background: #f7f0e6; font-size: 11px; padding: 3px 10px; border-radius: 999px; color: var(--bulgogi-dark); }
.order-foot    { display: flex; justify-content: space-between; align-items: center; }
.order-total   { font-weight: 800; font-size: 15px; color: var(--bulgogi-red); }
.action-btns   { display: flex; gap: 6px; }
.next-btn      { --background: var(--bulgogi-red); --color: rgb(214, 0, 0); }
.status-chip   { font-size: 11px; font-weight: 700; padding: 4px 10px; border-radius: 999px; }
.status-chip.pending   { background: #ffcdcd; color: #856404; }
.status-chip.confirmed { background: #cfe2ff; color: #084298; }
.status-chip.preparing { background: #fff3cd; color: #664d03; }
.status-chip.ready     { background: #d1e7dd; color: #0f5132; }
.status-chip.done      { background: #e9ecef; color: #495057; }
.status-chip.cancelled { background: #f8d7da; color: #842029; }
</style>