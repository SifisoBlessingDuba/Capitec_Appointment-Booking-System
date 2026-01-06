<template>
  <div class="modal-backdrop" @click.self="close">
    <div class="modal">
      <header class="modal-header">
            <h3>{{ branch?.branchName }} (470010)<small style="font-weight:400;opacity:0.7"></small></h3>
        <button class="close" @click="close">×</button>
      </header>
      <div class="modal-body">
            <p><strong>Address:</strong> {{ branch?.address }}</p>
            <p><strong>Email:</strong> {{ branch?.email || '—' }}</p>
            <p><strong>Phone:</strong> {{ branch?.phoneNumber || '—' }}</p>
            <p v-if="branch?.nextAvailable"><strong>Next available:</strong> {{ branch?.nextAvailable }}</p>
                    <div style="margin-top:8px">
                      <strong>Operating hours:</strong>
                      <div v-if="hoursList && hoursList.length">
                        <ul class="hours-list">
                          <li v-for="(h, idx) in hoursList" :key="idx">{{ h }}</li>
                        </ul>
                      </div>
                      <div v-else>
                        <span>Not available</span>
                      </div>
                    </div>
      </div>
      <footer class="modal-footer">
        <button class="btn secondary" @click="close">Close</button>
        <button class="btn primary" @click="book">Book appointment</button>
      </footer>
    </div>
  </div>
</template>

<script setup lang="ts">
interface Branch {
  branchId?: string
  branchName?: string
  address?: string
  email?: string
  phoneNumber?: string
  timeSlots?: Array<{ slot: string; available: boolean }>
  operatingHours?: string[]
  nextAvailable?: string
}

const props = defineProps<{ branch: Branch | null }>()
const emit = defineEmits<{
  (e: 'close'): void
  (e: 'book', branch: Branch): void
}>()

import { computed } from 'vue'

const branchId = computed(() => (props.branch as any)?.branchId || '')
const hoursList = computed(() => {
  const b = props.branch as any
  if (!b) return []
  // possible fields: operatingHours, workingHours, hours, openingHours
  let raw: any = b.operatingHours || b.workingHours || b.hours || b.openingHours || null

  // helper to map full day name to short form
  const dayShort = (d: string) => {
    if (!d) return ''
    const map: Record<string,string> = {
      MONDAY: 'Mon', TUESDAY: 'Tue', WEDNESDAY: 'Wed', THURSDAY: 'Thu', FRIDAY: 'Fri', SATURDAY: 'Sat', SUNDAY: 'Sun'
    }
    const key = String(d).toUpperCase()
    return map[key] || (String(d).slice(0,3))
  }

  // if raw is array of objects like { dayOfWeek, open, close }
  if (Array.isArray(raw) && raw.length > 0 && typeof raw[0] === 'object') {
    return raw.map((it: any) => {
      const d = it.dayOfWeek || it.day || it.day_of_week || ''
      const open = (it.open || it.openTime || it.start || '')
      const close = (it.close || it.closeTime || it.end || '')
      const openShort = String(open).slice(0,5)
      const closeShort = String(close).slice(0,5)
      return `${dayShort(d)}: ${openShort}${openShort && closeShort ? ' - ' + closeShort : ''}`.trim()
    })
  }

  // if raw is object mapping days to strings
  if (raw && typeof raw === 'object' && !Array.isArray(raw)) {
    return Object.entries(raw).map(([day, val]) => `${day}: ${val}`)
  }

  if (Array.isArray(raw)) return raw.map(String)
  if (raw) return [String(raw)]
  return []
})

function close() {
  emit('close')
}

function book() {
  if (props.branch) emit('book', props.branch)
}
</script>

<style scoped>
.modal-backdrop{position:fixed;inset:0;background:rgba(0,0,0,0.35);display:flex;align-items:center;justify-content:center;z-index:50}
.modal{background:#fff;padding:18px;border-radius:12px;max-width:520px;width:100%}
.modal-header{display:flex;align-items:center;justify-content:space-between}
.modal-body{margin-top:12px}
.modal-footer{display:flex;justify-content:flex-end;gap:8px;margin-top:12px}
.close{background:transparent;border:none;font-size:20px;cursor:pointer}
.hours-list{list-style:none;padding:0;margin:8px 0;text-align:center}
.hours-list li{margin:4px 0}
</style>
