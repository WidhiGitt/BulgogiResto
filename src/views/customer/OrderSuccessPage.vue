<template>
  <ion-page>
    <ion-content class="bg-cream" fullscreen>
      <div class="success-wrap">
        <div class="success-icon">✅</div>
        <h2 class="success-title">Pesanan Berhasil!</h2>
        <p class="success-sub">Kode pesananmu</p>
        <div class="order-code">{{ code }}</div>

        <div v-if="!order" style="text-align: center; margin-top: 20px;">
          <ion-spinner name="crescent" />
          <p>Memuat detail pesanan...</p>
        </div>

        <div v-else class="order-info">
          <div class="info-row">
            <span>Tipe</span>
            <span>{{ order.order_type || '-' }}</span>
          </div>
          
          <div v-if="order.table_number" class="info-row">
            <span>Meja</span>
            <span>{{ order.table_number }}</span>
          </div>
          
          <div class="info-row">
            <span>Pembayaran</span>
            <span>{{ order.payment_method || 'Cash' }}</span>
          </div>
          
          <div class="info-row">
            <span>Total</span>
            <span class="price-red">{{ formatRp(order.total_price || 0) }}</span>
          </div>
        </div>

        <div v-if="order" :class="['pay-note', order.payment_method === 'QRIS' ? 'qris' : 'cash']">
          {{ order.payment_method === 'QRIS' 
             ? '📱 Tunggu di tempat, kasir akan menghampirimu untuk QRIS' 
             : '💵 Silakan datang ke kasir untuk melakukan pembayaran' 
          }}
        </div>

        <div class="btn-group">
          <ion-button expand="block" color="danger" fill="outline" class="track-btn" @click="router.push('/customer/HistoryPage/' + code)">
            Lihat Status Pesanan
          </ion-button>
          <ion-button expand="block" color="danger" fill="outline" class="home-btn" @click="router.replace('/customer/HomePage2')">
            Kembali ke Home
          </ion-button>
        </div>
      </div>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { IonPage, IonContent, IonButton, IonSpinner } from '@ionic/vue';
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { orderAPI } from '@/api';

const route  = useRoute();
const router = useRouter();
const code   = route.params.code as string;
const order  = ref<any>(null);

const formatRp = (n: any) => 'Rp ' + Number(n || 0).toLocaleString('id-ID');

onMounted(async () => {
  try {
    const res = await orderAPI.getByCode(code);
    
    // Log data untuk memastikan apa yang sebenarnya diterima
    console.log("Response dari API:", res.data);

    // 1. Jika data berupa array (API mengembalikan semua list), cari yang kodenya cocok
    if (Array.isArray(res.data)) {
      const foundOrder = res.data.find((o: any) => o.order_code === code);
      if (foundOrder) {
        order.value = foundOrder;
      } else {
        console.error("Order dengan kode tersebut tidak ditemukan dalam array!");
      }
    } 
    // 2. Jika data berupa object tunggal (seharusnya ini yang terjadi)
    else if (res.data && typeof res.data === 'object') {
      order.value = res.data;
    }

    console.log("Data Order yang terpilih:", order.value);
  } catch (e) {
    console.error("Gagal memuat data order:", e);
  }
});
</script>

<style scoped>
/* ... (Style tetap sama) ... */
.success-wrap { display: flex; flex-direction: column; align-items: center; padding: 48px 24px 32px; min-height: 100%; }
.success-icon { font-size: 72px; animation: pop 0.4s ease; }
@keyframes pop { 0% { transform: scale(0); } 80% { transform: scale(1.1); } 100% { transform: scale(1); } }
.success-title { font-size: 26px; font-weight: 800; color: #333; margin: 16px 0 4px; }
.success-sub { color: #666; margin: 0 0 12px; }
.order-code { background: #e63946; color: white; font-size: 14px; font-weight: 800; padding: 12px 32px; border-radius: 14px; letter-spacing: 2px; margin-bottom: 24px; }
.order-info { width: 100%; background: white; border-radius: 16px; padding: 16px; margin-bottom: 16px; box-shadow: 0 2px 10px rgba(0,0,0,0.07); }
.info-row { display: flex; justify-content: space-between; font-size: 14px; padding: 8px 0; border-bottom: 1px solid #f0eae0; }
.price-red { color: #e63946; font-weight: 700; }
.pay-note { width: 100%; border-radius: 12px; padding: 14px 16px; font-size: 14px; font-weight: 600; text-align: center; margin-bottom: 20px; }
.pay-note.cash { background: #fffde7; color: #856404; }
.pay-note.qris { background: #e3f2fd; color: #0d47a1; }
.btn-group { width: 100%; display: flex; flex-direction: column; gap: 10px; }
.track-btn { --background: #e63946; --color: white; border-radius: 14px; height: 50px; font-weight: 700; }
.home-btn { --color: #e63946; --border-color: #e63946; border-radius: 14px; height: 50px; font-weight: 700; }
</style>