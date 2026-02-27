<template>
  <ion-page>
    <ion-content fullscreen class="bg-cream">
      <div class="auth-wrap">
        <div class="back-btn" @click="router.back()">← Kembali</div>

        <div class="logo-area">
          <div class="logo-icon">🥩</div>
          <h1 class="logo-title">Bulgogi Resto</h1>
          <p class="logo-sub">Buat akun baru</p>
        </div>

        <ion-card class="auth-card">
          <ion-card-content>
            <h2 class="form-title">Daftar</h2>

            <ion-item class="input-item" lines="none">
              <ion-input v-model="form.name" placeholder="Nama Lengkap" class="custom-input" />
            </ion-item>
            <ion-item class="input-item" lines="none">
              <ion-input v-model="form.username" placeholder="Username" class="custom-input" />
            </ion-item>
            <ion-item class="input-item" lines="none">
              <ion-input v-model="form.email" type="email" placeholder="Email" class="custom-input" />
            </ion-item>
            <ion-item class="input-item" lines="none">
              <ion-input v-model="form.phone" type="tel" placeholder="No. HP (opsional)" class="custom-input" />
            </ion-item>
            <ion-item class="input-item" lines="none">
              <ion-input v-model="form.password" type="password" placeholder="Password" class="custom-input">
                <ion-input-password-toggle slot="end" />
              </ion-input>
            </ion-item>

            <ion-button expand="block" class="submit-btn" @click="handleRegister" :disabled="loading">
              <ion-spinner v-if="loading" name="crescent" />
              <span v-else>Daftar Sekarang</span>
            </ion-button>

            <p class="switch-text">
              Sudah punya akun?
              <span class="link" @click="router.push('/login')">Masuk</span>
            </p>
          </ion-card-content>
        </ion-card>
      </div>

      <ion-toast :is-open="toast.show" :message="toast.msg" :color="toast.color" :duration="2500" position="top" @did-dismiss="toast.show = false" />
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import {
  IonPage, IonContent, IonCard, IonCardContent, IonItem, IonInput,
  IonButton, IonInputPasswordToggle, IonSpinner, IonToast,
} from '@ionic/vue';
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { authAPI } from '@/api';

const router = useRouter();
const loading = ref(false);
const toast   = reactive({ show: false, msg: '', color: 'danger' });
const form    = reactive({ name: '', username: '', email: '', phone: '', password: '' });

const showToast = (msg: string, color = 'danger') => { toast.msg = msg; toast.color = color; toast.show = true; };

const handleRegister = async () => {
  if (!form.name || !form.username || !form.email || !form.password)
    return showToast('Semua field wajib diisi kecuali no HP');
  loading.value = true;
  try {
    const res = await authAPI.register(form);
    if (res.data.status === 'success') {
      showToast('Registrasi berhasil! Silakan login.', 'success');
      setTimeout(() => router.replace('/login'), 1500);
    } else {
      showToast(res.data.msg);
    }
  } catch { showToast('Gagal koneksi ke server'); }
  loading.value = false;
};
</script>

<style scoped>
.auth-wrap  { min-height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 24px 20px; }
.back-btn   { align-self: flex-start; color: var(--bulgogi-red); font-weight: 600; cursor: pointer; margin-bottom: 16px; }
.logo-area  { text-align: center; margin-bottom: 24px; }
.logo-icon  { font-size: 48px; }
.logo-title { font-size: 24px; font-weight: 800; color: var(--bulgogi-red); margin: 6px 0 4px; font-family: 'Georgia', serif; }
.logo-sub   { color: var(--bulgogi-gray); font-size: 13px; margin: 0; }
.auth-card  { width: 100%; max-width: 380px; border-radius: 20px; background: white; box-shadow: 0 8px 32px rgba(207,2,2,0.12); }
.form-title { font-size: 20px; font-weight: 700; color: var(--bulgogi-dark); margin: 0 0 16px; }
.input-item { --background: #f7f0e6; --border-radius: 12px; border-radius: 12px; margin-bottom: 10px; }
.custom-input { --color: var(--bulgogi-dark); --placeholder-color: #aaa; }
.submit-btn { --background: var(--bulgogi-red); --color: white; border-radius: 12px; font-weight: 700; margin-top: 16px; height: 48px; }
.switch-text { text-align: center; font-size: 13px; color: var(--bulgogi-gray); margin-top: 16px; }
.link { color: var(--bulgogi-red); font-weight: 600; cursor: pointer; }
</style>
