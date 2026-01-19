<template>
  <div class="modal-backdrop" @click.self="close">
    <div class="modal">
      <header class="modal-header">
            <h3>{{ branch?.branchName }} (470010)<small style="font-weight:400;opacity:0.7"></small></h3>
        <button class="close" @click="close">×</button>
      </header>
      <div class="modal-body">
            <p><strong>Address:</strong> {{ branch?.address }}</p>
            <p><strong>Email:</strong> {{ branch?.email  }}</p>
            <p><strong>Phone:</strong> {{ branch?.phoneNumber }}</p>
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
  let raw: any = b.operatingHours || b.workingHours || b.hours || b.openingHours || null

  const dayShort = (d: string) => {
    if (!d) return ''
    const map: Record<string,string> = {
      MONDAY: 'Mon', TUESDAY: 'Tue', WEDNESDAY: 'Wed', THURSDAY: 'Thu', FRIDAY: 'Fri', SATURDAY: 'Sat', SUNDAY: 'Sun'
    }
    const key = String(d).toUpperCase()
    return map[key] || (String(d).slice(0,3))
  }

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
:root{
  --capitec-blue:#0066cc;
  --capitec-blue-soft:#e8f1fb;
  --text:#0f172a;
  --muted:#64748b;
  --border:#e5e9f2;
  --card:#ffffff;
  --shadow:0 20px 45px rgba(15,23,42,0.25);
}

/* =========================
   BACKDROP
========================= */

.modal-backdrop{
  position:fixed;
  inset:0;
  background:rgba(15,23,42,0.55);
  display:flex;
  align-items:center;
  justify-content:center;
  z-index:100;
  backdrop-filter:blur(2px);
}

/* =========================
   MODAL CONTAINER
========================= */

.modal{
  background:var(--card);
  width:100%;
  max-width:560px;
  border-radius:20px;
  box-shadow:var(--shadow);
  overflow:hidden;
  animation:modalIn .18s ease-out;
}

@keyframes modalIn{
  from{opacity:0;transform:translateY(6px) scale(.98)}
  to{opacity:1;transform:none}
}

/* =========================
   HEADER
========================= */

.modal-header{
  display:flex;
  align-items:center;
  justify-content:space-between;
  padding:20px 24px;
  background:linear-gradient(
    180deg,
    var(--capitec-blue),
    #004fa3
  );
  color:#fff;
}

.modal-header h3{
  margin:0;
  font-size:18px;
  font-weight:700;
}

.close{
  background:rgba(255,255,255,0.15);
  border:none;
  color:#fff;
  width:36px;
  height:36px;
  border-radius:50%;
  font-size:20px;
  cursor:pointer;
  display:flex;
  align-items:center;
  justify-content:center;
}

/* =========================
   BODY
========================= */

.modal-body{
  padding:22px 24px;
  font-size:14px;
  line-height:1.6;
  color:var(--text);
}

.modal-body p{
  margin:0 0 10px;
}

.modal-body strong{
  font-weight:600;
  color:#334155;
}

/* =========================
   OPERATING HOURS
========================= */

.hours-list{
  list-style:none;
  padding:0;
  margin:10px 0 0;
  display:grid;
  grid-template-columns:repeat(auto-fit,minmax(120px,1fr));
  gap:8px;
}

.hours-list li{
  background:#f8fafc;
  border:1px solid var(--border);
  border-radius:8px;
  padding:8px 10px;
  font-size:13px;
  color:#334155;
  text-align:center;
}

/* =========================
   FOOTER
========================= */

.modal-footer{
  display:flex;
  justify-content:flex-end;
  gap:10px;
  padding:16px 24px;
  border-top:1px solid var(--border);
  background:#fbfdff;
}

/* =========================
   BUTTONS
========================= */

.btn{
  padding:10px 16px;
  border-radius:10px;
  font-weight:600;
  cursor:pointer;
}

.btn.primary{
  background:var(--capitec-blue);
  color:#fff;
  border:none;
}

.btn.secondary{
  background:#fff;
  border:1px solid var(--border);
  color:var(--text);
}
.modal-body{
  padding:22px 24px;
  font-size:14px;
  line-height:1.6;
  color:var(--text);

  /* 🔴 THIS IS THE IMPORTANT PART */
  background:#ffffff;
}

</style>
