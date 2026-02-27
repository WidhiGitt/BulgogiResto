// src/composables/useAuth.js
import { ref } from 'vue';

const user    = ref(JSON.parse(localStorage.getItem('bulgogi_user') || 'null'));
const isAdmin = ref(localStorage.getItem('bulgogi_role') === 'admin' || localStorage.getItem('bulgogi_role') === 'cashier');

export function useAuth() {
  const setUser = (userData: any, role: string = 'customer') => {
    user.value    = userData;
    isAdmin.value = role !== 'customer';
    localStorage.setItem('bulgogi_user', JSON.stringify(userData));
    localStorage.setItem('bulgogi_role', role);
  };

  const logout = () => {
    user.value    = null;
    isAdmin.value = false;
    localStorage.removeItem('bulgogi_user');
    localStorage.removeItem('bulgogi_role');
  };

  // Nama tampilan: pakai kolom 'name' jika ada, fallback ke 'username'
  const displayName = () => user.value?.name || user.value?.username || 'User';

  // id_user dari tabel users
  const userId = () => user.value?.id_user || null;

  return { user, isAdmin, setUser, logout, displayName, userId };
}
