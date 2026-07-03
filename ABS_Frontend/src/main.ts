import { createApp } from 'vue';
import { VueQueryPlugin, QueryClient } from '@tanstack/vue-query';
import router from './services/router';
import './style.css';
import App from './App.vue';

import { library } from '@fortawesome/fontawesome-svg-core';
import {
  faPen,
  faTrash,
  faChevronLeft,
  faChevronRight,
  faMagnifyingGlass,
  faLocationDot,
  faPhone,
  faEnvelope,
  faCalendarDays,
  faCalendarPlus,
  faClock,
  faBuilding,
  faUser,
  faUserPlus,
  faRightFromBracket,
  faRightToBracket,
  faArrowLeft,
  faLock,
  faKey,
  faIdCard,
  faPaperPlane,
  faXmark,
  faCircleCheck,
  faCircleExclamation,
} from '@fortawesome/free-solid-svg-icons';
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome';

// FontAwesome type inference exceeds TS union complexity limit — cast to any to suppress
(library.add as (...icons: any[]) => void)(
  faPen,
  faTrash,
  faChevronLeft,
  faChevronRight,
  faMagnifyingGlass,
  faLocationDot,
  faPhone,
  faEnvelope,
  faCalendarDays,
  faCalendarPlus,
  faClock,
  faBuilding,
  faUser,
  faUserPlus,
  faRightFromBracket,
  faRightToBracket,
  faArrowLeft,
  faLock,
  faKey,
  faIdCard,
  faPaperPlane,
  faXmark,
  faCircleCheck,
  faCircleExclamation
);

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: 1,
      refetchOnWindowFocus: false,
    },
  },
});

const app = createApp(App);
app.component('FontAwesomeIcon', FontAwesomeIcon as any);
app.use(router);
app.use(VueQueryPlugin, { queryClient });
app.mount('#app');
