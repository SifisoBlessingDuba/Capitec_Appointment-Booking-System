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
                        <label for="email" class="label"><font-awesome-icon icon="envelope" class="field-icon" />Email</label>
                        <input id="email" v-model="form.email" name="email" type="text" autocomplete="email" required
                            class="input" />
                    </div>
                    <div>
                        <label for="password" class="label"><font-awesome-icon icon="lock" class="field-icon" />Password</label>
                        <input id="password" v-model="form.password" name="password" type="password"
                            autocomplete="current-password" required class="input" />
                    </div>

                    <div class="form-row">
                        <div></div>
                        <a href="#" class="forgot" @click.prevent="goForgot">Forgot password?</a>
                    </div>
                    <div>
                        <button type="submit" @click.prevent="submit" :disabled="loading" class="btn">
                            <span v-if="!loading"><font-awesome-icon icon="right-to-bracket" style="margin-right:7px" />Sign in</span>
                            <span v-else>Signing in...</span>
                        </button>
                    </div>
                    <p v-if="error" class="text-sm text-red-600">{{ error }}</p>
                </form>
                <div class="form-foot">Don't have an account? <router-link to="/signup"
                        class="link">Register</router-link></div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useLogin } from '../composables/useAuth'
import logo from '../assets/images/Logo.png'

const form = ref({ email: '', password: '' })
const error = ref<string | null>(null)
const router = useRouter()
const { mutate: login, isPending: loading } = useLogin()

function goForgot() { router.push('/forgot') }

function submit() {
  error.value = null
  login(form.value, {
    onSuccess: () => router.replace('/home'),
    onError: (err: any) => {
      const data = err?.response?.data
      error.value = typeof data === 'string' ? data : (data?.message ?? 'Login failed')
    },
  })
}
</script>

<style scoped>

.page-root {
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f4f6f8; 
    padding: 24px;
}

.login-shell {
    width: 100%;
    max-width: 1000px;
    background: #ffffff;
    border-radius: 16px;
    box-shadow: 0 12px 32px rgba(16, 24, 40, 0.12);
    display: flex;
    overflow: hidden;
}

.branding {
    width: 50%;
    background: var(--capitec-blue);
    color: #ffffff;
    padding: 48px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
}

.logo {
    display: flex;
    align-items: center;
}

.logo-image {
    width: 160px;
    height: auto;
    object-fit: contain;
}

.form-area {
    width: 50%;
    padding: 48px;
    display: flex;
    flex-direction: column;
    justify-content: center;
}

.form-title {
    font-size: 22px;
    font-weight: 700;
    margin-bottom: 24px;
    color: #101828;
}

.form {
    display: flex;
    flex-direction: column;
    gap: 18px;
}

.label {
    font-size: 14px;
    font-weight: 600;
    color: #344054;
    margin-bottom: 6px;
}

.input {
    width: 100%;
    padding: 12px 14px;
    border-radius: 10px;
    border: 1px solid #d0d5dd;
    font-size: 15px;
    transition: all 0.2s ease;
}

.input:focus {
    outline: none;
    border-color: var(--capitec-blue);
    box-shadow: 0 0 0 4px rgba(0, 74, 153, 0.15);
}

.form-row {
    display: flex;
    justify-content: flex-end;
    align-items: center;
}

.forgot {
    font-size: 14px;
    color: var(--capitec-blue);
    text-decoration: none;
}

.forgot:hover {
    text-decoration: underline;
}

.btn {
    width: 100%;
    padding: 14px;
    border-radius: 10px;
    border: none;
    background: var(--capitec-blue);
    color: #ffffff;
    font-weight: 600;
    font-size: 15px;
    cursor: pointer;
    transition: background 0.2s ease, transform 0.1s ease;
}

.btn:hover {
    background: #003a7a;
}

.btn:active {
    transform: scale(0.98);
}

.btn:disabled {
    opacity: 0.6;
    cursor: not-allowed;
}

.form-foot {
    margin-top: 20px;
    text-align: center;
    font-size: 14px;
    color: #667085;
}

.link {
    color: var(--capitec-blue);
    font-weight: 600;
    text-decoration: none;
}

.link:hover {
    text-decoration: underline;
}

.field-icon {
    margin-right: 6px;
    color: var(--capitec-blue);
    opacity: 0.75;
}

.text-red-600 {
    color: #d92d20;
    font-size: 14px;
}

@media (max-width: 768px) {
    .login-shell {
        flex-direction: column;
    }

    .branding,
    .form-area {
        width: 100%;
    }

    .branding {
        padding: 32px;
        text-align: center;
    }

    .form-area {
        padding: 32px;
    }

    .logo {
        justify-content: center;
    }
}

</style>