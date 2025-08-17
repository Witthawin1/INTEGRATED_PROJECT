<template>
  <div class="flex flex-col min-h-screen bg-gradient-to-br from-indigo-100 via-white to-purple-100 text-black">
    <Header />
    <main class="flex-grow">
      <!-- Add Product Form -->
      <div class="bg-white text-black px-8 py-10 mx-auto max-w-6xl rounded-2xl shadow-lg mt-8 mb-12">
        <!-- Breadcrumb Navigation -->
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
        <SaleItemForm @payload="saveProduct" :form="form"></SaleItemForm>
      </div>
    </main>
    <Footer />
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from "vue";
import { useRouter } from "vue-router";
import Header from "../components/Header.vue";
import Footer from "../components/Footer.vue";
import { postSaleItem } from "../libs/fetchSaleItem.js";
import { fetchBrands } from "../libs/fetchBrand.js";
import { useStateStore } from "../stores/stateStore.js";
import SaleItemForm from "../components/SaleItemForm.vue"
import { useAlertStore } from "../stores/alertStore";

const alertStore = useAlertStore()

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
    const formData = new FormData();
    
    // 1. ตรวจสอบและสร้าง brandPayload
    let brandData = payload.saleItem.brand; // ใช้ payload.saleItem
    if (!brandData || !brandData.name) {
      alertStore.setModuleAlert('saleItem', 'error', 'Brand name is required.');
      return;
    }
    const matched = brands.value.find(b => b.name === brandData.name);
    let brandPayload = matched ? { id: matched.id, name: matched.name } : { name: brandData.name };
    
    // 2. ปรับปรุง saleItem DTO ด้วย brandPayload
    const sendPayload = {
      ...payload.saleItem,
      brand: brandPayload,
    };
    
    // 3. เพิ่ม DTO และ imageInfos ลงใน FormData
    // Note: Backend ควรจะรับ saleItem และ imageInfos เป็น JSON strings
    formData.append('saleItem', JSON.stringify(sendPayload));
    formData.append('imageInfos', JSON.stringify(payload.imageInfos));

    // 4. เพิ่มไฟล์ภาพลงใน FormData
    if (payload.files && payload.files.length > 0) {
      payload.files.forEach((file) => {
        formData.append('files', file);
      });
    } else {
        // กรณีไม่มีไฟล์ในโหมด add
        alertStore.setModuleAlert('saleItem', 'error', 'Please upload at least one image.');
        return;
    }

    submitting.value = true;
    
    // 5. ส่ง FormData ไปยัง postSaleItem
    const res = await postSaleItem(formData);
    
    if (res && res.ok) {
      router.push({ path: "/sale-items/list" });
      alertStore.setModuleAlert('saleItem', 'created');
    } else {
      alertStore.setModuleAlert('saleItem', 'error', 'Failed to add product.');
      const errorData = await res.json();
      console.error('Backend Error:', errorData);
    }
  } catch (error) {
    console.error("An error occurred during product submission:", error);
    alertStore.setModuleAlert('saleItem', 'error', 'An unexpected error occurred.');
  } finally {
    submitting.value = false;
  }
};
</script>