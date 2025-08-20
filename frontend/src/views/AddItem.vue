<template>
  <div class="flex flex-col min-h-screen bg-gradient-to-br from-indigo-100 via-white to-purple-100 text-black">
    <Header />
    <main class="flex-grow">
      <div class="bg-white text-black px-8 py-10 mx-auto max-w-6xl rounded-2xl shadow-lg mt-8 mb-12">
        <nav class="flex items-center text-lg text-gray-600 mb-6">
          <router-link to="/sale-items"
            class="itbms-home-button font-medium text-blue-600 hover:text-blue-800 transition-colors">
            Home
          </router-link>
          <span class="mx-2 text-gray-400 font-light"> > </span>
          <span class="text-gray-800 font-medium">Add New Product</span>
        </nav>

        <h1 class="text-3xl font-bold text-gray-800 mb-8 border-b border-gray-200 pb-4">
          Add New Product
        </h1>
        <!-- <SaleItemForm @payload="saveProduct" :form="form"></SaleItemForm> -->
         <SaleItemAddForm @payload="saveProduct"></SaleItemAddForm>
      </div>
    </main>
    <Footer />
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import Header from "../components/Header.vue";
import Footer from "../components/Footer.vue";
import { postSaleItem } from "../libs/fetchSaleItem.js";
import { fetchBrands } from "../libs/fetchBrand.js";
import SaleItemForm from "../components/SaleItemForm.vue";
import SaleItemAddForm from "@/components/SaleItemAddForm.vue";
import { useAlertStore } from "../stores/alertStore";

const alertStore = useAlertStore();
const router = useRouter();
const brands = ref([]);

const form = ref({
  brandName: "",
  model: "",
  price: null,
  ramGb: null,
  storageGb: null,
  screenSizeInch: null,
  color: "",
  quantity: null,
  description: "",
});

onMounted(async () => {
  try {
    brands.value = await fetchBrands();
    brands.value.sort((a, b) => a.name.localeCompare(b.name));
  } catch (err) {
    console.error("Failed to load brands", err);
  }
});

const submitting = ref(false);

const saveProduct = async (payload) => {
  try {
    submitting.value = true;
    const formData = new FormData();
    const saleItemData = payload.saleItem;
    console.log("before loop");
    
    // append data in form data
    for (const key in saleItemData) {
      const value = saleItemData[key];
      
      // if object it will separate
      if (typeof value === 'object' && value !== null && !Array.isArray(value)) {
        for (const nestedKey in value) {
          if (value[nestedKey] !== null && value[nestedKey] !== undefined) {
             formData.append(`${key}.${nestedKey}`, value[nestedKey]);
          }
        }
      } 
      // if normal field
      else {
        if (value !== null && value !== undefined) {
            console.log(`formdata ${value}`);
            formData.append(key, value);
        }
      }
    }

    // all image file
    if (payload.files && payload.files.length > 0) {
      console.log("have file");
      payload.files.forEach((file) => {
        formData.append('files', file);
      });
    } 

    // send form data
    const res = await postSaleItem(formData);

    if (res && res.ok) {
      router.push({ path: "/sale-items/list" });
      alertStore.setModuleAlert('saleItem', 'created');
    } else {
      alertStore.setModuleAlert('saleItem', 'error', 'Failed to add product.');
      try {
        const errorData = await res.json();
        console.error('Backend Error:', errorData);
      } catch (e) {
        console.error('Could not parse error response:', res.statusText);
      }
    }
  } catch (error) {
    console.error("An error occurred during product submission:", error);
    alertStore.setModuleAlert('saleItem', 'error', 'An unexpected error occurred.');
  } finally {
    submitting.value = false;
  }
};
</script>