<template>
  <Header/>
  <div class="min-h-screen bg-gradient-to-br from-indigo-100 via-white to-purple-100 flex justify-center items-center  ">
  
  <div class="p-6 mb-30 max-w-lg mx-auto bg-white shadow rounded-xl relative">

    <div class="flex justify-end">
      <button type="button" @click="handleBack"
        class="bg-blue-500 text-white px-4 py-2 rounded-lg hover:bg-blue-600 transition-colors duration-200">
        Back
      </button>
    </div>
    <h2 class="text-2xl font-bold mb-6 text-center">Account Registration</h2>

    <div class="flex justify-center mb-6">
      <button class="px-6 py-2 rounded-l-lg"
        :class="accountType === 'BUYER' ? 'bg-orange-500 text-white' : 'bg-gray-200'" @click="accountType = 'BUYER'"
        id="itbms-account-type-buyer">
        Buyer
      </button>
      <button class="px-6 py-2 rounded-r-lg"
        :class="accountType === 'SELLER' ? 'bg-orange-500 text-white' : 'bg-gray-200'" @click="accountType = 'SELLER'"
        id="itbms-account-type-seller">
        Seller
      </button>
    </div>

    <form @submit.prevent="handleSubmit" class="space-y-4">

      <input id="itbms-nickname" @blur="trim('nickname')" v-model="form.nickname" placeholder="Nickname" class="input"
      :ref="(el) => (inputRefs[0] = el)"
      @keydown.enter.prevent="handleEnter(0)" />
      <input id="itbms-email" v-model.trim="form.email" type="email" placeholder="Email" class="input" 
      :ref="(el) => (inputRefs[1] = el)"
      @keydown.enter.prevent="handleEnter(1)"/>

      <input id="itbms-password" @blur="trim('password')" v-model="form.password" type="password" placeholder="Password" class="input" 
      :ref="(el) => (inputRefs[2] = el)"
      @keydown.enter.prevent="handleEnter(2)"/>

      <div class="text-red-400 italic" v-if="form.password && !passwordPass">
        <span :class="{ 'text-red-500': !lowercasePass, 'text-green-500': lowercasePass }">
          *input must have lowercase character
        </span><br>
        <span :class="{ 'text-red-500': !uppercasePass, 'text-green-500': uppercasePass }">
          *input must have uppercase character
        </span><br>
        <span :class="{ 'text-red-500': !lengthPass, 'text-green-500': lengthPass }">
          *input must be at least 8 characters
        </span><br>
        <span :class="{ 'text-red-500': !numberPass, 'text-green-500': numberPass }">
          *input must have a number (0–9)
        </span><br>
        <span :class="{ 'text-red-500': !SpecialCharacterPass, 'text-green-500': SpecialCharacterPass }">
          *input must have a special character
        </span>
      </div>

      <input id="itbms-fullname" @blur="trim('fullname')" v-model="form.fullname" placeholder="Fullname" class="input" 
      :ref="(el) => (inputRefs[3] = el)"
      @keydown.enter.prevent="handleEnter(3)"/>


      <div v-if="accountType === 'SELLER'" class="space-y-3">
        <input id="itbms-mobile" @blur="trim('mobileNumber')" v-model="form.mobileNumber" placeholder="Mobile Number" class="input" 
      :ref="(el) => (inputRefs[4] = el)"
      @keydown.enter.prevent="handleEnter(4)"/>
        <input id="itbms-bank-account-no" @blur="trim('bankAccountNo')" v-model="form.bankAccountNo" placeholder="Bank Account No" class="input" 
        :ref="(el) => (inputRefs[5] = el)"
      @keydown.enter.prevent="handleEnter(5)"/>
        <input id="itbms-bank-name" @blur="trim('bankName')" v-model="form.bankName" placeholder="Bank Name" class="input" 
        :ref="(el) => (inputRefs[6] = el)"
      @keydown.enter.prevent="handleEnter(6)"/>
        <input id="itbms-card-no" @blur="trim('nationalId')" v-model="form.nationalId" placeholder="National Card No" class="input" 
        :ref="(el) => (inputRefs[7] = el)"
      @keydown.enter.prevent="handleEnter(7)"/>

        
