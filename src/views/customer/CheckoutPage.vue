<template>
  <ion-page>
    <ion-header>
      <ion-toolbar>
        <ion-buttons slot="start">
          <ion-back-button default-href="/customer/CartPage" color="danger" text="" />
        </ion-buttons>
        <ion-title>Checkout</ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="bg-cream">
      <div class="checkout-body">

        <div class="section-card">
          <h3 class="sec-title">Tipe Pesanan</h3>
          <div class="type-row">
            <div 
              :class="['type-btn', { 'active': orderType === 'Dine In' }]" 
              @click="orderType = 'Dine In'"
            >
              🍽️ Dine In
            </div>
            <div 
              :class="['type-btn', { 'active': orderType === 'Take Away' }]" 
              @click="orderType = 'Take Away'"
            >
              🥡 Take Away
            </div>
          </div>
        </div>

        <div v-if="orderType === 'Dine In'" class="section-card">
          <h3 class="sec-title">Pilih Meja</h3>
          <div class="table-grid">
            <div 
              v-for="table in tables.filter(t => t.is_active === '1')" 
              :key="table.id_table"
              :class="['table-card', { 
                'active': selectedTableId === table.id_table, 
                'disabled': table.status_table !== 'available' 
              }]"
              @click="table.status_table === 'available' ? selectedTableId = table.id_table : null"
            >
              <span class="table-num">Meja {{ table.table_number }}</span>
              <span class="table-cap">{{ table.capacity }} pax</span>
              
              <span :class="['status-badge', table.status_table]">
                {{ table.status_table === 'available' ? 'Tersedia' : 'Terisi' }}
              </span>
            </div>
          </div>
          <p v-if="tables.length === 0" class="hint">Memuat data meja...</p>
        </div>

        <div class="section-card">
          <h3 class="sec-title">Metode Pembayaran</h3>
          <div class="pay-row">
            <div :class="['pay-btn', { 'active': paymentMethod === 'Cash' }]" @click="paymentMethod = 'Cash'">
              <span class="pay-icon">💵</span>
              <span class="pay-label">Cash</span>
            </div>
            <div :class="['pay-btn', { 'active': paymentMethod === 'QRIS' }]" @click="paymentMethod = 'QRIS'">
              <span class="pay-icon">📱</span>
              <span class="pay-label">QRIS</span>
            </div>
          </div>
        </div>

        <div class="section-card">
          <h3 class="sec-title">Catatan <span class="optional">(opsional)</span></h3>
          <ion-item class="input-item textarea" lines="none">
            <ion-textarea
              v-model="notes"
              placeholder="Contoh: tidak pedas, tanpa bawang..."
              :rows="3"
            />
          </ion-item>
        </div>

        <div class="section-card summary">
          <h3 class="sec-title">Ringkasan Pesanan</h3>
          <div v-for="item in cart" :key="item.id_menu" class="sum-row">
            <span class="sum-name">{{ item.nameofmenu }} × {{ item.quantity }}</span>
            <span>{{ formatRp(Number(item.price) * item.quantity) }}</span>
          </div>
          <div class="divider" />
          <div class="sum-row total-row">
            <span>Total</span>
            <span class="total-price">{{ formatRp(totalPrice) }}</span>
          </div>
        </div>

      </div>
    </ion-content>

    <ion-footer class="footer">
      <ion-button expand="block" color="danger" class="order-btn" @click="placeOrder" :disabled="loading">
        <span v-if="!loading">Pesan Sekarang · {{ formatRp(totalPrice) }}</span>
        <ion-spinner v-else name="crescent" />
      </ion-button>
    </ion-footer>

    <ion-toast
      :is-open="toast.show"
      :message="toast.msg"
      :color="toast.color"
      :duration="2500"
      position="top"
      @did-dismiss="toast.show = false"
    />
  </ion-page>
</template>

