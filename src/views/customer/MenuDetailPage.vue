<template>
  <ion-page>
    <ion-content class="bg-cream" fullscreen>
      <div v-if="loading" class="center-state">
        <ion-spinner name="crescent" color="primary" />
      </div>

      <div v-else-if="menu">
        <div class="img-hero">
          <ion-back-button default-href="/customer/HomePage2" text="" class="back-fab" mode="ios" />
          <img
            :src="menu.image || '/assets/placeholder-food.png'"
            :alt="menu.nameofmenu"
            class="hero-img"
            @error="(e) => e.target.src = '/assets/placeholder-food.png'"
          />
        </div>

        <div class="detail-card">
          <div class="name-row">
            <h2 class="menu-name">{{ menu.nameofmenu }}</h2>
            <div v-if="isSoldOut" class="sold-chip">Sold Out</div>
          </div>
          <p class="cat-tag">{{ menu.category_name }}</p>
          <p class="menu-price">{{ formatRp(menu.price) }}</p>
          <p class="menu-desc">{{ menu.description || 'Tidak ada deskripsi.' }}</p>

          <div class="stock-info">
            <span :class="['stock-dot', stockStatus.color]" />
            <span>{{ stockStatus.label }}</span>
          </div>

          <div v-if="!isSoldOut" class="qty-section">
            <div class="qty-row">
              <button class="qty-btn minus" @click="qty > 1 ? qty-- : null" :disabled="qty <= 1">−</button>
              <span class="qty-num">{{ qty }}</span>
              <button class="qty-btn plus" @click="qty++">+</button>
            </div>
            <ion-button expand="block" class="add-btn" @click="handleAdd">
              Tambah ke Keranjang · {{ formatRp(Number(menu.price) * qty) }}
            </ion-button>
          </div>
          <div v-else class="sold-out-note">
            <p>Menu ini sedang tidak tersedia 😢</p>
          </div>
        </div>
      </div>

      <div v-else class="center-state">
        <p>Menu tidak ditemukan</p>
      </div>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { IonPage, IonContent, IonBackButton, IonSpinner, IonButton } from '@ionic/vue';
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { menuAPI } from '@/api';
import { useCart } from '@/composables/useCart';

const route  = useRoute();
const router = useRouter();
const { addItem } = useCart();

const menu    = ref<any>(null);
const loading = ref(true);
const qty     = ref(1);

const formatRp  = (n: any) => 'Rp ' + Number(n).toLocaleString('id-ID');
const isSoldOut = computed(() =>
  !menu.value?.is_available || Number(menu.value?.is_available) === 0
);

const stockStatus = computed(() => {
  const stock = Number(menu.value?.stock ?? 0);
  if (stock <= 0)  return { color: 'red',   label: 'Stok Habis' };
  if (stock <= 10) return { color: 'orange', label: `Hampir habis (${stock} sisa)` };
  return { color: 'green', label: 'Tersedia' };
});

const handleAdd = () => {
  for (let i = 0; i < qty.value; i++) addItem(menu.value);
  router.back();
};

onMounted(async () => {
  try {
    const res  = await menuAPI.getOne(route.params.id);
    menu.value = res.data;
  } catch {}
  loading.value = false;
});
</script>

<style scoped>
.center-state  { display: flex; align-items: center; justify-content: center; height: 70vh; color: var(--bulgogi-gray); }
.img-hero      { position: relative; height: 280px; background: #f5ede0; }
.hero-img      { width: 100%; height: 100%; object-fit: cover; }
.back-fab      { position: absolute; top: 16px; left: 12px; z-index: 10; }
.detail-card   { background: white; border-radius: 28px 28px 0 0; margin-top: -24px; padding: 24px 20px 48px; min-height: 60vh; }
.name-row      { display: flex; align-items: flex-start; gap: 10px; margin-bottom: 2px; }
.menu-name     { font-size: 22px; font-weight: 800; color: var(--bulgogi-dark); flex: 1; margin: 0; }
.sold-chip     { background: #e0e0e0; color: #777; font-size: 11px; font-weight: 700; padding: 4px 10px; border-radius: 999px; white-space: nowrap; margin-top: 4px; }
.cat-tag       { font-size: 12px; color: var(--bulgogi-gray); text-transform: capitalize; margin: 0 0 8px; }
.menu-price    { font-size: 22px; font-weight: 700; color: var(--bulgogi-red); margin: 0 0 12px; }
.menu-desc     { color: var(--bulgogi-gray); font-size: 14px; line-height: 1.6; margin-bottom: 16px; }
.stock-info    { display: flex; align-items: center; gap: 8px; font-size: 13px; color: var(--bulgogi-gray); margin-bottom: 24px; }
.stock-dot     { width: 10px; height: 10px; border-radius: 50%; flex-shrink: 0; }
.stock-dot.green  { background: #22c55e; }
.stock-dot.orange { background: #f97316; }
.stock-dot.red    { background: #ef4444; }
.qty-section   {}
.qty-row       { display: flex; align-items: center; justify-content: center; gap: 24px; margin-bottom: 20px; }
.qty-btn       { width: 44px; height: 44px; border-radius: 12px; border: none; font-size: 24px; font-weight: 700; cursor: pointer; }
.qty-btn.plus  { background: var(--bulgogi-red); color: white; }
.qty-btn.minus { background: #f0f0f0; color: #333; }
.qty-btn:disabled { opacity: 0.4; }
.qty-num       { font-size: 26px; font-weight: 800; min-width: 40px; text-align: center; }
.add-btn       { --background: var(--bulgogi-red); --color: white; border-radius: 14px; height: 52px; font-weight: 700; font-size: 15px; }
.sold-out-note { text-align: center; color: var(--bulgogi-gray); padding: 24px 0; font-size: 15px; }
</style>
