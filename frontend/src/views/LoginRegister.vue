<template>
     <div class="relative flex items-center justify-center min-h-screen bg-gray-100 transition-all">
    <div 
      class="bg-white p-6 rounded-2xl shadow-xl w-96 text-center transition-all duration-500"
      :class="{
        'absolute left-10 top-1/2 transform -translate-y-1/2': movedLeft, 
        'top-1/3': !movedLeft 
      }"
    >
      <h2 class="text-2xl font-bold mb-4">What do you want to do?</h2>
      <div class="flex flex-row gap-4 justify-center text-xl font-bold">
        <button 
          class="flex flex-col items-center justify-center bg-yellow-400 text-white py-2 px-4 rounded-xl hover:bg-yellow-500 transition"
          :class="{ 'border-2 border-black': role === 'seller' }"
          @click="selectRole('seller')"
        >
          <img src="../../assets/store.png" alt="seller" class="w-16 h-16 mb-2" />
          <span class="text-black">Sell product</span>
        </button>
        <button 
          class="flex flex-col items-center justify-center bg-yellow-400 text-white py-2 px-4 rounded-xl hover:bg-yellow-500 transition"
          :class="{ 'border-2 border-black': role === 'buyer' }"
          @click="selectRole('buyer')"
        >
          <img src="../../assets/cart.png" alt="Buyer" class="w-16 h-16 mb-2" />
          <span class="text-black">Buy product</span>
        </button>
      </div>
    </div>

    <div v-if="role !== ''" class="absolute left-1/2 transform -translate-x-1/2 top-1/2 -translate-y-1/2">
      <LoginRegister :role="role" />
    </div>
  </div>
  <div class="flex items-center justify-center bg-gray-100">
    <div class="w-full max-w-md p-8 space-y-4 bg-white rounded-lg shadow-md">
      <h2 class="text-2xl font-semibold text-center">{{ isRegister ? 'Register' : 'Login' }}</h2>

      <form class="space-y-4" @submit="handleSubmit">
        <div v-if="isRegister">
          <label class="block text-sm font-medium text-gray-700">Fullname</label>
          <input type="text" v-model="Fullname"
            class="w-full px-4 py-2 mt-1 border rounded-md focus:ring focus:ring-indigo-200" required>
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700">Email</label>
          <input type="email" v-model="email"
            class="w-full px-4 py-2 mt-1 border rounded-md focus:ring focus:ring-indigo-200" required>
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700">Password</label>
          <input type="password" v-model="password"
            class="w-full px-4 py-2 mt-1 border rounded-md focus:ring focus:ring-indigo-200" required>
        </div>
        <div class="text-red-400 italic" v-if="isRegister && !passwordPass">
          <span :class="{ 'text-red-500': !lowercasePass, 'text-green-500': lowercasePass }">*input must have lowercases
            character </span><br>
          <span :class="{ 'text-red-500': !uppercasePass, 'text-green-500': uppercasePass }">*input must have uppercases
            character</span> <br>
          <span :class="{ 'text-red-500': !lengthPass, 'text-green-500': lengthPass }">*input must be at least 7
            character </span><br>
          <span :class="{ 'text-red-500': !numberPass, 'text-green-500': numberPass }">*input must have
            number(0-9)</span>
        </div>
        <div v-if="isRegister">
          <label class="block text-sm font-medium text-gray-700">Re-Enter Password</label>
          <input type="password" v-model="passwordReEnter"
            class="w-full px-4 py-2 mt-1 border rounded-md focus:ring focus:ring-indigo-200" required>
        </div>
        <div v-if="isRegister && props.role === 'vendor'">
          <label class="block text-sm font-medium text-gray-700">Store-Name</label>
          <input type="text" v-model="storename"
            class="w-full px-4 py-2 mt-1 border rounded-md focus:ring focus:ring-indigo-200" required>
        </div>
        <div v-if="isRegister && props.role === 'buyer'">
          <label class="block text-sm font-medium text-gray-700">Address</label>
          <input type="text" v-model="Address"
            title="*Example: 100/1 Suksawat Street, Phrapadang, Samutprakarn, Thailand"
            class="w-full px-4 py-2 mt-1 border rounded-md focus:ring focus:ring-indigo-200" required>
        </div>
        <div v-if="isRegister && props.role === 'buyer'">
          <label class="block text-sm font-medium text-gray-700">ZIP or postal code (optional)</label>
          <input type="text" v-model="ZIP"
            class="w-full px-4 py-2 mt-1 border rounded-md focus:ring focus:ring-indigo-200">
        </div>   
        <Alert v-if="alertWord" :word="alertWord" />
        <button type="submit"
          class="w-full px-4 py-2 font-medium text-black bg-yellow-300 rounded-md hover:bg-yellow-400">Submit</button>
      </form>
      <p class="text-sm text-center text-gray-600">
        <span>{{ isRegister ? 'Already have an account?' : "Don't have an account?" }}</span>
        <a href="#" @click="switchRegisterLogin" class="text-indigo-600 hover:underline">{{ isRegister ? 'Login' :
          'Register' }}</a>
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue"
import { useRouter } from 'vue-router'

