<template>
  <SaleItemForm :formtype="'add'" :form="initialForm">
    <template #header>
      <div class="bg-blue-50 rounded-xl p-6 mb-6">
        <h2 class="text-xl font-semibold text-gray-800 mb-1">
          Add New Product
        </h2>
        <p class="text-gray-500 text-sm">
          Fill in the details below to add a new product
        </p>
      </div>
    </template>
  </SaleItemForm>
</template>

<script setup>
import { reactive, ref } from "vue";
import SaleItemForm from "./SaleItemForm.vue"; 

const initialForm = ref({
  brandName: "",
  model: "",
  price: 0,
  quantity: 1,
  description: "",
  ramGb: null,
  screenSizeInch: null,
  storageGb: null,
  color: "",
  images: [],
});
</script>

<style scoped></style>