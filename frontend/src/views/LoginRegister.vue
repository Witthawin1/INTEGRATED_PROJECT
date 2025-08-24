<template>
  <div class="p-6 max-w-lg mx-auto bg-white shadow rounded-xl relative">

    <div class="flex justify-end mb-4">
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

      <input id="itbms-nickname" v-model="form.nickname" placeholder="Nickname" class="input" />
      <input id="itbms-email" v-model="form.email" type="email" placeholder="Email" class="input" />

      <input id="itbms-password" v-model="form.password" type="password" placeholder="Password" class="input" />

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

      <input id="itbms-fullname" v-model="form.fullname" placeholder="Fullname" class="input" />
      <input id="itbms-mobile" v-model="form.mobileNumber" placeholder="Mobile Number" class="input" />

      <div v-if="accountType === 'SELLER'" class="space-y-3">
        <input id="itbms-bank-account-no" v-model="form.bankAccountNo" placeholder="Bank Account No" class="input" />
        <input id="itbms-bank-name" v-model="form.bankName" placeholder="Bank Name" class="input" />
        <input id="itbms-card-no" v-model="form.nationalId" placeholder="National Card No" class="input" />

        <div class="flex gap-4">
          <div class="flex flex-col items-center border rounded-lg p-3 w-1/2">
            <label for="frontUpload" class="mb-2">Front side</label>
            <input id="itbms-card-photo-front" type="file" @change="handleFile($event, 'front')" />
          </div>
          <div class="flex flex-col items-center border rounded-lg p-3 w-1/2">
            <label for="backUpload" class="mb-2">Back side</label>
            <input id="itbms-card-photo-back" type="file" @change="handleFile($event, 'back')" />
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
</template>

<script setup>
import { ref, watch, computed } from "vue";
import { useRouter } from "vue-router";
import { register } from "@/libs/fetchSaleItem";

const router = useRouter();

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
  SpecialCharacterPass.value = /[!@#$%^&*(),.?":{}|<>]/.test(newVal);
  lengthPass.value = newVal.length >= 8;
  passwordPass.value =
    lowercasePass.value &&
    uppercasePass.value &&
    numberPass.value &&
    lengthPass.value &&
    SpecialCharacterPass.value;
});

const isFormValid = computed(() => {
  if (!form.value.nickname || !form.value.email || !form.value.password || !form.value.fullname || !form.value.mobileNumber) {
    return false;
  }

  if (!passwordPass.value) return false;

  if (accountType.value === "SELLER") {
    if (!form.value.bankAccountNo || !form.value.bankName || !form.value.nationalId || !form.value.cardPhotoFront || !form.value.cardPhotoBack) {
      return false;
    }
  }

  return true;
});

function handleFile(event, type) {
  if (type === "front") form.value.cardPhotoFront = event.target.files[0];
  if (type === "back") form.value.cardPhotoBack = event.target.files[0];
}

async function handleSubmit() {
  if (!isFormValid.value) return;

  const formData = new FormData();

  formData.append("accountType", accountType.value);
  formData.append("nickname", form.value.nickname);
  formData.append("email", form.value.email);
  formData.append("password", form.value.password);
  formData.append("fullname", form.value.fullname);
  formData.append("mobileNumber", form.value.mobileNumber);

  if (accountType.value === "SELLER") {
    formData.append("bankAccountNumber", form.value.bankAccountNo);
    formData.append("bankName", form.value.bankName);
    formData.append("nationalId", form.value.nationalId);

    if (form.value.cardPhotoFront) {
      formData.append("files", form.value.cardPhotoFront);
    }
    if (form.value.cardPhotoBack) {
      formData.append("files", form.value.cardPhotoBack);
    }
  }

  try {
    const result = await register(formData);
    console.log("Registered successfully:", result);

    if (accountType.value === "BUYER") {
      router.push({ name: "sale-items" });
    } else if (accountType.value === "SELLER") {
      router.push({ name: "SaleItemList" });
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
}

function handleBack() {
  router.back();
}
</script>


<style scoped>
.input {
  width: 100%;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 8px;
}
</style>