<div class="flex gap-6">
  <div class="flex flex-col items-center border-2 border-dashed border-gray-300 hover:border-blue-500 rounded-xl p-6 w-1/2 bg-gradient-to-br from-blue-50 to-indigo-50 hover:from-blue-100 hover:to-indigo-100 transition-all duration-300 ease-in-out transform hover:scale-105 hover:shadow-lg group cursor-pointer relative overflow-hidden">
    <!-- Decorative background elements -->
    <div class="absolute top-2 right-2 w-3 h-3 bg-blue-200 rounded-full opacity-60"></div>
    <div class="absolute bottom-3 left-3 w-2 h-2 bg-indigo-200 rounded-full opacity-40"></div>
    
    <!-- Empty state (shown when no image) -->
    <div v-show="!frontImagePreview.show" class="flex flex-col items-center">
      <!-- Upload icon -->
      <div class="mb-4 p-3 bg-white rounded-full shadow-sm group-hover:shadow-md transition-shadow">
        <svg class="w-8 h-8 text-blue-500 group-hover:text-blue-600 transition-colors" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M9 12l3 3m0 0l3-3m-3 3V9"></path>
        </svg>
      </div>
      
      <label for="itbms-card-photo-front" class="mb-3 text-lg font-semibold text-gray-700 group-hover:text-blue-700 transition-colors cursor-pointer">
        📄 Front Side
      </label>
      
      <p class="text-sm text-gray-500 mb-4 text-center px-2">
        Click to upload or drag & drop your image here
      </p>
      
      <div class="text-xs text-gray-400 bg-white/70 rounded-full px-3 py-1">
        PNG, JPG up to 2MB
      </div>
    </div>
    
    <!-- Image preview state (shown when image is selected) -->
    <div v-show="frontImagePreview.show" class="w-full h-full flex flex-col items-center">
      <div class="relative group/preview">
        <img :src="frontImagePreview.src" alt="Front side preview" class="w-32 h-32 object-cover rounded-lg shadow-md mb-3">
        
        <!-- Change image overlay -->
        <div class="absolute inset-0 bg-black bg-opacity-50 opacity-0 group-hover/preview:opacity-100 transition-opacity rounded-lg flex items-center justify-center">
          <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"></path>
          </svg>
        </div>
      </div>
      
      <p class="text-sm font-medium text-blue-700 mb-1">Front Side</p>
      <p class="text-xs text-gray-500 text-center mb-2">{{ frontImagePreview.fileName }}</p>
      
      <button type="button" @click="clearImage('front')" class="text-xs text-red-500 hover:text-red-700 underline z-30">
        Remove image
      </button>
    </div>
    
    <input 
      id="itbms-card-photo-front" 
      type="file" 
      accept="image/*"
      @change="handleFile($event, 'front')" 
      class="absolute inset-0 w-full h-full opacity-0 cursor-pointer z-10"
    />
  </div>
  
  <div class="flex flex-col items-center border-2 border-dashed border-gray-300 hover:border-green-500 rounded-xl p-6 w-1/2 bg-gradient-to-br from-green-50 to-emerald-50 hover:from-green-100 hover:to-emerald-100 transition-all duration-300 ease-in-out transform hover:scale-105 hover:shadow-lg group cursor-pointer relative overflow-hidden">
    <!-- Decorative background elements -->
    <div class="absolute top-2 right-2 w-3 h-3 bg-green-200 rounded-full opacity-60"></div>
    <div class="absolute bottom-3 left-3 w-2 h-2 bg-emerald-200 rounded-full opacity-40"></div>
    
    <!-- Empty state (shown when no image) -->
    <div v-show="!backImagePreview.show" class="flex flex-col items-center">
      <!-- Upload icon -->
      <div class="mb-4 p-3 bg-white rounded-full shadow-sm group-hover:shadow-md transition-shadow">
        <svg class="w-8 h-8 text-green-500 group-hover:text-green-600 transition-colors" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M9 12l3 3m0 0l3-3m-3 3V9"></path>
        </svg>
      </div>
      
      <label for="itbms-card-photo-back" class="mb-3 text-lg font-semibold text-gray-700 group-hover:text-green-700 transition-colors cursor-pointer">
        📄 Back Side
      </label>
      
      <p class="text-sm text-gray-500 mb-4 text-center px-2">
        Click to upload or drag & drop your image here
      </p>
      
      <div class="text-xs text-gray-400 bg-white/70 rounded-full px-3 py-1">
        PNG, JPG up to 2MB
      </div>
    </div>
    
    <!-- Image preview state (shown when image is selected) -->
    <div v-show="backImagePreview.show" class="w-full h-full flex flex-col items-center">
      <div class="relative group/preview">
        <img :src="backImagePreview.src" alt="Back side preview" class="w-32 h-32 object-cover rounded-lg shadow-md mb-3">
        
        <!-- Change image overlay -->
        <div class="absolute inset-0 bg-black bg-opacity-50 opacity-0 group-hover/preview:opacity-100 transition-opacity rounded-lg flex items-center justify-center">
          <svg class="w-6 h-6 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"></path>
          </svg>
        </div>
      </div>
      
      <p class="text-sm font-medium text-green-700 mb-1">Back Side</p>
      <p class="text-xs text-gray-500 text-center mb-2">{{ backImagePreview.fileName }}</p>
      
      <button type="button" @click="clearImage('back')" class="text-xs text-red-500 hover:text-red-700 underline z-30">
        Remove image
      </button>
    </div>
    
    <input 
      id="itbms-card-photo-back" 
      type="file" 
      accept="image/*"
      @change="handleFile($event, 'back')" 
      class="absolute inset-0 w-full h-full opacity-0 cursor-pointer z-10"
    />
  </div>
