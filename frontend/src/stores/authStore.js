// import { defineStore } from "pinia";
// import { ref } from "vue";

// export const useAuthStore = defineStore("auth", () => {
//   const accessToken = ref(localStorage.getItem("access_token") || null);
//   const refreshToken = ref(localStorage.getItem("refresh_token") || null);

//   const isLoggedIn = computed(() => !!accessToken.value);

//   function setTokens(access, refresh) {
//     accessToken.value = access;
//     refreshToken.value = refresh;
//     localStorage.setItem("access_token", access);
//     localStorage.setItem("refresh_token", refresh);
//   }

//   function clearTokens() {
//     accessToken.value = null;
//     refreshToken.value = null;
//     localStorage.removeItem("access_token");
//     localStorage.removeItem("refresh_token");
//   }

//   return { accessToken, refreshToken, isLoggedIn, setTokens, clearTokens };
// });