<template>
  <ion-page>
    <ion-header>
      <ion-toolbar>
        <ion-buttons slot="start"><ion-back-button default-href="/admin/DashboardPage" color="danger" text="" /></ion-buttons>
        <ion-title>Kelola Meja</ion-title>
        <ion-buttons slot="end"><ion-button color="danger" @click="openForm()">+ Tambah</ion-button></ion-buttons>
      </ion-toolbar>
    </ion-header>

    <ion-content class="bg-cream">
      <ion-refresher slot="fixed" @ionRefresh="load($event)"><ion-refresher-content /></ion-refresher>

      <div class="summary-bar" v-if="!loading">
        <span class="sum-item green">✅ Tersedia: {{ availableCount }}</span>
        <span class="sum-item red">🔴 Terisi: {{ occupiedCount }}</span>
      </div>

      <div v-if="loading" class="center-state"><ion-spinner name="crescent" color="primary" /></div>

      <div v-else class="tables-grid">
        <div v-for="table in tables" :key="table.id_table" :class="['table-card', table.status_table]">
          <div class="table-num">{{ table.table_number }}</div>
          <div class="table-cap">👥 {{ table.capacity }} orang</div>
          <span :class="['status-badge', table.status_table]">
            {{ table.status_table === 'available' ? '✅ Tersedia' : '🔴 Terisi' }}
          </span>
          <div class="table-actions">
            <ion-button size="small" fill="outline" @click="openForm(table)">Edit</ion-button>
            <ion-button size="small" fill="outline" color="danger" @click="confirmDelete(table)">Hapus</ion-button>
          </div>
        </div>
      </div>
    </ion-content>

    <!-- Form Modal -->
    <ion-modal :is-open="showForm" @did-dismiss="showForm = false">
      <ion-header>
        <ion-toolbar>
          <ion-title>{{ form.id_table ? 'Edit' : 'Tambah' }} Meja</ion-title>
          <ion-buttons slot="end"><ion-button color="danger" @click="showForm = false">Batal</ion-button></ion-buttons>
        </ion-toolbar>
      </ion-header>
      <ion-content class="bg-cream ion-padding">
        <div class="form-body">
          <ion-item class="input-item" lines="none">
            <ion-input v-model="form.table_number" placeholder="Nomor Meja (contoh: A1, VIP1)" class="custom-input" />
          </ion-item>
          <ion-item class="input-item" lines="none">
            <ion-input v-model="form.capacity" type="number" placeholder="Kapasitas (orang)" class="custom-input" />
          </ion-item>
          <!-- Hanya tampil saat edit -->
          <ion-item v-if="form.id_table" class="input-item" lines="none">
            <ion-select v-model="form.status_table" placeholder="Status" class="custom-input" interface="popover">
              <ion-select-option value="available">Tersedia</ion-select-option>
              <ion-select-option value="occupied">Terisi</ion-select-option>
            </ion-select>
          </ion-item>
          <ion-button expand="block" class="save-btn" color="danger" @click="saveTable" :disabled="saving">
            <ion-spinner v-if="saving" name="crescent" /><span v-else>Simpan</span>
          </ion-button>
        </div>
      </ion-content>
    </ion-modal>

    <ion-toast :is-open="toast.show" :message="toast.msg" :color="toast.color" :duration="2000" position="top" @did-dismiss="toast.show = false" />
    <ion-alert
      :is-open="showDelAlert"
      header="Hapus Meja"
      :message="`Hapus meja ${deleteTarget?.table_number}?`"
      :buttons="deleteButtons"
      @did-dismiss="showDelAlert = false"
    />
  </ion-page>
</template>

<script setup lang="ts">
import {
  IonPage, IonHeader, IonToolbar, IonTitle, IonButtons, IonBackButton, IonButton,
  IonContent, IonSpinner, IonRefresher, IonRefresherContent, IonModal,
  IonItem, IonInput, IonSelect, IonSelectOption, IonToast, IonAlert,
} from '@ionic/vue';
import { ref, reactive, computed, onMounted } from 'vue';
import { tableAPI } from '@/api';