</div>
      </div>

      <div class="flex justify-between pt-4">
        <button type="submit" id="itbms-submit-button" :class="[
          'px-6 py-2 rounded-lg font-semibold transition-all duration-200 ease-in-out',
          isFormValid
            ? 'bg-green-500 text-white shadow-md hover:bg-green-600 hover:shadow-lg cursor-pointer'
            : 'bg-gray-300 text-gray-600 shadow-sm cursor-not-allowed'
        ]" :disabled="!isFormValid">
          Submit
        </button>
        <button type="button" id="itbms-cancel-button" @click="handleCancel" class="bg-gray-400 px-4 py-2 rounded-lg">
          Cancel
        </button>
      </div>
    </form>
  </div>
  </div>
  <Footer/>
</template>

<script setup>
import { ref, watch, computed } from "vue";
import { useRouter } from "vue-router";
import { register } from "@/libs/fetchSaleItem";
import { useAlertStore } from "@/stores/alertStore";
import Header from "../components/Header.vue";
import Footer from "../components/Footer.vue";

const alertStore = useAlertStore();
const router = useRouter();

// INPUTREFS
const inputRefs = ref([]);

// HANDLE ENTER
const handleEnter = (index) => {
  const nextInput = inputRefs.value[index + 1];
  if (nextInput) nextInput.focus();
};

const form = ref({
  nickname: "",
  email: "",
  password: "",
  fullname: "",
  mobileNumber: "",
  bankAccountNo: "",
  bankName: "",
  nationalId: "",
  cardPhotoFront: null,
  cardPhotoBack: null
});

const accountType = ref("BUYER");

// Image preview states
const frontImagePreview = ref({
  show: false,
  src: "",
  fileName: ""
});

const backImagePreview = ref({
  show: false,
  src: "",
  fileName: ""
});

const lowercasePass = ref(false);
const uppercasePass = ref(false);
const numberPass = ref(false);
const lengthPass = ref(false);
const passwordPass = ref(false);
const SpecialCharacterPass = ref(false);

