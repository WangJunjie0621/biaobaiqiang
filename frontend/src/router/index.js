import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import DetailView from '../views/DetailView.vue'
import ProfileView from '../views/ProfileView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView
    },
    {
      path: '/question/:id',
      name: 'detail',
      component: DetailView
    },
    {
      path: '/user/:id',
      name: 'profile',
      component: ProfileView
    }
  ]
})

export default router


