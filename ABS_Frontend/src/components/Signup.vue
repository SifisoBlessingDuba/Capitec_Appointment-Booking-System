<template>
    <div class="page-root">
        <div class="login-shell">
            <div class="branding">
                <div>
                    <div class="logo">
                        <img :src="logo" alt="Brand logo" class="logo-image" />
                    </div>
                    <p class="mt-4 text-sm opacity-90 max-w-xs">Create your account to get started with our services.
                    </p>
                    <div class="tips" style="margin-top:16px; max-width:320px;">
                        <h4 class="tips-title">Account creation tips</h4>
                        <ul class="tips-list">
                            <li><strong>Required:</strong> First name, Last name, Email, Phone, National ID / Passport,
                                Password</li>
                            <li><strong>Email:</strong> must be a valid email format and unique</li>
                            <li><strong>Phone:</strong> use a valid phone number format</li>
                            <li><strong>National ID:</strong> must be a valid SA ID or Passport number </li>
                            <li><strong>Password:</strong> minimum 6 characters, one upper case and one lower case
                                Letter, one number and one special character</li>
                        </ul>
                    </div>
                </div>
                <div class="hidden md:block mt-8 text-sm opacity-80">Secure · Fast · Reliable</div>
            </div>

            <div class="form-area">
                <h2 class="form-title">Create an account</h2>
                <div class="progress">Step {{ step }} of 2</div>
                <form @submit.prevent="nextOrSubmit" class="form" aria-label="Signup multi-step form">
                    <div v-if="step === 1">
                        <label for="firstName" class="label">First name</label>
                        <input id="firstName" v-model="form.firstName" type="text" class="input" required />

                        <label for="lastName" class="label" style="margin-top:12px">Last name</label>
                        <input id="lastName" v-model="form.lastName" type="text" class="input" required />

                        <label for="email" class="label" style="margin-top:12px">Email</label>
                        <input id="email" v-model="form.email" type="email" autocomplete="email" class="input"
                            required />

                        <label for="phoneNumber" class="label" style="margin-top:12px">Phone number</label>
                        <input id="phoneNumber" v-model="form.phoneNumber" type="tel" class="input" />
                    </div>
                    <div v-if="step === 2">
                        <label for="idType" class="label">ID type</label>
                        <select id="idType" v-model="form.idType" class="input">
                            <option value="SA_ID">South African ID</option>
                            <option value="PASSPORT">Passport</option>
                        </select>
                        <label for="nationalID" class="label" style="margin-top:12px">ID number / passport</label>
                        <input id="nationalID" v-model="form.nationalID" type="text" class="input" />

                        <label for="dateOfBirth" class="label" style="margin-top:12px">Date of birth</label>
                        <input id="dateOfBirth" v-model="form.dateOfBirth" @input="onDobInput" type="date"
                            class="input" />

                        <label for="password" class="label" style="margin-top:12px">Password</label>
                        <input id="password" v-model="form.password" type="password" class="input" required />

                        <label for="confirm" class="label" style="margin-top:12px">Confirm password</label>
                        <input id="confirm" v-model="form.confirm" type="password" class="input" required />
                    </div>
                    <div class="form-actions" style="margin-top:16px; display:flex; gap:12px">
                        <button type="button" class="btn btn-secondary" @click="prev" :disabled="step === 1">Back</button>
                        <button type="submit" class="btn">{{ step < 2 ? 'Next' : (loading ? 'Creating...'
                                : 'Create account' ) }}</button>
                    </div>
                    <p v-if="error" class="text-sm text-red-600" style="margin-top:12px">{{ error }}</p>
                    <p v-if="success" class="text-sm text-green-600" style="margin-top:12px">{{ success }}</p>
                </form>
                <div class="form-foot">Already have an account? <a href='/login' class="link">Sign in</a></div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import api from '../services/api'
import logo from '../assets/images/Logo.png'

interface SignupForm {
    firstName: string
    lastName: string
    email: string
    phoneNumber: string
    nationalID: string
    idType: string
    password: string
    confirm: string
    dateOfBirth: string
}

const form = ref<SignupForm>({
    firstName: '',
    lastName: '',
    email: '',
    phoneNumber: '',
    nationalID: '',
    idType: 'SA_ID',
    password: '',
    confirm: '',
    dateOfBirth: '',
})

