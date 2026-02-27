<template>
  <ion-page>
    <ion-content fullscreen class="bg-cream">
      <div class="auth-container">
        <div class="auth-box">
          <h1 class="auth-title">Sign In</h1>

          <div class="auth-form">
            <div class="input-wrapper">
              <ion-input
                v-model="username"
                type="text"
                placeholder="Username"
                class="underline-input"
              />
            </div>

            <div class="input-wrapper">
              <ion-input
                v-model="password"
                type="password"
                placeholder="Password"
                class="underline-input"
              >
                <ion-input-password-toggle slot="end" class="white-toggle" color="light" />
              </ion-input>
            </div>

            <ion-button
              expand="block"
              class="btn-signin"
              @click="handleLogin"
              :disabled="loading"
            >
              <ion-spinner v-if="loading" name="crescent" />
              <span v-else>Sign In</span>
            </ion-button>

            <p class="auth-footer">
              Haven't an account yet? 
              <span class="signup-link" @click="router.push('/register')">Sign Up</span>
            </p>
          </div>
        </div>
      </div>

      <ion-toast
        :is-open="toast.show"
        :message="toast.msg"
        :color="toast.color"
        :duration="2500"
        position="top"
        @did-dismiss="toast.show = false"
      />
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import {
  IonPage, IonContent, IonInput, IonButton, 
  IonInputPasswordToggle, IonSpinner, IonToast
} from '@ionic/vue';
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { authAPI } from '@/api';
import { useAuth } from '@/composables/useAuth';

const router = useRouter();
const { setUser } = useAuth();

const username = ref('');
const password = ref('');
const loading  = ref(false);
const toast    = reactive({ show: false, msg: '', color: 'danger' });

const showToast = (msg: string, color = 'danger') => {
  toast.msg   = msg;
  toast.color = color;
  toast.show  = true;
};

const handleLogin = async () => {
  if (!username.value || !password.value) return showToast('Isi username dan password');
  loading.value = true;
  try {
    const res = await authAPI.login({ username: username.value, password: password.value });
    if (res.data.status === 'success') {
      const userRole = res.data.role; 
      setUser(res.data.data, userRole);
      router.replace(userRole === 'admin' || userRole === 'cashier' ? '/admin/DashboardPage' : '/customer/HomePage2');
    } else {
      showToast(res.data.msg || 'Login gagal');
    }
  } catch (err) {
    showToast('Gagal koneksi ke server');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
/* Background Halaman */
.bg-cream {
  --background: #fdf2e3;
}

/* Container utama untuk centering */
.auth-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  width: 100%;
}

/* Kotak Merah - Dibuat agar tidak memanjang */
.auth-box {
  background: #d40000;
  width: 90%;
  max-width: 360px; /* Ukuran maksimal lebar kotak */
  padding: 40px 30px;
  border-radius: 30px;
  text-align: center;
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.auth-title {
  color: white;
  font-size: 30px;
  font-weight: 700;
  margin-bottom: 40px;
  margin-top: 0;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 20px; /* Jarak antar input */
}

/* Input Styling */
.underline-input {
  --color: white;
  --placeholder-color: rgba(255, 255, 255, 0.8);
  --placeholder-opacity: 1;
  --padding-start: 0;
  --highlight-color-focused: transparent;
  --show-password-toggle-button-color: white;
  border-bottom: 1.5px solid white;
  font-size: 16px;
  text-align: left;
}

/* Paksa Icon mata putih */
.white-toggle {
  color: white !important;
}

.underline-input::part(password-toggle-button) {
  color: white;
}

/* Tombol Sign In */
.btn-signin {
  --background: #d9d9d9;
  --color: #d40000;
  --border-radius: 12px;
  --box-shadow: none;
  height: 45px;
  font-weight: 700;
  margin-top: 20px;
  font-size: 16px;
}

/* Footer Teks */
.auth-footer {
  color: white;
  font-size: 16px;
  margin-top: 1px;
}

.signup-link {
  font-weight: 800;
  text-decoration: underline;
  cursor: pointer;
}
</style>