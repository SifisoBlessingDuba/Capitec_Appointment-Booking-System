<template>
  <div class="page-root">
    <div class="login-shell">
      <div class="branding">
        <div>
          <h2 class="form-title">Password reset</h2>
          <p class="mt-4 text-sm opacity-90 max-w-xs">Enter your email and we'll send a password reset link.</p>
        </div>
      </div>

      <div class="form-area">
        <form @submit.prevent="submit">
          <label for="email" class="label">Email</label>
          <input id="email" v-model="email" type="email" class="input" required />

          <div style="margin-top:12px">
            <button class="btn" :disabled="loading">{{ loading ? 'Sending...' : 'Send reset link' }}</button>
          </div>

          <p v-if="message" class="text-sm text-green-600" style="margin-top:12px">{{ message }}</p>
          <p v-if="error" class="text-sm text-red-600" style="margin-top:12px">{{ error }}</p>

          <div style="margin-top:12px">
            <a href="#" @click.prevent="backToLogin" class="link">Back to login</a>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import api from '../services/api'

const email = ref('')
const loading = ref(false)
const message = ref<string | null>(null)
const error = ref<string | null>(null)

function backToLogin() {
  window.location.hash = ''
}

async function submit() {
  loading.value = true
  error.value = null
  message.value = null
  try {
    await api.post('/user/forgot-password', { email: email.value })
    message.value = 'If that email exists we sent a reset link.'
  } catch (e: any) {
    error.value = e?.response?.data?.message || 'Request failed'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* reuse login styles */
.page-root{min-height:100vh;display:flex;align-items:center;justify-content:center}
.login-shell{width:100%;max-width:720px;display:flex;flex-direction:column;background:#fff;border-radius:12px;padding:20px}
.form-area{padding:12px}
.input{width:100%;padding:10px;border-radius:8px;border:1px solid #e6e6e6}
.btn{padding:10px 14px;border-radius:8px;background:var(--capitec-blue);color:#fff;border:none}
.link{color:var(--capitec-blue);text-decoration:none}
</style>
