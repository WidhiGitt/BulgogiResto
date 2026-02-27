<template>
  <ion-page>
    <ion-content fullscreen class="bg-page">
      <div class="header">
        <h1 class="brand-title">Bulgogi Resto</h1>
        <p class="brand-desc">Restoran makanan Korea nomor 1 dengan cita rasa otentik.</p>
        
        <div class="waves">
          <span v-for="i in 15" :key="i"></span>
        </div>
      </div>

      <div class="content">
        <div class="welcome-box">
          <h2 class="welcome-text">Selamat Datang!</h2>
          <p>Silakan masuk untuk mulai memesan makanan Korea favoritmu.</p>
          
          <ion-button 
            router-link="/login" 
            class="btn-signin" 
            expand="block"
            color="danger"
          >
            Sign In
          </ion-button>
        </div>
      </div>
    </ion-content>
  </ion-page>
</template>

<script setup lang="ts">
import { IonPage, IonContent, IonButton } from '@ionic/vue'
</script>

<style scoped>
.bg-page {
  --background: #FEF3E2;
}

/* HERO HEADER */
.header {
  background: #cf0202;
  padding: 60px 20px;
  text-align: center;
  position: relative;
  color: white;
}

.brand-title {
  font-size: 32px;
  font-weight: 800;
  margin: 0;
  letter-spacing: 1px;
}

.brand-desc {
  font-size: 16px;
  margin-top: 10px;
  opacity: 0.9;
}

/* WAVES */
.waves {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  display: flex;
}
.waves span {
  flex: 1;
  height: 20px;
  border-radius: 20px 20px 0 0;
  background: #FEF3E2;
}

/* BODY CONTENT */
.content {
  padding: 40px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.welcome-box {
  width: 100%;
  text-align: center;
}

.welcome-text {
  color: #333;
  font-size: 24px;
}

/* BUTTON */
.btn-signin {
  margin-top: 20px;
  --background: #cf0202;
  --border-radius: 12px;
  font-weight: 600;
  height: 50px;
}
</style>