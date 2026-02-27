<template>
  <ion-page>
    <ion-header>
      <ion-toolbar>
        <ion-buttons slot="start">
          <ion-back-button default-href="/customer/HomePage2" color="danger" text="" />
        </ion-buttons>
        <ion-title>Keranjang</ion-title>
        <ion-buttons slot="end">
          <ion-button v-if="cart?.length > 0" fill="clear" color="danger" @click="clearCart">Kosongkan</ion-button>
        </ion-buttons>
      </ion-toolbar>
    </ion-header>

    <ion-content class="bg-cream">
      <div v-if="!cart || cart.length === 0" class="empty-cart">
        <div class="empty-icon">🛒</div>
        <p class="empty-text">Keranjangmu masih kosong</p>
        <ion-button fill="outline" class="shop-btn" @click="router.push('/customer/HomePage2')">Pesan Sekarang</ion-button>
      </div>

      <div v-else class="cart-list">
        <div v-for="item in cart" :key="item.id_menu" class="cart-item">
          <img
            :src="item.image || '/assets/placeholder-food.png'"
            :alt="item.nameofmenu"
            class="item-img"
            @error="(e: any) => e.target.src = '/assets/placeholder-food.png'"
          />
          <div class="item-info">
            <p class="item-name">{{ item.nameofmenu }}</p>
            <p class="item-price">{{ formatRp(item.price) }}</p>
            <p class="item-sub">Subtotal: {{ formatRp(Number(item.price) * item.quantity) }}</p>
          </div>
          <div class="item-qty">
            <button class="qty-btn minus" @click="removeFromCart(item)">−</button>
            <span class="qty-num">{{ item.quantity }}</span>
            <button class="qty-btn plus" @click="addToCart(item)">+</button>
          </div>
        </div>
      </div>
    </ion-content>

    <ion-footer v-if="cart?.length > 0" class="footer">
      <div class="total-row">
        <span class="total-label">Total ({{ totalItems }} item)</span>
        <span class="total-price">{{ formatRp(totalPrice) }}</span>
      </div>
      <ion-button expand="block" class="checkout-btn" color="danger" @click="router.push('/customer/CheckoutPage')">
        Lanjut ke Checkout
      </ion-button>
    </ion-footer>
  </ion-page>
</template>

<script setup lang="ts">
import {
  IonPage, IonHeader, IonToolbar, IonTitle, IonButtons, IonBackButton,
  IonContent, IonButton, IonFooter,
} from '@ionic/vue';
import { useRouter } from 'vue-router';
import { useCart } from '@/composables/useCart';

const router = useRouter();

// Pastikan destructing sesuai dengan apa yang ada di return useCart()
const { cart, addToCart, removeFromCart, clearCart, totalItems, totalPrice } = useCart();

const formatRp = (n: any) => 'Rp ' + Number(n).toLocaleString('id-ID');
</script>

<style scoped>
.empty-cart   { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 60vh; gap: 12px; }
.empty-icon   { font-size: 64px; }
.empty-text   { color: var(--bulgogi-gray); font-size: 16px; font-weight: 500; margin: 0; }
.shop-btn     { --color: var(--bulgogi-red); --border-color: var(--bulgogi-red); border-radius: 12px; }
.cart-list    { padding: 16px; display: flex; flex-direction: column; gap: 12px; padding-bottom: 20px; }
.cart-item    { background: white; border-radius: 14px; padding: 12px; display: flex; align-items: center; gap: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.item-img     { width: 68px; height: 68px; border-radius: 10px; object-fit: cover; flex-shrink: 0; background: #f5ede0; }
.item-info    { flex: 1; }
.item-name    { font-weight: 700; font-size: 14px; color: var(--bulgogi-dark); margin: 0 0 3px; }
.item-price   { font-size: 13px; color: var(--bulgogi-red); font-weight: 700; margin: 0 0 2px; }
.item-sub     { font-size: 11px; color: var(--bulgogi-gray); margin: 0; }
.item-qty     { display: flex; align-items: center; gap: 10px; }
.qty-btn      { width: 32px; height: 32px; border-radius: 8px; border: none; font-size: 18px; font-weight: 700; cursor: pointer; }
.qty-btn.plus { background: #db0000; color: #ffffff; }
.qty-btn.minus { background: #c9c9c9; color: #2c2c2c; }
.qty-num       { font-size: 16px; font-weight: 700; min-width: 24px; text-align: center; }
.footer        { background: white; padding: 16px; box-shadow: 0 -4px 20px rgba(0,0,0,0.08); }
.total-row     { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; }
.total-label   { font-size: 14px; color: var(--bulgogi-gray); }
.total-price   { font-size: 20px; font-weight: 800; color: var(--bulgogi-red); }
.checkout-btn  { --background: var(--bulgogi-red); --color: white; border-radius: 14px; height: 52px; font-weight: 700; font-size: 16px; }
</style>