<script setup lang="ts">
import {
  IonPage, IonHeader, IonToolbar, IonTitle, IonButtons, IonBackButton,
  IonContent, IonItem, IonTextarea, IonButton, IonFooter,
  IonSpinner, IonToast,
} from '@ionic/vue';
import { ref, reactive, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { orderAPI } from '@/api';
import { useCart } from '@/composables/useCart';
import { useAuth } from '@/composables/useAuth';
import axios from 'axios';

const router = useRouter();
const { cart, totalPrice, clearCart } = useCart();
const { userId } = useAuth();

// State dengan nilai string yang konsisten
const orderType       = ref('Dine In');
const selectedTableId = ref<string | null>(null);
const paymentMethod   = ref('Cash');
const notes           = ref('');
const loading         = ref(false);
const tables          = ref<any[]>([]);
const toast           = reactive({ show: false, msg: '', color: 'danger' });

const formatRp  = (n: any) => 'Rp ' + Number(n).toLocaleString('id-ID');
const showToast = (msg: string, color = 'danger') => { toast.msg = msg; toast.color = color; toast.show = true; };

const fetchTables = async () => {
  try {
    const res = await axios.get('http://localhost/MobileApp-BulgogiResto/tables.php');
    tables.value = res.data;
  } catch (e) {
    console.error('Gagal ambil data meja', e);
  }
};

onMounted(fetchTables);

// Watcher untuk reset meja jika ganti ke Take Away
watch(orderType, (val) => {
  if (val === 'Take Away') selectedTableId.value = null;
});

const placeOrder = async () => {
  if (cart.value.length === 0) return showToast('Keranjang kosong');
  // Pastikan pengecekan menggunakan string yang sama persis
  if (orderType.value === 'Dine In' && !selectedTableId.value) return showToast('Pilih meja terlebih dahulu');

  loading.value = true;
  try {
    const payload = {
      id_user:        userId() || 0,
      order_type:     orderType.value,
      id_table:       orderType.value === 'Dine In' ? selectedTableId.value : null,
      payment_method: paymentMethod.value,
      notes:          notes.value,
      items:          cart.value.map((i: any) => ({
        id_menu:    i.id_menu,
        nameofmenu: i.nameofmenu,
        price:      i.price,
        quantity:   i.quantity,
      })),
    };

    const res = await orderAPI.create(payload);
    if (res.data.status === 'success') {
      clearCart();
      router.replace('/customer/OrderSuccessPage/' + res.data.order_code);
    } else {
      showToast(res.data.msg || 'Gagal membuat pesanan');
    }
  } catch (e) {
    showToast('Gagal koneksi ke server');
    console.error("Error catch:", e);
  }
  loading.value = false;
};
</script>

<style scoped>
.checkout-body   { padding: 16px; display: flex; flex-direction: column; gap: 14px; padding-bottom: 24px; }
.section-card    { background: white; border-radius: 16px; padding: 16px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.sec-title       { font-size: 15px; font-weight: 700; color: #333; margin: 0 0 14px; }
.optional        { font-size: 12px; font-weight: 400; color: #888; }
.type-row        { display: flex; gap: 12px; }
.type-btn        { flex: 1; border: 2px solid #eee; border-radius: 12px; padding: 12px; text-align: center; font-weight: 600; font-size: 14px; cursor: pointer; color: #888; }
.type-btn.active { border-color: #e63946; color: #e63946; background: #fff0f0; }

.table-grid      { display: grid; grid-template-columns: repeat(3, 1fr); gap: 10px; margin-top: 10px; }
.table-card      { border: 2px solid #eee; border-radius: 12px; padding: 10px 5px; text-align: center; cursor: pointer; display: flex; flex-direction: column; }
.table-card.active { border-color: #e63946; background: #fff0f0; }
.table-card.disabled { opacity: 0.6; background: #f9f9f9; cursor: not-allowed; }
.table-num       { font-weight: 700; font-size: 14px; }
.table-cap       { font-size: 10px; color: #666; margin-bottom: 4px; }

.status-badge    { font-size: 9px; padding: 2px 6px; border-radius: 6px; font-weight: 600; text-transform: uppercase; }
.status-badge.available { background: #e6fffa; color: #059669; }
.status-badge.occupied  { background: #fee2e2; color: #dc2626; }

.input-item      { --background: #fdf5e6; --border-radius: 12px; border-radius: 12px; }
.pay-row         { display: flex; gap: 12px; }
.pay-btn         { flex: 1; border: 2px solid #eee; border-radius: 12px; padding: 12px; text-align: center; cursor: pointer; }
.pay-btn.active  { border-color: #e63946; background: #fff0f0; }
.pay-icon        { display: block; font-size: 24px; }
.sum-row         { display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 8px; }
.divider         { border-top: 1px dashed #eee; margin: 10px 0; }
.total-price     { color: #e63946; font-weight: 700; }
.footer          { background: white; padding: 16px; }
.order-btn       { --background: #e63946; border-radius: 14px; height: 50px; font-weight: 700; }
</style>