const router = useRouter()
// const nextId = data.users.length + 1
const isRegister = ref(false)
const password = ref('')
const passwordReEnter = ref('')
const passwordPass = ref(false)
const lowercasePass = ref(false)
const uppercasePass = ref(false)
const numberPass = ref(false)
const lengthPass = ref(false)
const passwordMatch = ref(false)
const Fullname = ref('')
const email = ref('')
const Address = ref('')
const ZIP = ref('')
const storename = ref('')
const alertWord = ref('')

// const props = defineProps({
//   role: {
//     type: String,
//     required: true
//   }
// })

// const switchRegisterLogin = () => {
//   isRegister.value = !isRegister.value
//   email.value = ''
//   password.value = ''
//   passwordReEnter.value = ''
//   alertWord.value = ''
// }

// watch(password, (newPassword) => {
//   lowercasePass.value = !!newPassword.match(/[a-z]/)
//   uppercasePass.value = !!newPassword.match(/[A-Z]/)
//   numberPass.value = !!newPassword.match(/[0-9]/)
//   lengthPass.value = newPassword.length >= 7
//   passwordPass.value = lowercasePass.value && uppercasePass.value && numberPass.value && lengthPass.value
// })

// const matchPassword = () => {
//   if (password.value !== passwordReEnter.value) {
//     alertWord.value = "Passwords do not match."
//     passwordMatch.value = false
//     return false
//   }
//   passwordMatch.value = true
//   return true
// }

// const checkEmail = async (email) => {
//   try {
//     const checkedMail = await fetch(`${import.meta.env.VITE_APP_URL}/users?email=${email}`)
//     const EmailValid = await checkedMail.json()
//     return EmailValid.length > 0
//   } catch (error) {
//     return false
//   }
// }

// const checkStoreName = async (storename) => {
//   try {
//     const respone = await fetch(`${import.meta.env.VITE_APP_URL}/users`)
//     const users = await respone.json()
//     return users.some(user =>
//       user.StoreName?.toLowerCase().trim() === storename.toLowerCase().trim()
//     )
//   } catch (error) {
//     console.error("Error checking store name:", error)
//     return false
//   }
// }

// const handleSubmit = async (event) => {
//   event.preventDefault()
//   matchPassword()

//   if (isRegister.value && !matchPassword()){  
//     password.value = ''
//     passwordReEnter.value = ''
//     return
//   }

//   if (isRegister.value) {
//     const emailDuplicate = await checkEmail(email.value)
//     if (emailDuplicate) {
//       alertWord.value = "This email is already in use."
//       email.value = ''
//       password.value = ''
//       passwordReEnter.value = ''
//       return
//     }
//   }

//   if (props.role === "vendor" && isRegister.value) {
//     const storeDuplicate = await checkStoreName(storename.value)
//     if (storeDuplicate) {
//       alertWord.value = "This Store-name is already in use."
//       storename.value = ''
//       return
//     }
//   }

//   if (isRegister.value && passwordPass.value && passwordMatch.value) {
//     const newUser = {
//       id: String(nextId),
//       role: props.role,
//       Fullname: Fullname.value,
//       email: email.value,
//       password: password.value
//     }

//     if (props.role === "buyer") {
//       newUser.Address = Address.value
//       newUser.ZIP = ZIP.value
//       newUser.order = ""
//     } else {
//       newUser.StoreName = storename.value
//       newUser.Ownproduct = ""
//     }

//     try {
//       const response = await fetch(`${import.meta.env.VITE_APP_URL}/users`, {
//         method: "POST",
//         headers: {
//           "Content-Type": "application/json",
//         },
//         body: JSON.stringify(newUser),
//       })

//       if (response.ok) {
//         if (props.role === "buyer") {
//               router.push({ name: 'MainPageCustomer', params: { email: email.value } })
//             } else {
//               router.push({ name: 'MainPageVendor', params: { email: email.value } })
//             }
//         return
//       } else {
//         alertWord.value = "Registration failed!"
//         password.value = ''
//         passwordReEnter.value = ''
//       }
//     } catch (error) {
//       alertWord.value = "Unable to register."
//       password.value = ''
//       passwordReEnter.value = ''
//     }
//   } else {
//     try {
//       const emailExists = await fetch(`${import.meta.env.VITE_APP_URL}/users?email=${email.value}`)
//       const users = await emailExists.json()
//       if (users.length === 0) {
//         alertWord.value = "No account found."
//         password.value = ''
//         passwordReEnter.value = ''
//       } else {
//         const user = users[0]
//         if (user.password === password.value) {
//           if (user.role === props.role) {
//             if (props.role === "buyer") {
//               router.push({ name: 'MainPageCustomer', params: { email: email.value } })
//             } else {
//               router.push({ name: 'MainPageVendor', params: { email: email.value } })
//             }
//           } else {
//             alertWord.value = `This account is not a ${props.role}.`
//             password.value = ''
//           }
//         } else {
//           alertWord.value = "Email or password is Incorrect."
//           password.value = ''
//         }
//       }
//     } catch (error) {
//       alertWord.value = "Login failed."
//       password.value = ''
//     }
//   }
// }

// const emit = defineEmits(['roleSelected'])
// const role = ref('')
// const movedLeft = ref(false)

// const selectRole = (selectedRole) => {
//   role.value = selectedRole
//   movedLeft.value = true
//   emit('roleSelected', selectedRole)
// }

</script>

<style>

</style>