import { createRouter, createWebHistory } from 'vue-router'
import Landing from '../components/Landing.vue'
import Login from '../components/Login.vue'
import Signup from '../components/Signup.vue'
import ViewMyAppointments from '../components/ViewMyAppointments.vue'
import Profile from '../components/Profile.vue'
import ForgotPassword from '../components/ForgotPassword.vue'

const routes = [
        { path: '/', component: Landing },
        { path: '/login', component: Login },
        { path: '/signup', component: Signup },
    { path: '/appointments', component: ViewMyAppointments },
    { path: '/profile', component: Profile },
        { path: '/forgot', component: ForgotPassword },
]

const router = createRouter({
        history: createWebHistory(import.meta.env.BASE_URL),
        routes,
})

// simple auth guard: redirect to /login when no token is present
const publicPaths = ['/login', '/signup', '/appointments', '/forgot', '/profile']
router.beforeEach((to, _from, next) => {
    const token = typeof localStorage !== 'undefined' ? localStorage.getItem('token') : null
    let hasUser = false
    try {
        const u = typeof localStorage !== 'undefined' ? JSON.parse(localStorage.getItem('user') || 'null') : null
    hasUser = !!(u && (u.userId || u.id || u._id || u.UUID || u.uuid))
    } catch { hasUser = false }
    console.debug('router guard check', { to: to.path, token: !!token, hasUser })
    if (!token && !hasUser && !publicPaths.includes(to.path)) {
        return next('/login')
    }
    next()
})

export default router