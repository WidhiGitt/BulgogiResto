<template>
  <ion-page>
    <ion-header>
      <ion-toolbar>
        <ion-buttons slot="start">
          <ion-back-button default-href="/admin/DashboardPage" color="danger" text="" />
        </ion-buttons>
        <ion-title>Kelola Menu</ion-title>
        <ion-buttons slot="end">
          <ion-button @click="openForm()" color="danger">+ Tambah</ion-button>
        </ion-buttons>
      </ion-toolbar>
    </ion-header>

    <ion-content class="bg-cream">
      <ion-refresher slot="fixed" @ionRefresh="load($event)">
        <ion-refresher-content />
      </ion-refresher>

      <div class="filter-scroll">
        <button
          v-for="c in ['', 'food', 'snack', 'beverage']"
          :key="c"
          :class="['filter-chip', filterCat === c ? 'active' : '']"
          @click="filterCat = c"
        >
          {{ c === '' ? 'Semua' : c.charAt(0).toUpperCase() + c.slice(1) }}
        </button>
      </div>

      <div v-if="loading" class="center-state">
        <ion-spinner name="crescent" color="primary" />
      </div>

      <div v-else class="menu-list">
        <div v-for="item in filteredMenus" :key="item.id_menu" class="menu-row">
          <img
            :src="item.img || '/assets/placeholder-food.png'"
            class="menu-thumb"
            @error="(e: any) => e.target.src = '/assets/placeholder-food.png'"
          />
          <div class="menu-info">
            <p class="menu-name">{{ item.nameofmenu }}</p>
            <p class="menu-cat">{{ item.category_name || item.category }}</p>
            <p class="menu-price">{{ formatRp(item.price) }}</p>
            <div class="stock-row">
              <span :class="['stock-dot', Number(item.stock) > 10 ? 'green' : 'red']" />
              <span class="stock-txt">Stok: {{ item.stock ?? '-' }}</span>
              <span v-if="!item.is_available || item.is_available == '0'" class="sold-tag">Sold Out</span>
            </div>
          </div>
          <div class="menu-actions">
            <ion-button size="small" fill="outline" @click="openForm(item)">Edit</ion-button>
            <ion-button size="small" fill="outline" color="danger" @click="confirmDelete(item)">Hapus</ion-button>
          </div>
        </div>
      </div>
    </ion-content>

    <ion-modal :is-open="showForm" @did-dismiss="showForm = false">
      <ion-header>
        <ion-toolbar>
          <ion-title>{{ isEditMode ? 'Edit' : 'Tambah' }} Menu</ion-title>
          <ion-buttons slot="end">
            <ion-button @click="showForm = false" color="danger">Batal</ion-button>
          </ion-buttons>
        </ion-toolbar>
      </ion-header>
      <ion-content class="bg-cream ion-padding">
        <div class="form-body">
          <ion-item class="input-item" lines="none">
            <ion-input
              v-model="form.id_menu"
              type="number"
              placeholder="ID Menu (Contoh: 101)"
              class="custom-input"
              :readonly="isEditMode"
            />
          </ion-item>
          
          <ion-item class="input-item" lines="none">
            <ion-input v-model="form.nameofmenu" placeholder="Nama Menu" class="custom-input" />
          </ion-item>
          <ion-item class="input-item" lines="none">
            <ion-textarea v-model="form.description" placeholder="Deskripsi" :rows="3" class="custom-input" />
          </ion-item>
          <ion-item class="input-item" lines="none">
            <ion-input v-model="form.price" type="number" placeholder="Harga (Rp)" class="custom-input" />
          </ion-item>
          <ion-item class="input-item" lines="none">
            <ion-select v-model="form.id_category" placeholder="Pilih Kategori" class="custom-input" interface="popover">
              <ion-select-option v-for="cat in categories" :key="cat.id_category" :value="cat.id_category">
                {{ cat.nameofctgr }}
              </ion-select-option>
            </ion-select>
          </ion-item>
          <ion-item class="input-item" lines="none">
            <ion-input v-model="form.stock" type="number" placeholder="Stok awal" class="custom-input" />
          </ion-item>
          <ion-item class="input-item" lines="none">
            <ion-input v-model="form.img" placeholder="URL Gambar (opsional)" class="custom-input" />
          </ion-item>
          <ion-button expand="block" color="danger" class="save-btn" @click="saveMenu" :disabled="saving">
            <ion-spinner v-if="saving" name="crescent" />
            <span v-else>Simpan</span>
          </ion-button>
        </div>
      </ion-content>
    </ion-modal>

    <ion-toast :is-open="toast.show" :message="toast.msg" :color="toast.color" :duration="2000" position="top" @did-dismiss="toast.show = false" />
    <ion-alert :is-open="showDelAlert" header="Hapus Menu" :message="`Hapus '${deleteTarget?.nameofmenu}'?`" :buttons="deleteButtons" @did-dismiss="showDelAlert = false" />
  </ion-page>
</template>

<script setup lang="ts">
import {
  IonPage, IonHeader, IonToolbar, IonTitle, IonButtons, IonBackButton, IonButton,
  IonContent, IonSpinner, IonRefresher, IonRefresherContent, IonModal,
  IonItem, IonInput, IonTextarea, IonSelect, IonSelectOption, IonToast, IonAlert,
} from '@ionic/vue';
import { ref, reactive, computed, onMounted } from 'vue';
import { menuAPI, categoryAPI } from '@/api';

