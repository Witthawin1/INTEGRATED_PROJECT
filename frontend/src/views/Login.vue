<template>
    <div class="bg-gray-50 min-h-screen bg-gradient-to-br from-indigo-100 via-white to-purple-100">
        <Header />
        <div class="min-h-screen flex items-center justify-center ">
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
                                <input v-model="email" type="email"
                                    class="w-full bg-transparent focus:outline-none text-black"
                                    placeholder="Enter your email address" required />
                            </div>
                        </div>

                        <div>
                            <label class="block text-sm font-medium text-black">Password</label>
                            <div class="flex items-center border-b border-black py-2">
                                <span class="mr-2">🔒</span>
                                <input v-model="password" type="password"
                                    class="w-full bg-transparent focus:outline-none text-black"
                                    placeholder="Enter your password" required />
                            </div>
                        </div>

                        <p v-if="error" class="text-red-500 mt-2">{{ error }}</p>

                        <button :disabled="loading"
                            class="w-full bg-black text-white py-3 rounded-lg hover:bg-blue-950 transition">
                            Login
                        </button>
                    </form>
                </div>

                <div class="sm:w-1/2 bg-black  flex flex-col items-center justify-center text-white p-8 relative">
                    <div @click="" class="text-xl font-bold absolute top-6 right-8 hov cursor-pointer">
                    </div>
                    <h2 class="text-3xl font-bold">ITB MSHOP</h2>
                </div>

            </div>
            
        </div>
        <Footer/>
    </div>
</template>

<script setup>
import { ref } from 'vue';
import Header from '../components/Header.vue';
import Footer from '../components/Footer.vue';
import { useRouter } from 'vue-router';
import { loginUser } from '../libs/fetchUser.js';

const router = useRouter()
const email = ref("");
const password = ref("");
const error = ref("");
const loading = ref(false);

const handleLogin = async () => {
  error.value = "";
  loading.value = true;

  const result = await loginUser(email.value, password.value);

  if (result.success) {
    localStorage.setItem("access_token", result.data.access_token);
    localStorage.setItem("refresh_token", result.data.refresh_token);
    router.push({ name: "sale-items" });
  } else {
    error.value = result.message;
  }
  loading.value = false;
}
</script>
