<template>
  <ion-page>
    <ion-header>
      <ion-toolbar>
        <ion-buttons slot="start">
          <ion-back-button default-href="/customer/OrderSuccessPage/:code" text="" />
        </ion-buttons>
        <ion-title>Riwayat Pesanan</ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="bg-cream">
      <ion-refresher slot="fixed" @ionRefresh="load($event)">
        <ion-refresher-content />
      </ion-refresher>

      <div v-if="loading" class="center-state">
        <ion-spinner name="crescent" color="primary" />
      </div>

      <div v-else-if="orders.length === 0" class="center-state">
        <div style="font-size:52px">📋</div>
        <p>Belum ada pesanan</p>
      </div>

      <div v-else class="order-list">
        <div
          v-for="order in orders"
          :key="order.id_order"
          class="order-card"
          @click="selectedOrder = order; showDetail = true"
        >
          <div class="order-head">
            <span class="order-code">{{ order.order_code }}</span>
            <span :class="['status-chip', order.order_status]">{{ statusLabel(order.order_status) }}</span>
          </div>
          <p class="order-date">{{ formatDate(order.created_at) }}</p>

          <div class="order-items-preview">
            <span v-for="item in order.items.slice(0, 2)" :key="item.id_oi" class="item-pill">
              {{ item.menu_name }} ×{{ item.quantity }}
            </span>
            <span v-if="order.items.length > 2" class="item-pill more">+{{ order.items.length - 2 }} lagi</span>
          </div>

          <div class="order-foot">
            <span class="type-tag">{{ order.order_type === 'dine_in' ? '🍽 Dine In' : '🥡 Take Away' }}</span>
            <span class="order-total">{{ formatRp(order.total_price) }}</span>
          </div>
        </div>
      </div>

      <!-- Modal Detail -->
      <ion-modal :is-open="showDetail" @did-dismiss="showDetail = false">
        <ion-header>
          <ion-toolbar>
            <ion-title>Detail Pesanan</ion-title>
            <ion-buttons slot="end">
              <ion-button @click="showDetail = false">Tutup</ion-button>
            </ion-buttons>
          </ion-toolbar>
        </ion-header>
        <ion-content class="bg-cream ion-padding" v-if="selectedOrder">
          <div class="detail-code">{{ selectedOrder.order_code }}</div>
          <div class="detail-status-row">
            <span :class="['status-chip', selectedOrder.order_status]">
              {{ statusLabel(selectedOrder.order_status) }}
            </span>
          </div>

          <div class="detail-section">
            <div class="drow">
              <span>Tipe</span>
              <span>{{ selectedOrder.order_type === 'dine_in' ? 'Dine In' : 'Take Away' }}</span>
            </div>
            <div v-if="selectedOrder.table_number" class="drow">
              <span>Meja</span>
              <span>{{ selectedOrder.table_number }}</span>
            </div>
            <div class="drow">
              <span>Pembayaran</span>
              <span class="upper">{{ selectedOrder.payment?.payment_method || selectedOrder.payment_method || '-' }}</span>
            </div>
            <div class="drow">
              <span>Status Bayar</span>
              <span>{{ selectedOrder.payment?.payment_status === 'paid' ? '✅ Lunas' : '⏳ Belum Bayar' }}</span>
            </div>
            <div v-if="selectedOrder.notes" class="drow">
              <span>Catatan</span>
              <span>{{ selectedOrder.notes }}</span>
            </div>
          </div>

          <div class="detail-items">
            <h4 class="items-title">Item Pesanan</h4>
            <div v-for="item in selectedOrder.items" :key="item.id_oi" class="item-row">
              <span>{{ item.menu_name }} × {{ item.quantity }}</span>
              <span>{{ formatRp(item.subtotal || Number(item.price) * item.quantity) }}</span>
            </div>
            <div class="total-row">
              <strong>Total</strong>
              <strong class="price-red">{{ formatRp(selectedOrder.total_price) }}</strong>
            </div>
          </div>
        </ion-content>
      </ion-modal>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import {
  IonPage, IonHeader, IonToolbar, IonTitle, IonButtons, IonBackButton,
  IonContent, IonSpinner, IonRefresher, IonRefresherContent,
  IonModal, IonButton,
} from '@ionic/vue';
import { ref, onMounted } from 'vue';
import { orderAPI } from '@/api';
import { useAuth } from '@/composables/useAuth';

