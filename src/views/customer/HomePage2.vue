<template>
  <ion-page>
    <ion-content fullscreen class="bg-page">
      <div class="header">
        <div class="header-top">
          <ion-searchbar
            v-model="searchQuery"
            placeholder="Find korean food"
            class="search"
            mode="ios"
            color="light"
          ></ion-searchbar>

          <div class="profile" @click="logout" title="Logout">
            {{ username.charAt(0).toUpperCase() }}
          </div>
        </div>

        <h2 class="welcome-text">
          Welcome, {{ username }}
        </h2>

        <div class="waves">
          <span v-for="i in 15" :key="i"></span>
        </div>
      </div>

      <div class="content">
        <div class="category-scroll-container">
          <div 
            class="cat-btn" 
            :class="{ 'active': categorySelected === '' }"
            @click="categorySelected = ''"
          >
            All
          </div>
          <div 
            class="cat-btn" 
            :class="{ 'active': categorySelected === 'food' }"
            @click="categorySelected = 'food'"
          >
            Food
          </div>
          <div 
            class="cat-btn" 
            :class="{ 'active': categorySelected === 'snacks' }"
            @click="categorySelected = 'snacks'"
          >
            Snacks
          </div>
          <div 
            class="cat-btn" 
            :class="{ 'active': categorySelected === 'beverage' }"
            @click="categorySelected = 'beverage'"
          >
            Beverage
          </div>
        </div>

        <div class="section-title">
          <h3>{{ categorySelected ? categorySelected.toUpperCase() : 'All Menus' }}</h3>
        </div>

        <MenuListPage 
          :searchQuery="searchQuery" 
          :category="categorySelected" 
        />
      </div>
    </ion-content>

    <ion-footer v-if="cart && cart.length > 0" class="ion-no-border">
      <div class="cart-floating-footer">
        <div class="cart-summary">
          <span class="total-items">{{ calculatedTotalItems }} Items</span>
          <span class="total-price">{{ formatRp(calculatedTotalPrice) }}</span>
        </div>
        <ion-button class="view-cart-btn" color="danger" @click="router.push('/customer/CartPage')">
          Lihat Keranjang
        </ion-button>
      </div>
    </ion-footer>
  </ion-page>
</template>

<script setup lang="ts">
import { IonPage, IonContent, IonSearchbar, IonFooter, IonButton} from '@ionic/vue'
import { ref, onMounted, computed } from 'vue'
import MenuListPage from './MenuListPage.vue' 
import { useCart } from '@/composables/useCart';
import { useRouter } from 'vue-router';

const { cart } = useCart();
const router = useRouter();

// Fungsi Logout
const logout = () => {
  if (confirm("Apakah kamu yakin ingin keluar?")) {
    localStorage.clear();
    router.replace('/login');
  }
};

// Perhitungan Manual agar pasti update
const calculatedTotalItems = computed(() => {
  return cart.value ? cart.value.reduce((acc: number, item: any) => acc + (item.quantity || 1), 0) : 0;
});

const calculatedTotalPrice = computed(() => {
  return cart.value ? cart.value.reduce((acc: number, item: any) => acc + (item.price * (item.quantity || 1)), 0) : 0;
});

const formatRp = (n: number) => 'Rp ' + Number(n).toLocaleString('id-ID');

const username = ref('User')
const searchQuery = ref('') 
const categorySelected = ref('') 

onMounted(() => {
  username.value = localStorage.getItem('username') || 'User'
})
</script>

<style scoped>
/* PAGE BG */
.bg-page { --background: #FEF3E2; }

/* HEADER */
.header {
  background: #cf0202;
  padding: 16px;
  padding-bottom: 48px;
  border-bottom-left-radius: 20px;
  border-bottom-right-radius: 20px;
  position: relative;
  margin-bottom: 20px;
}
.header-top { display: flex; align-items: center; gap: 12px; }

/* Profil dengan kursor pointer */
.profile {
  width: 36px; height: 36px; border-radius: 50%;
  background: white; color: #cf0202; display: flex;
  align-items: center; justify-content: center; font-weight: 600;
  cursor: pointer;
  transition: transform 0.2s;
}
.profile:hover { transform: scale(1.1); }

.welcome-text { margin-top: 18px; text-align: center; color: white; font-size: 18px; font-weight: 600; }
.waves { position: absolute; bottom: -18px; left: 0; width: 100%; display: flex; }
.waves span { flex: 1; height: 36px; border-radius: 0 0 16px 16px; }
.waves span:nth-child(odd) { background: #cf0202; }
.waves span:nth-child(even) { background: #ffd6d6; }

/* CATEGORY BUTTONS */
.category-scroll-container {
  display: flex;
  overflow-x: auto;
  gap: 10px;
  padding: 10px 16px;
  margin-bottom: 10px;
  scrollbar-width: none; 
}
.category-scroll-container::-webkit-scrollbar { display: none; }

.cat-btn {
  padding: 8px 20px;
  border: 2px solid #cf0202;
  color: #cf0202;
  border-radius: 20px;
  font-weight: 700;
  font-size: 14px;
  cursor: pointer;
  white-space: nowrap;
  background: white;
  transition: all 0.3s ease;
}

.cat-btn.active {
  background: #cf0202;
  color: white;
  box-shadow: 0 4px 6px rgba(207, 2, 2, 0.2);
}

/* SECTION TITLE */
.section-title { padding: 0 16px; margin-top: 10px; }
.section-title h3 { color: #333; font-size: 16px; font-weight: 700; }

.content { padding-bottom: 24px; }

/* FOOTER */
.cart-floating-footer {
  background: white;
  padding: 12px 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid #eee;
  box-shadow: 0 -4px 10px rgba(0,0,0,0.05);
}
.cart-summary {
  display: flex;
  flex-direction: column;
}
.total-price {
  color: #cf0202;
  font-size: 16px;
  font-weight: 700;
}
.total-items {
  font-size: 12px;
  color: #666;
}
.view-cart-btn {
  --background: #cf0202;
  --border-radius: 12px;
}
</style>