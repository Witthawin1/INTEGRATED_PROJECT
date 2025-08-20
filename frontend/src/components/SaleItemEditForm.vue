<template>
  <SaleItemForm :formtype="'edit'" :form="productData">
    <template #header>
      <div class="bg-blue-50 rounded-xl p-6 mb-6">
        <h2 class="text-xl font-semibold text-gray-800 mb-1">
          Edit Product
        </h2>
        <p class="text-gray-500 text-sm">
          Update the product details below
        </p>
      </div>
    </template>
  </SaleItemForm>
</template>

<script setup>
import { reactive, ref, onMounted } from "vue";
import SaleItemForm from "./SaleItemForm.vue";
import { useRoute } from "vue-router";
import { fetchSaleItemById } from "@/libs/fetchSaleItem"; 

const route = useRoute();
const productData = ref(null);

onMounted(async () => {
  const productId = route.params.id; 
  if (productId) {
    try {
      const data = await fetchSaleItemById(productId);
      productData.value = data;
    } catch (error) {
      console.error("Failed to fetch product data:", error);
    }
  }
});
</script>

<style scoped></style>