const { userId } = useAuth();
const orders     = ref<any[]>([]);
const loading    = ref(true);
const showDetail    = ref(false);
const selectedOrder = ref<any>(null);

const formatRp   = (n: any) => 'Rp ' + Number(n).toLocaleString('id-ID');
const formatDate = (d: string) => new Date(d).toLocaleString('id-ID', {
  day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit',
});
const statusLabel = (s: string) => ({
  pending: 'Menunggu', confirmed: 'Dikonfirmasi', preparing: 'Dimasak',
  ready: 'Siap Diambil', done: 'Selesai', cancelled: 'Dibatalkan',
}[s] || s);

const load = async (event?: any) => {
  try {
    const uid = userId();
    if (!uid) { loading.value = false; return; }
    const res    = await orderAPI.getByUser(uid);
    orders.value = res.data;
  } catch {}
  loading.value = false;
  event?.target?.complete();
};

onMounted(load);
</script>

<style scoped>
.center-state { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 60vh; color: var(--bulgogi-gray); gap: 10px; font-size: 15px; }
.order-list   { padding: 16px; display: flex; flex-direction: column; gap: 12px; padding-bottom: 24px; }
.order-card   { background: white; border-radius: 16px; padding: 14px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); cursor: pointer; }
.order-head   { display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px; }
.order-code   { font-weight: 800; font-size: 15px; color: var(--bulgogi-dark); letter-spacing: 1px; }
.order-date   { font-size: 12px; color: var(--bulgogi-gray); margin: 0 0 10px; }
.order-items-preview { display: flex; flex-wrap: wrap; gap: 6px; margin-bottom: 10px; }
.item-pill    { background: #f7f0e6; color: var(--bulgogi-dark); font-size: 11px; padding: 3px 10px; border-radius: 999px; font-weight: 500; }
.item-pill.more { background: #ffe0e0; color: var(--bulgogi-red); }
.order-foot   { display: flex; justify-content: space-between; align-items: center; }
.type-tag     { font-size: 12px; color: var(--bulgogi-gray); }
.order-total  { font-weight: 800; font-size: 15px; color: var(--bulgogi-red); }
.status-chip  { font-size: 11px; font-weight: 700; padding: 4px 10px; border-radius: 999px; }
.status-chip.pending   { background: #fff3cd; color: #856404; }
.status-chip.confirmed { background: #cfe2ff; color: #084298; }
.status-chip.preparing { background: #fff3cd; color: #664d03; }
.status-chip.ready     { background: #d1e7dd; color: #0f5132; }
.status-chip.done      { background: #e9ecef; color: #495057; }
.status-chip.cancelled { background: #f8d7da; color: #842029; }
.detail-code       { text-align: center; font-size: 22px; font-weight: 800; letter-spacing: 2px; color: var(--bulgogi-red); margin-bottom: 8px; }
.detail-status-row { text-align: center; margin-bottom: 16px; }
.detail-section    { background: white; border-radius: 12px; padding: 14px; margin-bottom: 14px; }
.drow              { display: flex; justify-content: space-between; font-size: 13px; padding: 6px 0; border-bottom: 1px solid #f0eae0; color: var(--bulgogi-dark); }
.drow:last-child   { border-bottom: none; }
.upper             { text-transform: uppercase; font-weight: 600; }
.detail-items      { background: white; border-radius: 12px; padding: 14px; }
.items-title       { font-size: 14px; font-weight: 700; margin: 0 0 12px; color: var(--bulgogi-dark); }
.item-row          { display: flex; justify-content: space-between; font-size: 13px; padding: 6px 0; border-bottom: 1px solid #f0eae0; }
.total-row         { display: flex; justify-content: space-between; font-size: 15px; padding-top: 10px; margin-top: 4px; }
.price-red         { color: var(--bulgogi-red); }
</style>
