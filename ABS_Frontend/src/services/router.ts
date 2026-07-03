import { createRouter, createWebHistory } from 'vue-router'
import auth from './auth'
import Landing from '../components/Landing.vue'
import Login from '../components/Login.vue'
import Signup from '../components/Signup.vue'
import ViewMyAppointments from '../components/ViewMyAppointments.vue'
import Profile from '../components/Profile.vue'
import ForgotPassword from '../components/ForgotPassword.vue'

const routes = [
    { path: '/', redirect: '/home' },
    { path: '/home', component: Landing },
    { path: '/login', component: Login },
    { path: '/signup', component: Signup },
    { path: '/appointments', component: ViewMyAppointments },
    { path: '/profile', component: Profile },
    { path: '/forgot', component: ForgotPassword },
    { path: '/:pathMatch(.*)*', redirect: '/home' },
]

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes,
})

const publicPaths = ['/login', '/signup', '/forgot']
router.beforeEach((to, _from, next) => {
    const isAuth = auth.isAuthenticated()
    if (isAuth && publicPaths.includes(to.path)) return next({ path: '/home', replace: true })
    if (!isAuth && !publicPaths.includes(to.path)) return next({ path: '/login', replace: true })
    next()
})

if (typeof window !== 'undefined') {
    window.addEventListener('auth:logout', () => {
        try { const current = router.currentRoute.value; if (!publicPaths.includes(current.path)) router.push('/login') } catch { }
    })
}

export default router