<template>
  <header class="bg-white sticky top-0 z-50 shadow-md border-b border-gray-200 px-4 py-4">
    <div class="max-w-7xl mx-auto flex flex-col md:flex-row items-center justify-between gap-4">
      <router-link to="/"
        class="text-2xl font-bold text-gray-800 hover:text-gray-600 transition text-center md:text-left"
        style="font-family: 'SF Pro Display', -apple-system, BlinkMacSystemFont, sans-serif; font-weight: 600; letter-spacing: -0.5px;">
        ITB MSHOP
      </router-link>

      <div class="flex flex-col sm:flex-row items-center gap-3 w-full md:w-auto">
        <div class="flex items-center bg-gray-100 border rounded-full px-3 py-1 w-full sm:w-auto"
          style="border-color: #e2e2e2; background-color: #f5f5f7;">
          <input type="text" v-model="searchKeyword" placeholder="Search..."
            class="itbms-search-text bg-transparent text-gray-700 outline-none placeholder-gray-400 w-full sm:w-48 md:w-60"
            style="font-family: 'SF Pro Text', -apple-system, BlinkMacSystemFont, sans-serif; font-size: 14px;"
            @keyup.enter="search" />
          <button v-if="searchKeyword" @click="clearSearch"
            class="itbms-search-clear-button text-gray-500 hover:text-gray-700 ml-2 focus:outline-none"
            title="Clear search">
            Clear
          </button>
          <button @click="search" class="text-gray-500 hover:text-gray-700 ml-2 focus:outline-none">
            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24"
              stroke="currentColor" stroke-width="2">
              <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
          </button>
        </div>
        <button
          class="relative bg-white text-gray-800 border border-gray-300 px-4 py-2 rounded-full font-medium flex items-center gap-2 hover:bg-gray-50 transition w-full sm:w-auto justify-center"
          style="border-color: #e2e2e2; font-family: 'SF Pro Text', -apple-system, BlinkMacSystemFont, sans-serif; font-weight: 500; font-size: 14px;">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"
            stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" />
          </svg>
          Cart
        </button>
        <template v-if="!isLoggedIn">
          <router-link to="/signin">
            <button
              class="bg-black text-white px-4 py-2 rounded-full font-medium flex items-center gap-2 hover:opacity-90 transition w-full sm:w-auto justify-center itbms-register-button"
              style="font-family: 'SF Pro Text', -apple-system, BlinkMacSystemFont, sans-serif; font-weight: 500; font-size: 14px;">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24"
                stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round"
                  d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
              </svg>
              Sign In
            </button>
          </router-link>
          <!-- Register Button -->
          <router-link to="/register">
            <button
              class="bg-black text-white px-4 py-2 rounded-full font-medium flex items-center gap-2 hover:opacity-90 transition w-full sm:w-auto justify-center itbms-register-button"
              style="font-family: 'SF Pro Text', -apple-system, BlinkMacSystemFont, sans-serif; font-weight: 500; font-size: 14px;">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24"
                stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round"
                  d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
              </svg>
              Register
            </button>
          </router-link>
        </template>
        <template v-else>
          <!-- <router-link to="/profile"> -->
          <div class="relative">
            <!-- Profile Button -->
            <button @click="toggleDropdown"
              class="bg-gray-100 text-gray-800 px-4 py-2 rounded-full font-medium flex items-center gap-2 hover:bg-gray-200 transition"
              style="font-family: 'SF Pro Text', -apple-system, BlinkMacSystemFont, sans-serif; font-weight: 500; font-size: 14px;">
              <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24"
                stroke="currentColor" stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round"
                  d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
              </svg>
              {{ nickname }}
              <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24"
                stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
              </svg>
            </button>

            <!-- Dropdown Menu -->
            <div v-if="open"
              class="absolute right-0 mt-2 w-56 bg-white border border-gray-200 rounded-lg shadow-lg z-50">
              <div class="px-4 py-3 text-sm">
                <p class="font-medium">nickname : {{ nickname }}</p>
                <p class="text-gray-500 text-xs">id : {{ id }}</p>
                <p class="text-gray-500 text-xs">email : {{ email }}</p>
                <p class="text-gray-500 text-xs capitalize">role : {{ role }}</p>
              </div>
              <div class="border-t border-gray-200"></div>
              <button @click="showLogoutModal = true"
                class="w-full text-left px-4 py-2 text-sm text-red-600 hover:bg-red-50 rounded-b-lg">
                Logout
              </button>
            </div>
          </div>
          <Modal v-if="showLogoutModal" :title="'Confirm Logout'" :message="'Are you sure you want to log out?'"
            :displayConfirm="true" :confirmAction="confirmLogout" :closeAction="() => { showLogoutModal = false }" />
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import Modal from '../components/Modal.vue';

const router = useRouter();
const searchKeyword = ref('');
const SESSION_STORAGE_KEY = 'searchKeyword';
const isLoggedIn = ref(false)
const showLogoutModal = ref(false)
const nickname = ref('');
const email = ref("")
const role = ref("")
const id = ref("")
const open = ref(false);

onMounted(() => {
  const storedKeyword = sessionStorage.getItem(SESSION_STORAGE_KEY);
  if (storedKeyword) {
    searchKeyword.value = storedKeyword;
  }
});

function toggleDropdown() {
  open.value = !open.value;
}

watch(searchKeyword, (newKeyword) => {
  sessionStorage.setItem(SESSION_STORAGE_KEY, newKeyword);
});

const search = () => {
  // Save to session
  sessionStorage.setItem(SESSION_STORAGE_KEY, searchKeyword.value || "");

  // Go to sale-items page (no query param)
  if (router.currentRoute.value.name !== 'sale-items') {
    router.push({ name: 'sale-items' });
  } else {
    window.dispatchEvent(new Event("searchUpdated"));
  }
};

const clearSearch = () => {
  searchKeyword.value = '';
  sessionStorage.removeItem(SESSION_STORAGE_KEY);

  if (router.currentRoute.value.name !== 'sale-items') {
    router.push({ name: 'sale-items' });
  } else {
    search();
  }
};

onMounted(() => {
  const token = localStorage.getItem('access_token')
  isLoggedIn.value = !!token

  if (isLoggedIn.value) {
    nickname.value = localStorage.getItem('nickname')
    email.value = localStorage.getItem('email')
    role.value = localStorage.getItem('role')
    id.value = localStorage.getItem('id')
  }
})

const confirmLogout = () => {
  localStorage.removeItem("access_token")
  localStorage.removeItem("refresh_token")
  localStorage.removeItem("nickname")
  localStorage.removeItem("email")
  localStorage.removeItem("role")
  localStorage.removeItem("id")
  isLoggedIn.value = false
  showLogoutModal.value = false
  router.push({ name: "Sign In" })
};
</script>


<style scoped>
@font-face {
  font-family: 'SF Pro Text';
  src: local('SF Pro Text'), local('SFProText-Regular');
  font-weight: normal;
  font-style: normal;
}

button,
input {
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

button {
  transition: all 0.2s ease;
}
</style>
