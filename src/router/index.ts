import { createRouter, createWebHistory } from '@ionic/vue-router';
import { RouteRecordRaw } from 'vue-router';
import LandingPage from '../views/LandingPage.vue'
import LoginPage from '@/views/LoginPage.vue';
import DashboardPage from '@/views/admin/DashboardPage.vue';
import HomePage2 from '@/views/customer/HomePage2.vue';
import MenuListPage from '@/views/customer/MenuListPage.vue';
import CartPage from '@/views/customer/CartPage.vue';
import CheckoutPage from '@/views/customer/CheckoutPage.vue';
import HistoryPage from '@/views/customer/HistoryPage.vue';
import MenuDetailPage from '@/views/customer/MenuDetailPage.vue';
import OrderSuccessPage from '@/views/customer/OrderSuccessPage.vue';
import MenusPage from '@/views/admin/MenusPage.vue';
import OrdersPage from '@/views/admin/OrdersPage.vue';
import StockPage from '@/views/admin/StockPage.vue';
import TablesPage from '@/views/admin/TablesPage.vue';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/',
    redirect: '/LandingPage'
  },
  {
    path: '/landingpage',
    name: 'LandingPage',
    component: LandingPage
  },
  {
    path: '/login',
    name: 'Login',
    component: LoginPage
  },
  {
    path: '/admin/DashboardPage',
    name: 'DashboardPage',
    component: DashboardPage
  },
  {
    path: '/admin/MenusPage',
    name: 'MenusPage',
    component: MenusPage
  },
  {
    path: '/admin/OrdersPage',
    name: 'OrdersPage',
    component: OrdersPage
  },
  {
    path: '/admin/StockPage',
    name: 'StockPage',
    component: StockPage
  },
  {
    path: '/admin/TablesPage',
    name: 'TablesPage',
    component: TablesPage
  },
  {
    path: '/customer/HomePage2',
    name: 'HomePage2',
    component: HomePage2
  },
  {
    path: '/customer/MenuListPage',
    name: 'MenuListPage',
    component: MenuListPage
  },
  {
    path: '/customer/CartPage',
    name: 'CartPage',
    component: CartPage
  },
  {
    path: '/customer/CheckoutPage',
    name: 'CheckoutPage',
    component: CheckoutPage
  },
  {
    path: '/customer/HistoryPage/:code',
    name: 'HistoryPage',
    component: HistoryPage
  },
  {
    path: '/customer/MenuDetailPage/:id',
    name: 'MenuDetailPage',
    component: MenuDetailPage
  },
  {
    path: '/customer/OrderSuccessPage/:code',
    name: 'OrderSuccessPage',
    component: OrderSuccessPage
  },

]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

export default router
