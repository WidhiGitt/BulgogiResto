<template>
  <div class="menu-list-wrapper">
    <div v-if="loading" class="loading-state">
      <ion-spinner name="crescent"></ion-spinner>
      <p>Memuat menu...</p>
    </div>

    <div v-else-if="filteredItems.length > 0" class="menu-grid">
      <div v-for="item in filteredItems" :key="item.id_menu" class="menu-card">
        <div class="image-box">
          <img :src="getImageUrl(item.img)" @error="handleImageError" alt="Menu" />
        </div>
        
        <div class="info-box">
          <h3 class="item-name">{{ item.nameofmenu }}</h3>
          <p class="item-price">Rp {{ Number(item.price).toLocaleString('id-ID') }}</p>
          
          <div class="action-row">
            <div class="qty-control">
              <button class="btn-qty" @click="removeFromCart(item)">
                <iconify-icon icon="ic:baseline-minus"></iconify-icon>
              </button>
              <span class="qty-num">{{ getQty(item.id_menu) }}</span>
              <button class="btn-qty" @click="addToCart(item)">
                <iconify-icon icon="ic:baseline-plus"></iconify-icon>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="empty-state">
      <p>Menu tidak ditemukan...</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { IonSpinner } from '@ionic/vue';
import { useCart } from '@/composables/useCart';
import axios from 'axios';
import 'iconify-icon'; 

const props = defineProps({
  searchQuery: { type: String, default: '' },
  category: { type: String, default: '' }
});

const { cart, addToCart, removeFromCart } = useCart();
const items = ref<any[]>([]);
const loading = ref(true);

const fetchMenu = async () => {
  loading.value = true;
  try {
    const response = await axios.get('http://localhost/MobileApp-BulgogiResto/menus.php');
    items.value = response.data; 
  } catch (error) { console.error(error); } finally { loading.value = false; }
};

onMounted(fetchMenu);

const filteredItems = computed(() => {
  return items.value.filter(item => {
    const matchSearch = item.nameofmenu.toLowerCase().includes(props.searchQuery.toLowerCase());
    const matchCategory = props.category ? item.category === props.category : true;
    return matchSearch && matchCategory;
  });
});

const getQty = (id: any) => cart.value.find(i => i.id_menu === id)?.quantity || 0;
const getImageUrl = (img: string) => img ? `http://localhost/MobileApp-BulgogiResto/menus/${img}` : 'https://placehold.co/400x300';
const handleImageError = (e: any) => e.target.src = 'https://placehold.co/400x300';
</script>

<style scoped>
.menu-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; padding: 10px; }
.menu-card { background: white; border: 2px solid #cf0202; border-radius: 15px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
.image-box { width: 100%; height: 110px; background: #eee; }
.image-box img { width: 100%; height: 100%; object-fit: cover; }
.info-box { padding: 10px; text-align: center; }
.item-name { font-size: 14px; font-weight: 700; color: #333; margin: 0; }
.item-price { font-size: 13px; color: #cf0202; font-weight: 600; margin: 4px 0; }
.action-row { display: flex; justify-content: center; }
.qty-control { display: flex; align-items: center; background: #f0f0f0; border-radius: 20px; padding: 4px 8px; gap: 8px; }
.btn-qty { background: #cf0202; color: white; border: none; width: 24px; height: 24px; border-radius: 50%; cursor: pointer; display: flex; align-items: center; justify-content: center; }
.qty-num { font-weight: 700; font-size: 14px; }
</style>