const menus      = ref<any[]>([]);
const categories = ref<any[]>([]);
const loading    = ref(true);
const saving     = ref(false);
const showForm   = ref(false);
const filterCat  = ref('');
const toast      = reactive({ show: false, msg: '', color: 'success' });
const showDelAlert  = ref(false);
const deleteTarget  = ref<any>(null);

const isEditMode = ref(false);

const form = reactive({
  id_menu: null as number | null, 
  nameofmenu: '', 
  description: '', 
  price: '',
  id_category: null as any, 
  stock: '', 
  img: '',
});

const filteredMenus = computed(() =>
  filterCat.value ? menus.value.filter(m => m.category === filterCat.value) : menus.value
);

const formatRp  = (n: any) => 'Rp ' + Number(n).toLocaleString('id-ID');
const showToast = (msg: string, color = 'success') => { toast.msg = msg; toast.color = color; toast.show = true; };

const openForm = (item: any = null) => {
  if (item) {
    isEditMode.value = true;
    Object.assign(form, {
      id_menu: item.id_menu, 
      nameofmenu: item.nameofmenu,
      description: item.description || '', 
      price: item.price,
      id_category: item.id_category, 
      stock: item.stock ?? 0, 
      img: item.img || '',
    });
  } else {
    isEditMode.value = false;
    Object.assign(form, { id_menu: null, nameofmenu: '', description: '', price: '', id_category: null, stock: '', img: '' });
  }
  showForm.value = true;
};

const saveMenu = async () => {
  if (!form.id_menu) 
    return showToast('ID Menu wajib diisi!', 'danger');
  
  if (!form.nameofmenu || !form.price || !form.id_category)
    return showToast('Nama, harga, dan kategori wajib diisi', 'danger');
    
  saving.value = true;
  try {
    if (isEditMode.value) await menuAPI.update(form);
    else await menuAPI.create(form);
    showToast('Menu disimpan!');
    showForm.value = false;
    await loadMenus();
  } catch { showToast('Gagal menyimpan', 'danger'); }
  saving.value = false;
};

const confirmDelete = (item: any) => { deleteTarget.value = item; showDelAlert.value = true; };
const deleteButtons = computed(() => [
  { text: 'Batal', role: 'cancel' },
  {
    text: 'Hapus', role: 'destructive',
    handler: async () => {
      try { await menuAPI.remove(deleteTarget.value.id_menu); showToast('Menu dihapus'); await loadMenus(); }
      catch { showToast('Gagal', 'danger'); }
    },
  },
]);

const loadMenus = async () => {
  loading.value = true;
  try { const res = await menuAPI.getAll(); menus.value = res.data; } catch {}
  loading.value = false;
};

const load = async (e?: any) => { await loadMenus(); e?.target?.complete(); };

onMounted(async () => {
  try { const res = await categoryAPI.getAll(); categories.value = res.data; } catch {}
  await loadMenus();
});
</script>

<style scoped>
.filter-scroll { display: flex; gap: 8px; padding: 12px 16px; overflow-x: auto; }
.filter-scroll::-webkit-scrollbar { display: none; }
.filter-chip   { padding: 7px 14px; border-radius: 999px; border: 2px solid var(--bulgogi-border); background: white; font-size: 12px; font-weight: 600; cursor: pointer; white-space: nowrap; color: var(--bulgogi-gray); }
.filter-chip.active { border-color: var(--bulgogi-red); color: var(--bulgogi-red); background: #fff0f0; }
.center-state  { display: flex; align-items: center; justify-content: center; height: 60vh; }
.menu-list     { padding: 8px 16px 32px; display: flex; flex-direction: column; gap: 10px; }
.menu-row      { background: white; border-radius: 14px; padding: 12px; display: flex; gap: 12px; align-items: center; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.menu-thumb    { width: 60px; height: 60px; border-radius: 10px; object-fit: cover; flex-shrink: 0; background: #f5ede0; }
.menu-info     { flex: 1; min-width: 0; }
.menu-name     { font-weight: 700; font-size: 14px; color: var(--bulgogi-dark); margin: 0 0 2px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.menu-cat      { font-size: 11px; color: var(--bulgogi-gray); text-transform: capitalize; margin: 0 0 2px; }
.menu-price    { font-size: 13px; color: var(--bulgogi-red); font-weight: 700; margin: 0 0 4px; }
.stock-row     { display: flex; align-items: center; gap: 6px; }
.stock-dot     { width: 8px; height: 8px; border-radius: 50%; flex-shrink: 0; }
.stock-dot.green { background: #22c55e; }
.stock-dot.red   { background: #ef4444; }
.stock-txt     { font-size: 11px; color: var(--bulgogi-gray); }
.sold-tag      { font-size: 10px; background: #e0e0e0; color: #555; padding: 2px 7px; border-radius: 999px; font-weight: 700; }
.menu-actions  { display: flex; flex-direction: column; gap: 6px; flex-shrink: 0; }
.form-body     { display: flex; flex-direction: column; gap: 10px; }
.input-item    { --background: #f7f0e6; --border-radius: 12px; border-radius: 12px; }
.custom-input  { --color: var(--bulgogi-dark); --placeholder-color: #aaa; }
.save-btn      { --background: var(--bulgogi-red); --color: white; border-radius: 12px; margin-top: 10px; height: 48px; font-weight: 700; }
</style>