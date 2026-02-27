<template>
  <ion-page>
    <ion-header>
      <ion-toolbar>
        <ion-buttons slot="start"><ion-back-button default-href="/admin/DashboardPage" color="danger" text="" /></ion-buttons>
        <ion-title>Stok Harian</ion-title>
        <ion-buttons slot="end">
          <ion-button @click="saveAll" :disabled="saving">
            <ion-spinner v-if="saving" name="crescent" slot="icon-only" /><span v-else>Simpan</span>
          </ion-button>
        </ion-buttons>
      </ion-toolbar>
    </ion-header>

    <ion-content class="bg-cream">

      <!-- Pilih tanggal -->
      <div class="date-row">
        <button class="date-nav" @click="changeDate(-1)">◀</button>
        <div class="date-display" @click="showDateModal = true">
          📅 {{ formatDateLabel(selectedDate) }}
        </div>
        <button class="date-nav" @click="changeDate(1)">▶</button>
      </div>

      <div v-if="loading" class="center-state"><ion-spinner name="crescent" color="primary" /></div>

      <div v-else class="stock-body">
        <!-- Alert -->
        <div v-if="lowItems.length > 0" class="low-alert">
          ⚠️ <strong>{{ lowItems.length }} menu</strong> stok ≤ 10, otomatis di-Sold Out
        </div>

        <!-- Per kategori -->
        <div v-for="(items, cat) in groupedItems" :key="cat" class="cat-section">
          <h4 class="cat-title">{{ catLabel(String(cat)) }}</h4>

          <!-- Header kolom -->
          <div class="col-header">
            <span class="col-name">Menu</span>
            <span class="col-awal">Awal</span>
            <span class="col-masuk">Masuk</span>
            <span class="col-sisa">Sisa</span>
          </div>

          <div
            v-for="item in items"
            :key="item.id_menu"
            :class="['stock-row', item.stock_sisa <= 10 ? 'low' : '']"
          >
            <div class="col-name">
              <p class="item-name">{{ item.menu_name }}</p>
              <span :class="['stock-badge', item.stock_sisa <= 0 ? 'zero' : item.stock_sisa <= 10 ? 'low' : 'ok']">
                {{ item.stock_sisa <= 0 ? 'Habis' : item.stock_sisa <= 10 ? 'Menipis' : 'Oke' }}
              </span>
            </div>
            <div class="col-awal">
              <input class="s-input" type="number" v-model.number="item.stock_awal" min="0" />
            </div>
            <div class="col-masuk">
              <input class="s-input" type="number" v-model.number="item.stock_masuk" min="0" />
            </div>
            <div class="col-sisa sisa-ctrl">
              <button class="s-btn minus" @click="item.stock_sisa = Math.max(0, item.stock_sisa - 1)">−</button>
              <input class="s-input s-sisa" type="number" v-model.number="item.stock_sisa" min="0" />
              <button class="s-btn plus" @click="item.stock_sisa++">+</button>
            </div>
          </div>
        </div>
      </div>

      <!-- Date picker modal sederhana -->
      <ion-modal :is-open="showDateModal" @did-dismiss="showDateModal = false">
        <ion-header>
          <ion-toolbar>
            <ion-title>Pilih Tanggal</ion-title>
            <ion-buttons slot="end"><ion-button @click="showDateModal = false">Tutup</ion-button></ion-buttons>
          </ion-toolbar>
        </ion-header>
        <ion-content class="bg-cream ion-padding">
          <ion-item class="input-item" lines="none">
            <ion-label>Tanggal</ion-label>
            <ion-input type="date" :value="selectedDate" @ionChange="onDateChange" class="custom-input" />
          </ion-item>
        </ion-content>
      </ion-modal>
    </ion-content>

    <ion-toast :is-open="toast.show" :message="toast.msg" :color="toast.color" :duration="2000" position="top" @did-dismiss="toast.show = false" />
  </ion-page>
</template>

<script setup lang="ts">
import {
  IonPage, IonHeader, IonToolbar, IonTitle, IonButtons, IonBackButton, IonButton,
  IonContent, IonSpinner, IonModal, IonItem, IonInput, IonLabel, IonToast,
} from '@ionic/vue';
import { ref, reactive, computed, onMounted } from 'vue';
import { stockAPI } from '@/api';

const stockItems     = ref<any[]>([]);
const loading        = ref(true);
const saving         = ref(false);
const showDateModal  = ref(false);
const selectedDate   = ref(new Date().toISOString().split('T')[0]);
const toast          = reactive({ show: false, msg: '', color: 'success' });

const showToast = (msg: string, color = 'success') => { toast.msg = msg; toast.color = color; toast.show = true; };

const catLabel = (c: string) => ({ food: '🍖 Food', snack: '🍘 Snacks', beverage: '🧋 Beverages' }[c] || c);

const formatDateLabel = (d: string) => {
  const date = new Date(d + 'T00:00:00');
  const today = new Date().toISOString().split('T')[0];
  if (d === today) return 'Hari Ini';
  return date.toLocaleDateString('id-ID', { day: '2-digit', month: 'long', year: 'numeric' });
};

