<template>
  <div class="bg-gradient-to-br from-indigo-100 via-white to-purple-100 min-h-screen flex-col">
    <Header />
    <main class="flex-grow">
      <div v-if="product"
        class="bg-white text-gray-800 px-8 py-12 mx-auto max-w-5xl rounded-3xl shadow-2xl mt-10 space-y-8">
        <nav class="flex items-center space-x-2 text-sm text-gray-500">
          <router-link to="/sale-items" class="itbms-home-button font-medium text-blue-600 hover:underline">
            Home
          </router-link>
          <span>›</span>
          <router-link :to="`/sale-items/${route.params.id}`" class="itbms-back-button font-semibold text-gray-900">
            {{ form.brandName }} {{ form.model }} {{ form.ramGb }}GB/
            {{ form.storageGb }}GB {{ form.color }}
          </router-link>
        </nav>

        <div class="flex flex-col lg:flex-row gap-12">
          <!-- <SaleItemForm @payload="saveProduct" :formtype="'edit'" :form="form">
          </SaleItemForm> -->
          <SaleItemEditForm @payload="saveProduct"></SaleItemEditForm>
        </div>
      </div>

      <div v-else class="text-center text-red-500 py-16 text-lg">
        Product not found.
      </div>

      <transition name="fade">
        <div v-if="showErrorModal" class="fixed inset-0 bg-black bg-opacity-50 z-50 flex items-center justify-center">
          <div class="bg-white p-6 rounded-2xl shadow-lg max-w-sm text-center">
            <h2 class="text-xl font-bold text-red-600 mb-2">Item Not Found</h2>
            <p class="mb-4 text-gray-700">The requested sale item does not exist.</p>
            <p class="text-sm text-gray-500 mb-6">Redirecting in {{ secondsLeft }} seconds...</p>
            <button @click="goSaleItemList"
              class="px-6 py-2 rounded-xl bg-yellow-500 text-white font-medium hover:bg-yellow-600 transition">OK</button>
          </div>
        </div>
      </transition>
    </main>

    <Footer />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { fetchSaleItemById, editSaleItem } from "../libs/fetchSaleItem.js";
import { fetchBrands } from '../libs/fetchBrand.js'
import Modal from "../components/Modal.vue";
import Header from "../components/Header.vue";
import Footer from "../components/Footer.vue";
import { useStateStore } from "../stores/stateStore.js";
import SaleItemForm from '../components/SaleItemForm.vue'
import SaleItemEditForm from "@/components/SaleItemEditForm.vue";
import { useAlertStore } from "../stores/alertStore";

const alertStore = useAlertStore()
// router
const route = useRoute();
const router = useRouter();

// go sale item list
const goSaleItemList = () => {
  clearTimeout(timeoutRef); clearInterval(countdownInterval);
  router.push("/sale-items");
};

// error id not found modal
const showErrorModal = ref(false);
const secondsLeft = ref(3);
let timeoutRef = null;
let countdownInterval = null;

// SALEITEMS data
const product = ref(null);
// BRANDS
const brands = ref([]);

// FORM to send at saleitemform
const form = reactive({
  brandId: "",
  brandName: "",
  model: "",
  price: 0,
  description: "",
  ramGb: 0,
  screenSizeInch: 0,
  storageGb: 0,
  color: "",
  quantity: null,
  images: [],
});

// ONMOUNTED
onMounted(async () => {
  try {
    // 1. fetch sale item
    const data = await fetchSaleItemById(route.params.id);
    product.value = data;

Object.assign(form, {
  brandName: data.brandName,
  model: data.model,
  price: data.price,
  description: data.description,
  ramGb: data.ramGb,
  screenSizeInch: data.screenSizeInch,
  storageGb: data.storageGb,
  color: data.color,
  quantity: data.quantity,
  images: data.images || []
});

  // fetch brand list
  const bList = await fetchBrands(); 
    brands.value = bList.sort((a, b) => a.name.localeCompare(b.name));

    // map brandName -> brandId
    const matchedBrand = brands.value.find(b => b.name === data.brandName);
    form.brandId = matchedBrand ? matchedBrand.id : null;


  } catch (err) {
    showErrorModal.value = true;
    timeoutRef = setTimeout(() => router.push("/sale-items"), 3000);
    countdownInterval = setInterval(() => {
      if (secondsLeft.value > 0) secondsLeft.value--;
    }, 1000);
  }
});

// SAVE SALEITEM
// PAYLOAD get back from saleItemForm
const saveProduct = async (payload) => {
  const formData = new FormData();

  for (const key in payload.saleItem) {
    if (!Object.prototype.hasOwnProperty.call(payload.saleItem, key)) continue;
    if (key === "brand") continue; // skip nested brand object, handle separately
    if (payload.saleItem[key] !== null && payload.saleItem[key] !== undefined) {
      formData.append(`saleItem.${key}`, payload.saleItem[key]);
    }
  }

  // --- brand handling ---
  let brandIdToSend = null;

  if (payload.saleItem.brand?.id && payload.saleItem.brand.id !== "") {
    brandIdToSend = payload.saleItem.brand.id;
  } else if (payload.saleItem.brand?.name) {
    const matched = brands.value.find(b => b.name === payload.saleItem.brand.name);
    if (matched) {
      brandIdToSend = matched.id;
    }
  } else if (payload.saleItem.brandId) {
    brandIdToSend = payload.saleItem.brandId;
  }

  if (brandIdToSend) {
    formData.append("saleItem.brand.id", String(brandIdToSend));
  } else {
    console.warn("⚠️ No brand id found to send");
  }

  let fileCounter = 0;
  console.log(payload.imageInfos);
  
  payload.imageInfos.forEach((info, index) => {
    formData.append(`imageInfos[${index}].order`, info.order);
    formData.append(`imageInfos[${index}].fileName`, info.fileName);
    formData.append(`imageInfos[${index}].status`, info.status);

    if (info.status === "NEW") {
      if (payload.files[fileCounter]) {
        formData.append(
          `imageInfos[${index}].imageFile`,
          payload.files[fileCounter]
        );
        fileCounter++;
      }
    }
    // 👉 For MOVE/DELETE no file is appended
  });

  console.log(Object.fromEntries(formData.entries()));
  
  // send req
  await editSaleItem(route.params.id, formData);

  alertStore.setModuleAlert("saleItem", "updated");
  router.push({ path: `/sale-items/${route.params.id}` });
};


// WATCH for error modal to start countdown
watch(showErrorModal, (v) => {
  if (v) {
    countdownInterval = setInterval(() => {
      if (secondsLeft.value > 0) {
        secondsLeft.value--;
      }
    }, 1000);
  }
});

</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>