function parseDobFromId(id: string): string | null {
    if (!id) return null
    const digits = id.replace(/\D/g, '')
    const m = digits.match(/^(\d{2})(\d{2})(\d{2})/)
    if (!m) return null
    const yy = parseInt(m[1]!, 10)
    const mm = parseInt(m[2]!, 10)
    const dd = parseInt(m[3]!, 10)
    if (mm < 1 || mm > 12) return null
    if (dd < 1 || dd > 31) return null
    const now = new Date()
    const shortNow = now.getFullYear() % 100
    const year = yy <= shortNow ? 2000 + yy : 1900 + yy

    const dt = new Date(year, mm - 1, dd)
    if (dt.getFullYear() !== year || dt.getMonth() !== mm - 1 || dt.getDate() !== dd) return null
    const yyyy = String(year)
    const mmS = String(mm).padStart(2, '0')
    const ddS = String(dd).padStart(2, '0')
    return `${yyyy}-${mmS}-${ddS}`
}

watch(
    () => form.value.nationalID,
    (val) => {
        if (form.value.idType === 'SA_ID') {
            const parsed = parseDobFromId(val || '')
            if (parsed) {
                form.value.dateOfBirth = parsed
            }
        }
    }
)

const step = ref(1)
const loading = ref(false)
const error = ref<string | null>(null)
const success = ref<string | null>(null)

function validateStep(): boolean {
    error.value = null
    const trim = (s = '') => (s || '').toString().trim()

    if (step.value === 1) {
        if (!trim(form.value.firstName) || !trim(form.value.lastName)) {
            error.value = 'Please enter your first and last name'
            return false
        }
        const email = trim(form.value.email)
        const emailRx = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
        if (!email || !emailRx.test(email)) {
            error.value = 'Please enter a valid email'
            return false
        }
    }

    if (step.value === 2) {
        if (form.value.idType === 'SA_ID') {
            const saIDRegex = /^(\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01]))\d{4}[01]\d{2}$/
            const candidate = (form.value.nationalID || '').toString().trim()
            if (!saIDRegex.test(candidate)) {
                error.value = 'Please enter a valid South African ID'
                return false
            }
            const parsed = parseDobFromId(candidate)
            if (!parsed) {
                error.value = 'Invalid SA ID (cannot parse date of birth)'
                return false
            }
            const dob = new Date(form.value.dateOfBirth || parsed)
            const age = (Date.now() - dob.getTime()) / (1000 * 60 * 60 * 24 * 365.25)
            if (age < 18) {
                error.value = 'You must be at least 18 years old'
                return false
            }
        } else {
            if (!trim(form.value.nationalID)) {
                error.value = 'Please enter your passport number'
                return false
            }
            if (!form.value.dateOfBirth) {
                error.value = 'Please enter your date of birth'
                return false
            }
        }
        if (!form.value.password || form.value.password.length < 6) {
            error.value = 'Password must be at least 6 characters'
            return false
        }
        if (form.value.password !== form.value.confirm) {
            error.value = 'Passwords must match'
            return false
        }
    }
    return true
}

function nextOrSubmit() {
    if (!validateStep()) return
    if (step.value < 2) {
        step.value += 1
        return
    }
    submitFinal()
}

function prev() {
    if (step.value > 1) step.value -= 1
}

async function submitFinal() {
    loading.value = true
    error.value = null
    success.value = null
    try {
        const payload = {
            firstName: form.value.firstName,
            lastName: form.value.lastName,
            email: form.value.email,
            phoneNumber: form.value.phoneNumber || null,
            nationalID: form.value.nationalID || null,
            idType: form.value.idType || 'SA_ID',
            password: form.value.password,
            role: 'USER',
            dateOfBirth: form.value.dateOfBirth || null,
        }
        await api.post('/user/create', payload)
        success.value = 'Account created. Please check your email.'

        form.value = {
            firstName: '',
            lastName: '',
            email: '',
            phoneNumber: '',
            nationalID: '',
            idType: 'SA_ID',
            password: '',
            confirm: '',
            dateOfBirth: '',
        }
        step.value = 1
    } catch (e: any) {
        error.value = e?.response?.data?.message || e?.message || 'Signup failed'
    } finally {
        loading.value = false
    }
}
</script>

<style scoped>
.bg-capitec-red-dark {
    background-color: var(--capitec-red-dark)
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
    .logo-image {
        width: 160px
    }
}

.form-area {
    padding: 32px
}

.form-title {
    font-size: 20px;
    margin: 0 0 18px 0;
    color: var(--text)
}

.label {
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

.input:hover {
    border-color: #e6e6e6;
    background: transparent;
}

.form-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin: 12px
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

.tips-title {
    font-size: 16px;
    font-weight: 700;
}

.tips-list {
    font-size: 13px;
    color: rgba(255, 255, 255, 0.95);
    line-height: 1.3;
    padding-left: 14px;
    text-align: left;
}

.tips-list li {
    margin-bottom: 6px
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

    .branding {
        order: 2
    }

    .form-area {
        order: 1
    }
}
</style>