const lowItems     = computed(() => stockItems.value.filter(i => i.stock_sisa <= 10));
const groupedItems = computed(() => {
  const groups: Record<string, any[]> = {};
  for (const item of stockItems.value) {
    const cat = item.category || 'other';
    if (!groups[cat]) groups[cat] = [];
    groups[cat].push(item);
  }
  return groups;
});

const changeDate = (offset: number) => {
  const d = new Date(selectedDate.value + 'T00:00:00');
  d.setDate(d.getDate() + offset);
  selectedDate.value = d.toISOString().split('T')[0];
  loadStock();
};

const onDateChange = (e: any) => {
  selectedDate.value = e.detail.value?.split('T')[0] || selectedDate.value;
  showDateModal.value = false;
  loadStock();
};

const loadStock = async () => {
  loading.value = true;
  try {
    const res = await stockAPI.getByDate(selectedDate.value);
    stockItems.value = res.data.map((i: any) => ({
      ...i,
      stock_awal:    Number(i.stock_awal ?? 0),
      stock_masuk:   Number(i.stock_masuk ?? 0),
      stock_terjual: Number(i.stock_terjual ?? 0),
      stock_sisa:    Number(i.stock_sisa ?? 0),
    }));
  } catch {}
  loading.value = false;
};

const saveAll = async () => {
  saving.value = true;
  try {
    await stockAPI.save({
      date: selectedDate.value,
      items: stockItems.value.map(i => ({
        id_menu:      i.id_menu,
        stock_awal:   i.stock_awal,
        stock_masuk:  i.stock_masuk,
        stock_terjual: i.stock_terjual ?? 0,
        stock_sisa:   i.stock_sisa,
      })),
    });
    showToast('Stok harian disimpan! ✅');
    await loadStock();
  } catch { showToast('Gagal menyimpan', 'danger'); }
  saving.value = false;
};

onMounted(loadStock);
</script>

<style scoped>
.date-row     { display: flex; align-items: center; gap: 10px; padding: 14px 16px; }
.date-nav     { width: 36px; height: 36px; border-radius: 8px; border: 2px solid var(--bulgogi-border); background: white; font-size: 14px; cursor: pointer; }
.date-display { flex: 1; background: white; border-radius: 10px; padding: 10px 14px; text-align: center; font-weight: 700; font-size: 14px; color: var(--bulgogi-dark); cursor: pointer; box-shadow: 0 2px 6px rgba(0,0,0,0.06); }
.center-state { display: flex; align-items: center; justify-content: center; height: 60vh; }
.stock-body   { padding: 0 16px 32px; }
.low-alert    { background: #fff3cd; border-radius: 12px; padding: 12px 16px; margin-bottom: 14px; font-size: 13px; color: #856404; }
.cat-section  { margin-bottom: 22px; }
.cat-title    { font-size: 15px; font-weight: 700; color: var(--bulgogi-dark); margin: 0 0 8px; }
.col-header   { display: flex; align-items: center; padding: 0 4px 4px; font-size: 11px; font-weight: 700; color: var(--bulgogi-gray); text-transform: uppercase; }
.stock-row    { background: white; border-radius: 12px; padding: 10px 12px; display: flex; align-items: center; margin-bottom: 8px; box-shadow: 0 1px 6px rgba(0,0,0,0.05); gap: 6px; }
.stock-row.low { border-left: 3px solid #ef4444; }
.col-name     { flex: 2; min-width: 0; }
.col-awal, .col-masuk { flex: 1; text-align: center; }
.col-sisa     { flex: 1.5; }
.item-name    { font-weight: 700; font-size: 12px; color: var(--bulgogi-dark); margin: 0 0 3px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.stock-badge  { font-size: 10px; font-weight: 700; padding: 2px 7px; border-radius: 999px; }
.stock-badge.ok   { background: #d1e7dd; color: #0f5132; }
.stock-badge.low  { background: #fff3cd; color: #856404; }
.stock-badge.zero { background: #f8d7da; color: #842029; }
.s-input      { width: 46px; text-align: center; border: 1.5px solid var(--bulgogi-border); border-radius: 7px; font-size: 13px; font-weight: 700; padding: 4px 2px; color: var(--bulgogi-dark); }
.s-sisa       { width: 40px; }
.sisa-ctrl    { display: flex; align-items: center; gap: 4px; }
.s-btn        { width: 26px; height: 26px; border-radius: 6px; border: none; font-size: 16px; font-weight: 700; cursor: pointer; display: flex; align-items: center; justify-content: center; }
.s-btn.plus  { background: var(--bulgogi-red); color: white; }
.s-btn.minus { background: #f0f0f0; color: #333; }
.input-item   { --background: #f7f0e6; --border-radius: 12px; border-radius: 12px; }
.custom-input { --color: var(--bulgogi-dark); --placeholder-color: #aaa; }
</style>
