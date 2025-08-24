<template>
  <div class="p-6 max-w-lg mx-auto bg-white shadow rounded-xl">
    <h2 class="text-2xl font-bold mb-6 text-center">Account Registration</h2>

    <!-- Toggle Buyer / Seller -->
    <div class="flex justify-center mb-6">
      <button
        class="px-6 py-2 rounded-l-lg"
        :class="accountType === 'BUYER' ? 'bg-orange-500 text-white' : 'bg-gray-200'"
        @click="accountType = 'BUYER'"
        id="itbms-account-type-buyer"
      >
        Buyer
      </button>
      <button
        class="px-6 py-2 rounded-r-lg"
        :class="accountType === 'SELLER' ? 'bg-orange-500 text-white' : 'bg-gray-200'"
        @click="accountType = 'SELLER'"
        id="itbms-account-type-seller"
      >
        Seller
      </button>
    </div>

    <!-- Registration Form -->
    <form @submit.prevent="handleSubmit" class="space-y-4">

      <input id="itbms-nickname" v-model="form.nickname" placeholder="Nickname" class="input" />
      <input id="itbms-email" v-model="form.email" type="email" placeholder="Email" class="input" />
      <input id="itbms-password" v-model="form.password" type="password" placeholder="Password" class="input" />
      <input id="itbms-fullname" v-model="form.fullname" placeholder="Fullname" class="input" />
      <input id="itbms-mobile" v-model="form.mobile" placeholder="Mobile" class="input" />

      <!-- Seller-only fields -->
      <div v-if="accountType === 'SELLER'" class="space-y-3">
        <input id="itbms-bank-account-no" v-model="form.bankAccountNo" placeholder="Bank Account No" class="input" />
        <input id="itbms-bank-name" v-model="form.bankName" placeholder="Bank Name" class="input" />
        <input id="itbms-card-no" v-model="form.cardNo" placeholder="National Card No" class="input" />

        <!-- File upload -->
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

      <!-- Buttons -->
      <div class="flex justify-between pt-4">
        <button type="submit" id="itbms-submit-button" class="bg-green-500 text-white px-4 py-2 rounded-lg">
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
import { ref } from "vue";

const accountType = ref("BUYER");

const form = ref({
  nickname: "",
  email: "",
  password: "",
  fullname: "",
  mobile: "",
  bankAccountNo: "",
  bankName: "",
  cardNo: "",
  cardPhotoFront: null,
  cardPhotoBack: null
});

function handleFile(event, type) {
  if (type === "front") form.value.cardPhotoFront = event.target.files[0];
  if (type === "back") form.value.cardPhotoBack = event.target.files[0];
}

function handleSubmit() {
  console.log("Registering:", accountType.value, form.value);
  // 👉 send to /register
}

function handleCancel() {
  form.value = {};
  accountType.value = "BUYER";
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
