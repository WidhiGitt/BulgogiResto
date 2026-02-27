import { ref, computed } from 'vue';

// 1. Definisikan interface agar TS tahu isi item di dalam keranjang
interface CartItem {
  id_menu: number | string;
  nameofmenu: string;
  price: number;
  quantity: number;
  image?: string;
}

// 2. Beri tahu ref bahwa ini adalah array dari CartItem
const cart = ref<CartItem[]>([]);

export function useCart() {
  
  // Parameter 'menu' diberi tipe 'any' atau 'CartItem'
  const addToCart = (menu: any) => {
    const existing = cart.value.find(i => i.id_menu === menu.id_menu);
    if (existing) {
      existing.quantity++;
    } else {
      // Menambahkan item baru dengan default quantity 1
      cart.value.push({ ...menu, quantity: 1 });
    }
  };

  const removeFromCart = (menu: any) => {
    const index = cart.value.findIndex(i => i.id_menu === menu.id_menu);
    if (index > -1) {
      if (cart.value[index].quantity > 1) {
        cart.value[index].quantity--;
      } else {
        cart.value.splice(index, 1);
      }
    }
  };

  const clearCart = () => {
    cart.value = [];
  };

  // Menghitung total item dan total harga
  const totalItems = computed(() => 
    cart.value.reduce((sum, item) => sum + item.quantity, 0)
  );

  const totalPrice = computed(() => 
    cart.value.reduce((sum, item) => sum + (item.price * item.quantity), 0)
  );

  // Menghapus satu baris menu berdasarkan ID
  const removeById = (id_menu: number | string) => {
    const index = cart.value.findIndex(i => i.id_menu === id_menu);
    if (index > -1) {
      cart.value.splice(index, 1);
    }
  };

  return {
    cart,
    addToCart,
    removeFromCart,
    clearCart,
    totalItems,
    totalPrice,
    removeById
  };
}