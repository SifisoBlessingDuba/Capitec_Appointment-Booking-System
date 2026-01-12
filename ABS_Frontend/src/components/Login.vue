<template>
    <div class="page-root">
        <div class="login-shell">
            <div class="branding">
                <div>
                    <div class="logo">
                        <img :src="logo" alt="Capitec logo" class="logo-image" />
                    </div>
                    <p class="mt-4 text-sm opacity-90 max-w-xs">Secure access to your accounts. Please sign in using
                        your credentials.</p>
                </div>
                <div class="hidden md:block mt-8 text-sm opacity-80">Secure · Fast · Reliable</div>
            </div>
            <div class="form-area">
                <h2 class="form-title">Sign in to your account</h2>
                <form @submit.prevent="submit" class="form" aria-label="Login form">
                    <div>
                        <label for="email" class="label">Email</label>
                        <input id="email" v-model="form.email" name="email" type="text" autocomplete="email"
                            required class="input" />
                    </div>
                    <div>
                        <label for="password" class="label">Password</label>
                        <input id="password" v-model="form.password" name="password" type="password"
                            autocomplete="current-password" required class="input" />
                    </div>

                    <div class="form-row">
                        <div></div>
                        <a href="#" class="forgot" @click.prevent="goForgot">Forgot password?</a>
                    </div>
                    <div>
                        <button type="submit" @click.prevent="submit" :disabled="loading" class="btn">
                            <span v-if="!loading">Sign in</span>
                            <span v-else>Signing in...</span>
                        </button>
                    </div>
                    <p v-if="error" class="text-sm text-red-600">{{ error }}</p>
                </form>
                <div class="form-foot">Don't have an account? <router-link to="/signup" class="link">Register</router-link></div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import api from '../services/api'
import auth from '../services/auth'
import logo from '../assets/images/Logo.png'

interface LoginForm { email: string; password: string }
const form = ref<LoginForm>({ email: '', password: '' })
const loading = ref(false)
const error = ref<string | null>(null)
const router = useRouter()

function goForgot() {
    router.push('/forgot')
}

async function submit() {
    console.debug('submit() called', form.value)
    loading.value = true
    error.value = null
    try {
        const res = await api.post('/user/login', form.value)
        console.debug('login response', res)
        // store token + user via auth helper
        // backend may return a raw token string (res.data === string) or an object { token, user }
        let token: string | null = null
        let userObj: any = null
        if (res && typeof res.data === 'string') {
            token = res.data
        } else {
            token = res?.data?.token || null
            userObj = res?.data?.user || (res?.data && typeof res.data === 'object' ? res.data : null)
        }
        if (userObj) {
            const uid = userObj?.userId || userObj?.id || userObj?._id || userObj?.UUID || userObj?.uuid || null
            if (uid) userObj.userId = uid
        }
    console.debug('storing auth token, userObj=', !!userObj)
    auth.setAuth(token, userObj)
    // ensure auto-logout scheduled and navigate home
    auth.scheduleAutoLogout()
    await router.push('/')
    } catch (e: any) {
        console.error('login error', e)
        // backend may return a plain string message or an object { message }
        const backendData = e?.response?.data
        if (typeof backendData === 'string') {
            error.value = backendData
        } else {
            error.value = backendData?.message || 'Login failed'
        }
    } finally {
        loading.value = false
    }
}
</script>

<style scoped>
.min-h-screen {
    min-height: 100vh
}
.bg-capitec-red {
    background-color: var(--capitec-blue)
}
.bg-capitec-red-dark {
    background-color: var(--capitec-red-dark)
}
.text-capitec-red {
    color: var(--capitec-blue)
}
.text-capitec-yellow {
    color: var(--capitec-yellow)
}
.ring-capitec-yellow {
    box-shadow: 0 0 0 3px rgba(255, 210, 0, 0.2)
}

@media (max-width: 768px) {
    .md\:w-1\/2 {
        width: 100%
    }
    .hidden.md\:block {
        display: none
    }
    .p-8 {
        padding: 1.25rem
    }
}
.page-root {
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
}
.login-shell {
    width: 100%;
    max-width: 1000px;
    display: flex;
    flex-direction: column;
    background: #fff;
    border-radius: 16px;
    box-shadow: 0 10px 30px rgba(16, 24, 40, 0.08);
    overflow: hidden
}
.branding {
    background: var(--capitec-blue);
    color: white;
    padding: 32px;
    display: flex;
    flex-direction: column;
    justify-content: space-between
}
/* logo area */
.logo {
    display: flex;
    gap: 16px;
    align-items: center;
}
.logo-image { 
    width: 120px;
    height: auto;
    display: block;
    object-fit: contain;
    border-radius: 8px;
    background: transparent;
}

@media (min-width: 768px) {
    .logo-image { width: 160px }
}

.form-area {
    padding: 32px
}
.form-title {
    font-size: 20px;
    margin: 0 0 18px 0;
    color: var(--text)
}
.label{
    display: block;
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 8px;
    color: var(--muted)
}
.input {
    width: 100%;
    padding: 12px 14px;
    border-radius: 10px;
    border: 1px solid #e6e6e6;
    font-size: 15px
}
.input:focus {
    outline: none;
    box-shadow: 0 0 0 4px rgba(255, 210, 0, 0.18);
    border-color: var(--capitec-red)
}
.input:hover {
    /* prevent hover color changes */
    border-color: #e6e6e6;
    background: transparent;
}
.form-row { 
    display:flex; 
    align-items:center; 
    justify-content:space-between; 
    margin:12px 
}
.forgot { 
    font-size:14px; 
    color:var(--capitec-red); 
    text-decoration:none 
}
.forgot:hover { 
    text-decoration:underline 
}
.btn {
    width: 100%;
    padding: 12px 16px;
    border-radius: 10px;
    background: var(--capitec-blue);
    color: white;
    font-weight: 600;
    border: none;
    cursor: pointer
}
.btn:disabled {
    opacity: 0.6
}
.form-foot {
    margin-top: 16px;
    text-align: center;
    color: var(--muted)
}
.link {
    color: var(--capitec-blue);
    text-decoration: none
}

@media (min-width: 768px) {
    .login-shell {
        flex-direction: row
    }
    .branding,
    .form-area {
        width: 50%
    }
    .branding {
        padding: 48px
    }
    .form-area {
        padding: 48px
    }
}
</style>