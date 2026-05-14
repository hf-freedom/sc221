import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import TicketSubmit from '../views/TicketSubmit.vue'
import AgentDashboard from '../views/AgentDashboard.vue'
import Statistics from '../views/Statistics.vue'
import Blacklist from '../views/Blacklist.vue'

const routes = [
  { path: '/', component: Home },
  { path: '/submit', component: TicketSubmit },
  { path: '/agent', component: AgentDashboard },
  { path: '/statistics', component: Statistics },
  { path: '/blacklist', component: Blacklist }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
