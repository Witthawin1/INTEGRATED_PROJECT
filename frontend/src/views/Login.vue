<template>
    <div class="bg-gray-50 min-h-screen bg-gradient-to-br from-indigo-100 via-white to-purple-100 flex flex-col">
        <Header />
        <Alert v-if="NotActivate" :message="'You need to activate your account before signing in.'" :state="'error'" />
        <Alert v-if="notLogIn" :message="'You need to login your account before.'" :state="'error'" />
        <div class=" flex flex-1 items-center justify-center ">
            <div
                class="w-full max-w-4xl flex sm:flex-row flex-col-reverse bg-white-100 rounded-3xl shadow-2xl overflow-hidden">

                <div class="sm:w-1/2 p-8 space-y-6">
                    <h1 class="text-3xl font-bold text-black">Sign in</h1>
                    <p class="text-black">
                        If you don't have an account register<br />
                        You can <span class="text-blue-500 cursor-pointer hover:underline"
                            @click="router.push('/register')">Register here!</span>
                    </p>

                    <form @submit.prevent="handleLogin" class="space-y-4">
                        <div>
                            <label class="block text-sm font-medium text-black">Email</label>
                            <div class="flex items-center border-b border-black py-2">
                                <span class="mr-2">📧</span>
                                <input v-model="email" type="text" maxlength="50"
                                    class="w-full bg-transparent focus:outline-none text-black"
                                    placeholder="Enter your email address" />
                            </div>
                        </div>

                        <div>
                            <label class="block text-sm font-medium text-black">Password</label>
                            <div class="flex items-center border-b border-black py-2">
                                <span class="mr-2">🔒</span>
                                <input v-model="password" type="password" maxlength="14"
                                    class="w-full bg-transparent focus:outline-none text-black"
                                    placeholder="Enter your password"/>
                            </div>
                        </div>

                        <p v-if="error" class="text-red-500 mt-2">{{ error }}</p>

                        <button :disabled="!isFormValid || loading" :class="[
                            'w-full py-3 rounded-lg transition',
                            isFormValid && !loading ? 'bg-black text-white hover:bg-blue-950' : 'bg-gray-400 text-gray-200 cursor-not-allowed'
                        ]">
                            Login
                        </button>
                    </form>
                </div>

                <div class="sm:w-1/2 bg-black  flex flex-col items-center justify-center text-white p-8 relative">
                    <div class="text-xl font-bold absolute top-6 right-8 hov cursor-pointer">
                    </div>
                    <h2 class="text-3xl font-bold">ITB MSHOP</h2>
                </div>

            </div>

        </div>
        <Footer />
    </div>
</template>

<script setup>

import { ref, computed, onMounted } from 'vue';
import Header from '../components/Header.vue';
import Footer from '../components/Footer.vue';
import { useRouter } from 'vue-router';
import { loginUser } from '../libs/fetchUser.js';
import { useAlertStore } from "@/stores/alertStore";
import Alert from "../components/Alert.vue";
const alertStore = useAlertStore();
const router = useRouter()
const email = ref("");
const password = ref("");
const error = ref("");
const loading = ref(false);
const NotActivate = ref(false)
const notLogIn = computed(() => alertStore.getModuleAlert("users","notSignIn"))

const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

const isFormValid = computed(() => {
    const isEmailValid = emailRegex.test(email.value);
    const isPasswordNotEmpty = password.value.length > 0;

    return isEmailValid && isPasswordNotEmpty;
});

onMounted(() => {
    setTimeout(() => {
        alertStore.setModuleAlert("users",null)
    },6000)
})

function decodeJwt(token) {
  try {
    const payload = token.split('.')[1]; 
    const decoded = JSON.parse(atob(payload.replace(/-/g, '+').replace(/_/g, '/')));
    return decoded;
  } catch (error) {
    console.error('Invalid token', error);
    return null;
  }
}

const handleLogin = async () => {
    error.value = "";
    NotActivate.value = false
    loading.value = true;

    const result = await loginUser(email.value, password.value);
    alertStore.setModuleAlert('users', 'login')
    if (result.success) {
    const accessToken = result.data.access_token; 
    const refreshToken = result.data.refresh_token;

    localStorage.setItem("access_token", accessToken);
    localStorage.setItem("refresh_token", refreshToken);

    const userInfo = decodeJwt(accessToken);
    if (userInfo) {
  if (userInfo.email) {
    localStorage.setItem("email", userInfo.email);
  }
  if (userInfo.role) {
    localStorage.setItem("role", userInfo.role);
  }
  if (userInfo.role) {
    localStorage.setItem("id", userInfo.id);
  }
  if (userInfo.nickname) {
    localStorage.setItem("nickname", userInfo.nickname);
  } else if (userInfo.sub) {
    localStorage.setItem("nickname", userInfo.sub);
  }
}

    router.push({ name: "sale-items" });
} else {
        if (result.status === 403) {
            NotActivate.value = true
            setTimeout(() => {
                NotActivate.value = false;
            }, 10000)
        } else {
            error.value = result.message;
        }
        email.value = "";
        password.value = "";
    }
    loading.value = false;
}
</script>
