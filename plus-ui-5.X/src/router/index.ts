import { createWebHistory, createRouter, RouteRecordRaw, NavigationGuardNext, RouteLocationNormalized } from 'vue-router';
/* Layout */
import Layout from '@/layout/index.vue';
import { getToken } from '@/utils/auth';

// 公共路由
export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/redirect',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '/redirect/:path(.*)',
        component: () => import('@/views/redirect/index.vue')
      }
    ]
  },
  {
    path: '/social-callback',
    hidden: true,
    component: () => import('@/layout/components/SocialCallback/index.vue')
  },
  {
    path: '/login',
    component: () => import('@/views/login.vue'),
    hidden: true
  },
  {
    path: '/register',
    component: () => import('@/views/register.vue'),
    hidden: true
  },
  
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/error/404.vue'),
    hidden: true
  },
  {
    path: '/401',
    component: () => import('@/views/error/401.vue'),
    hidden: true
  },
  {
    path: '',
    component: Layout,
    redirect: '/index',
    children: [
      {
        path: '/index',
        component: () => import('@/views/index.vue'),
        name: 'Index',
        meta: { title: '首页', icon: 'dashboard', affix: true }
      }
    ]
  },
  // ========== 考研知识库路由 ==========
  {
    path: '/materials',
    component: Layout,
    children: [
      {
        path: '',
        component: () => import('@/views/materials/MaterialsManager.vue'),
        name: 'Materials',
        meta: { title: '资料列表', icon: 'document' }
      }
    ]
  },
  {
    path: '/favorites',
    component: Layout,
    children: [
      {
        path: '',
        component: () => import('@/knowledge/favorites/index.vue'),
        name: 'Favorites',
        meta: { title: '我的收藏', icon: 'star' }
      }
    ]
  },
  {
    path: '/shop',
    component: Layout,
    children: [
      {
        path: '',
        component: () => import('@/knowledge/shop/index.vue'),
        name: 'Shop',
        meta: { title: '资料商城', icon: 'shopping' }
      }
    ]
  },
  {
    path: '/shop/detail/:id',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/knowledge/shop/detail.vue'),
        name: 'ShopDetail',
        meta: { title: '商品详情' }
      }
    ]
  },
  {
    path: '/shop/checkout',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/knowledge/shop/checkout.vue'),
        name: 'Checkout',
        meta: { title: '确认订单' }
      }
    ]
  },
  {
    path: '/shop/success',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '',
        component: () => import('@/knowledge/shop/success.vue'),
        name: 'ShopSuccess',
        meta: { title: '支付成功' }
      }
    ]
  },
  // {
  //   path: '/orders',
  //   component: Layout,
  //   children: [
  //     {
  //       path: '',
  //       component: () => import('@/views/knowledge/orders/index.vue'),
  //       name: 'Orders',
  //       meta: { title: '我的订单', icon: 'list' }
  //     }
  //   ]
  // },
  // =================================
  {
    path: '/user',
    component: Layout,
    hidden: true,
    redirect: 'noredirect',
    children: [
      {
        path: 'profile',
        component: () => import('@/views/system/user/profile/index.vue'),
        name: 'Profile',
        meta: { title: '个人中心', icon: 'user' }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/admin/layout.vue'),
    hidden: true,
    children: [
      {
        path: 'products',
        component: () => import('@/admin/products/index.vue'),
        name: 'AdminProducts',
        meta: { title: '商品管理' }
      },
      {
        path: 'orders',
        component: () => import('@/admin/orders/index.vue'),
        name: 'AdminOrders',
        meta: { title: '订单管理' }
      },
      {
        path: 'orders/detail/:id',
        component: () => import('@/admin/orders/detail.vue'),
        name: 'AdminOrderDetail',
        meta: { title: '订单详情' }
      },
      {
        path: 'users',
        component: () => import('@/admin/users/index.vue'),
        name: 'AdminUsers',
        meta: { title: '用户管理' }
      }
    ]
  }
];

// 动态路由，基于用户权限动态去加载
export const dynamicRoutes: RouteRecordRaw[] = [];

const router = createRouter({
  history: createWebHistory(import.meta.env.VITE_APP_CONTEXT_PATH),
  routes: constantRoutes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition;
    }
    return { top: 0 };
  }
});

router.beforeEach((to: RouteLocationNormalized, from: RouteLocationNormalized, next: NavigationGuardNext) => {
  const token = getToken();
  if (to.path === '/login' || to.path === '/register') {
    next();
    return;
  }
  if (!token) {
    next({ path: '/login', query: { redirect: to.fullPath } });
    return;
  }
  next();
});

export default router;