watch(() => form.value.password, (newVal) => {
  lowercasePass.value = /[a-z]/.test(newVal);
  uppercasePass.value = /[A-Z]/.test(newVal);
  numberPass.value = /[0-9]/.test(newVal);
  SpecialCharacterPass.value = /[!@#$%^&*(),./\\?":{}|<>]/.test(newVal);
  lengthPass.value = newVal.length >= 8;
  passwordPass.value =
    lowercasePass.value &&
    uppercasePass.value &&
    numberPass.value &&
    lengthPass.value &&
    SpecialCharacterPass.value;
});

const isFormValid = computed(() => {
  if (!form.value.nickname || !form.value.email || !form.value.password || !form.value.fullname) {
    return false;
  }

  if (!passwordPass.value) return false;

  if (accountType.value === "SELLER") {
    if (!form.value.bankAccountNo || !form.value.bankName || !form.value.nationalId || !form.value.cardPhotoFront || !form.value.cardPhotoBack || !form.value.mobileNumber) {
      return false;
    }
  }

  return true;
});

function handleFile(event, side) {
  const file = event.target.files[0];
  
  if (file) {
    // Validate file size (2MB limit)
    if (file.size > 2 * 1024 * 1024) {
      alert('File size must be less than 2MB');
      return;
    }

    // Update form data
    if (side === 'front') {
      form.value.cardPhotoFront = file;
    } else {
      form.value.cardPhotoBack = file;
    }

    // Create a FileReader to read the image file
    const reader = new FileReader();
    
    reader.onload = function(e) {
      // Show the image preview
      showImagePreview(side, e.target.result, file.name);
    };
    
    reader.readAsDataURL(file);
    
    console.log(`${side} file selected:`, file);
  }
}

function showImagePreview(side, imageSrc, fileName) {
  if (side === 'front') {
    frontImagePreview.value = {
      show: true,
      src: imageSrc,
      fileName: fileName
    };
  } else {
    backImagePreview.value = {
      show: true,
      src: imageSrc,
      fileName: fileName
    };
  }
}

function clearImage(side) {
  const input = document.getElementById(`itbms-card-photo-${side}`);
  if (input) {
    input.value = '';
  }

  if (side === 'front') {
    form.value.cardPhotoFront = null;
    frontImagePreview.value = {
      show: false,
      src: "",
      fileName: ""
    };
  } else {
    form.value.cardPhotoBack = null;
    backImagePreview.value = {
      show: false,
      src: "",
      fileName: ""
    };
  }
}

async function handleSubmit() {
  if (!isFormValid.value) return;

  const formData = new FormData();

  formData.append("userType", accountType.value);
  formData.append("nickname", form.value.nickname);
  formData.append("email", form.value.email);
  formData.append("password", form.value.password);
  formData.append("fullName", form.value.fullname);
 
  if (accountType.value === "SELLER") {
    formData.append("mobileNumber", form.value.mobileNumber);
    formData.append("bankAccount", form.value.bankAccountNo);
    formData.append("bankName", form.value.bankName);
    formData.append("idCardNumber", form.value.nationalId);

    if (form.value.cardPhotoFront) {
      formData.append("idCardImageFront", form.value.cardPhotoFront);
    }
    if (form.value.cardPhotoBack) {
      formData.append("idCardImageBack", form.value.cardPhotoBack);
    }
  }

  try {
    const result = await register(formData);
    console.log("Registered successfully:", result);
     alertStore.setModuleAlert('users','register')
    if (accountType.value === "BUYER") {
      router.push({ name: "sale-items" });
    } else if (accountType.value === "SELLER") {
      router.push({ name: "sale-items" });
    }
  } catch (e) {
    console.error("Registration failed:", e);
  }
}

function handleCancel() {
  form.value = {
    nickname: "",
    email: "",
    password: "",
    fullname: "",
    mobileNumber: "",
    bankAccountNo: "",
    bankName: "",
    nationalId: "",
    cardPhotoFront: null,
    cardPhotoBack: null
  };
  accountType.value = "BUYER";
  
  frontImagePreview.value = { show: false, src: "", fileName: "" };
  backImagePreview.value = { show: false, src: "", fileName: "" };
}

function handleBack() {
  router.back();
}

// TRIM VALUE
const trim = (key) => {
  if (typeof form.value[key] === "string") {
    form.value[key] = form.value[key].trim();
  }
};

</script>

<style scoped>
.input {
  width: 100%;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 8px;
}
</style>