const tables     = ref<any[]>([]);
const loading    = ref(true);
const saving     = ref(false);
const showForm   = ref(false);
const toast      = reactive({ show: false, msg: '', color: 'success' });
const showDelAlert = ref(false);
const deleteTarget = ref<any>(null);

const form = reactive({ id_table: 0, table_number: '', capacity: 4, status_table: 'available' });

const availableCount = computed(() => tables.value.filter(t => t.status_table === 'available').length);
const occupiedCount  = computed(() => tables.value.filter(t => t.status_table === 'occupied').length);

const showToast = (msg: string, color = 'success') => { toast.msg = msg; toast.color = color; toast.show = true; };

const openForm = (table: any = null) => {
  if (table) {
    Object.assign(form, {
      id_table: table.id_table, table_number: table.table_number,
      capacity: table.capacity, status_table: table.status_table,
    });
  } else {
    Object.assign(form, { id_table: 0, table_number: '', capacity: 4, status_table: 'available' });
  }
  showForm.value = true;
};

const saveTable = async () => {
  if (!form.table_number) return showToast('Nomor meja wajib diisi', 'danger');
  saving.value = true;
  try {
    if (form.id_table) await tableAPI.update(form);
    else await tableAPI.create(form);
    showToast('Meja disimpan!');
    showForm.value = false;
    await loadTables();
  } catch { showToast('Gagal menyimpan', 'danger'); }
  saving.value = false;
};

const confirmDelete = (table: any) => { deleteTarget.value = table; showDelAlert.value = true; };
const deleteButtons = computed(() => [
  { text: 'Batal', role: 'cancel' },
  {
    text: 'Hapus', role: 'destructive',
    handler: async () => {
      try { await tableAPI.remove(deleteTarget.value.id_table); showToast('Meja dihapus'); await loadTables(); }
      catch { showToast('Gagal atau meja sedang digunakan', 'danger'); }
    },
  },
]);

const loadTables = async () => {
  loading.value = true;
  try { const res = await tableAPI.getAll(); tables.value = res.data; } catch {}
  loading.value = false;
};

const load = async (e?: any) => { await loadTables(); e?.target?.complete(); };
onMounted(loadTables);
</script>

<style scoped>
.summary-bar    { display: flex; gap: 12px; padding: 12px 16px; }
.sum-item       { font-size: 13px; font-weight: 600; padding: 6px 14px; border-radius: 999px; }
.sum-item.green { background: #d1e7dd; color: #0f5132; }
.sum-item.red   { background: #f8d7da; color: #842029; }
.center-state   { display: flex; align-items: center; justify-content: center; height: 60vh; }
.tables-grid    { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12px; padding: 4px 16px 32px; }
.table-card     { background: white; border-radius: 16px; padding: 16px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); text-align: center; border: 2px solid transparent; }
.table-card.occupied { background: #fff5f5; border-color: #ffcccc; }
.table-num      { font-size: 28px; font-weight: 800; color: var(--bulgogi-dark); }
.table-cap      { font-size: 13px; color: var(--bulgogi-gray); margin: 4px 0 8px; }
.status-badge   { display: inline-block; font-size: 11px; font-weight: 700; padding: 4px 10px; border-radius: 999px; margin-bottom: 12px; }
.status-badge.available { background: #d1e7dd; color: #0f5132; }
.status-badge.occupied  { background: #f8d7da; color: #842029; }
.table-actions  { display: flex; gap: 6px; justify-content: center; }
.form-body      { display: flex; flex-direction: column; gap: 12px; }
.input-item     { --background: #f7f0e6; --border-radius: 12px; border-radius: 12px; }
.custom-input   { --color: var(--bulgogi-dark); --placeholder-color: #aaa; }
.save-btn       { --background: var(--bulgogi-red); --color: white; border-radius: 12px; margin-top: 10px; height: 48px; font-weight: 700; }
</style>
