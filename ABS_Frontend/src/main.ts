import { createApp } from 'vue'
import router from './services/router'
import './style.css'
import App from './App.vue'

const app = createApp(App)
app.use(router)
app.mount('#app')
console.debug('Vue app mounted')
