<template>
  <div class="min-h-screen bg-gray-50 flex items-center justify-center p-4">
    <div class="max-w-md w-full bg-white rounded-lg shadow-lg p-8 text-center">
      <!-- Loading Animation -->
      <div class="mb-6">
        <div class="relative mx-auto w-16 h-16">
          <div class="absolute inset-0 border-4 border-blue-200 rounded-full"></div>
          <div class="absolute inset-0 border-4 border-blue-600 rounded-full border-t-transparent animate-spin"></div>
        </div>
      </div>

      <!-- Email Icon -->
      <div class="mb-6">
        <div class="mx-auto w-20 h-20 bg-blue-100 rounded-full flex items-center justify-center">
          <svg class="w-10 h-10 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 8l7.89 4.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"></path>
          </svg>
        </div>
      </div>

      <!-- Main Message -->
      <h2 class="text-2xl font-semibold text-gray-900 mb-4">
        Verify Your Email
      </h2>
      
      <p class="text-gray-600 mb-6 leading-relaxed">
        We've sent a verification link to <strong class="text-gray-900">{{ email }}</strong>. 
      </p>

      <!-- Steps -->
      <div class="text-left mb-8 space-y-3">
        <div class="flex items-center text-sm text-gray-600">
          <div class="w-2 h-2 bg-green-500 rounded-full mr-3"></div>
          Email sent successfully
        </div>
        <div class="flex items-center text-sm text-gray-600">
          <div class="w-2 h-2 bg-blue-500 rounded-full mr-3 animate-pulse"></div>
          Waiting for verification...
        </div>
        <!-- <div class="flex items-center text-sm text-gray-400">
          <div class="w-2 h-2 bg-gray-300 rounded-full mr-3"></div>
          Account activation
        </div> -->
      </div>

      <!-- Timer -->
      <div class="mb-6 text-sm text-gray-500">
        {{ timeElapsed }}
      </div>

      <!-- Actions -->
      <!--<div class="space-y-3">
        <button 
          @click="resendEmail"
          :disabled="resendCooldown > 0"
          :class="[
            'w-full py-3 px-4 rounded-lg font-medium transition-colors',
            resendCooldown > 0 
              ? 'bg-gray-100 text-gray-400 cursor-not-allowed' 
              : 'bg-blue-600 text-white hover:bg-blue-700'
          ]"
        >
          {{ resendCooldown > 0 ? `Resend in ${resendCooldown}s` : 'Resend Email' }}
        </button>
        
        <button 
          @click="checkStatus"
          class="w-full py-3 px-4 border border-gray-300 rounded-lg font-medium text-gray-700 hover:bg-gray-50 transition-colors"
        >
          Check Status
        </button>
      </div>-->

      <!-- Help Text -->
      <p class="text-xs text-gray-500 mt-6">
        Didn't receive the email? Check your spam folder or 
        <button @click="changeEmail" class="text-blue-600 hover:underline">
          use a different email address
        </button>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import {activateEmail} from '../libs/fetchUser.js'
import { useRoute } from 'vue-router'
import router from '@/router/index.js'
import { useAlertStore } from '@/stores/alertStore.js'

const alertStore = useAlertStore()
const route = useRoute()
onMounted(async() => {
  try {
    await activateEmail(route.query.token)
    alertStore.setModuleAlert('users','activate')
    router.push("/sale-items")
  } catch (error) {
    alertStore.setModuleAlert('users','fail-activate')
    router.push("/sale-items")
  }
})

// Props
const props = defineProps({
  email: {
    type: String,
    default: 'user@example.com'
  }
})

// Reactive data
const timeElapsed = ref('0:00')
const resendCooldown = ref(0)
const startTime = ref(Date.now())

// Timers
let timeInterval = null
let cooldownInterval = null

// Methods
const updateTimeElapsed = () => {
  const elapsed = Math.floor((Date.now() - startTime.value) / 1000)
  const minutes = Math.floor(elapsed / 60)
  const seconds = elapsed % 60
  timeElapsed.value = `${minutes}:${seconds.toString().padStart(2, '0')}`
}

// const resendEmail = async () => {
//   if (resendCooldown.value > 0) return
  
//   try {
//     // Simulate API call
//     console.log('Resending verification email...')
    
//     // Start cooldown
//     resendCooldown.value = 60
//     cooldownInterval = setInterval(() => {
//       resendCooldown.value--
//       if (resendCooldown.value <= 0) {
//         clearInterval(cooldownInterval)
//       }
//     }, 1000)
    
//     // Reset timer
//     startTime.value = Date.now()
    
//   } catch (error) {
//     console.error('Failed to resend email:', error)
//   }
// }

// const checkStatus = async () => {
//   try {
//     // Simulate API call to check verification status
//     console.log('Checking verification status...')
    
//     // In a real app, this would check if the email has been verified
//     // and redirect to the next step if successful
    
//   } catch (error) {
//     console.error('Failed to check status:', error)
//   }
// }

const changeEmail = () => {
  // Emit event to parent component or navigate to email change page
  console.log('Change email requested')
}

// Lifecycle
onMounted(() => {
  timeInterval = setInterval(updateTimeElapsed, 1000)
})

onUnmounted(() => {
  if (timeInterval) clearInterval(timeInterval)
  if (cooldownInterval) clearInterval(cooldownInterval)
})
</script>

<style scoped>
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.animate-spin {
  animation: spin 1s linear infinite;
}

.animate-pulse {
  animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: .5;
  }
}
</style>