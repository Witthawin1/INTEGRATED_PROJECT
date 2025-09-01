<template>
  <div class="bg-gradient-to-br from-indigo-100 via-white to-purple-100 text-black min-h-screen font-[Poppins]">
    <Header />

    <section class="py-12 px-7 text-center">
      <h2
        class="text-5xl font-bold mb-4 text-transparent bg-clip-text bg-gradient-to-r from-purple-600 to-indigo-600 drop-shadow-sm">
        List of all mobile phones
      </h2>
      <p class="text-gray-700 text-lg max-w-2xl mx-auto drop-shadow-sm">
        View all products available in the system in gallery format.
      </p>
    </section>

    <Alert v-if="added" :message="'The sale item has been successfully added.'" :state="'success'" />
    <Alert v-if="deleted" :message="'The sale item has been deleted.'" :state="'success'" />
    <Alert v-if="register" :message="'The user account has been successfully registered.'" :state="'success'" />
    <Alert v-if="activate" :message="'Your account has been successfully activated.'" :state="'success'" />
    <Alert v-if="failActivate" :message="'Your account has been failed activated.'" :state="'error'" />
    <Alert v-if="login" :message="'You have successfully signed in.'" :state="'success'" />

    <div class="max-w-7xl mx-auto px-6 mb-12">
      <div
        class="bg-white/80 backdrop-blur-2xl rounded-3xl p-8 shadow-2xl border border-white/30 ring-1 ring-gray-200/20 hover:shadow-3xl transition-all duration-700">
        <div class="flex flex-col lg:flex-row justify-between items-center gap-8">
          <div class="flex items-center gap-6 w-full lg:w-auto flex-wrap filter-container">
            <router-link to="/sale-items/add"
              class="itbms-sale-item-add group bg-gradient-to-r from-blue-600 via-blue-700 to-purple-700 text-white px-6 py-3 rounded-2xl hover:from-blue-700 hover:via-purple-700 hover:to-purple-800 transition-all duration-500 shadow-xl hover:shadow-2xl transform hover:-translate-y-1 hover:scale-105 flex items-center gap-3 whitespace-nowrap font-semibold text-base relative overflow-hidden">
              <div
                class="absolute inset-0 bg-gradient-to-r from-white/0 via-white/20 to-white/0 transform -skew-x-12 -translate-x-full group-hover:translate-x-full transition-transform duration-1000">
              </div>
              <svg class="w-5 h-5 relative z-10" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6">
                </path>
              </svg>
              <span class="relative z-10">Add Sale Item</span>
            </router-link>

            <div class="flex flex-col sm:flex-row sm:items-center gap-3 w-full">
              <div class="relative w-full sm:w-72">
                <div
                  @click="toggleBrandDropdown" class="w-full min-h-[48px] flex items-center justify-between px-4 py-2 text-base bg-white/90 backdrop-blur-sm border-2 border-gray-200 rounded-2xl shadow-md hover:shadow-lg cursor-pointer text-gray-700 transition-all">
                  <div @click="toggleBrandDropdown"
                    class="itbms-brand-filter flex flex-wrap items-center gap-1 overflow-hidden">
                    <span v-if="selectedBrands.length === 0" class="text-gray-400" @click="toggleBrandDropdown">Filter by brand(s)</span>
                    <span v-for="brand in selectedBrands" :key="brand"
                      class="itbms-brand-item bg-purple-100 text-purple-700 text-sm px-2 py-1 rounded-lg flex items-center gap-1">
                      {{ brand }}
                      <button @click.stop="removeBrand(brand)"
                        class="itbms-brand-item-clear text-purple-500 hover:text-red-600">
                        ✕
                      </button>
                    </span>
                  </div>
                  <button @click="toggleBrandDropdown" class="itbms-brand-filter-button">
                    <svg xmlns="http://www.w3.org/2000/svg" class="w-5 h-5 text-gray-700" fill="currentColor"
                      viewBox="0 0 24 24">
                      <path d="M19 9l-7 7-7-7" />
                    </svg>
                  </button>
                </div>

                <div v-if="showBrandDropdown" @click.stop
                  class="absolute z-50 mt-2 w-full bg-white border border-gray-200 rounded-2xl shadow-lg max-h-60 overflow-y-auto">
                  <label v-for="(brand, index) in sortedBrands" :key="index"
                    class="itbms-filter-item flex items-center px-4 py-2 text-sm cursor-pointer hover:bg-purple-50">
                    <input type="checkbox" :value="brand.name" v-model="selectedBrands"
                      class="mr-2 rounded text-purple-600 focus:ring-purple-500" />
                    {{ brand.name }}
                  </label>
                </div>
              </div>

              <div class="relative w-full sm:w-72">
                <div
                  @click="togglePriceDropdown" class="w-full min-h-[48px] flex items-center justify-between px-4 py-2 text-base bg-white/90 backdrop-blur-sm border-2 border-gray-200 rounded-2xl shadow-md hover:shadow-lg cursor-pointer text-gray-700 transition-all">
                  <div @click="togglePriceDropdown"
                    class="itbms-price-filter flex flex-wrap items-center gap-1 overflow-hidden">
                    <span v-if="selectedPriceRanges.length === 0 && !customPrice.min && !customPrice.max"
                      @click="togglePriceDropdown" class="text-gray-400">Price Range</span>
                    <span v-for="price in selectedPriceRanges" :key="price.label"
                      class="itbms-price-item bg-purple-100 text-purple-700 text-sm px-2 py-1 rounded-lg flex items-center gap-1">
                      {{ price.label }}
                      <button @click.stop="removePrice(price)"
                        class="itbms-price-item-clear text-purple-500 hover:text-red-600">
                        ✕
                      </button>
                    </span>
                    <span v-if="customPrice.min || customPrice.max"
                      class="itbms-price-item bg-purple-100 text-purple-700 text-sm px-2 py-1 rounded-lg flex items-center gap-1">
                      {{ customPriceLabel }}
                      <button @click.stop="clearCustomPrice"
                        class="itbms-price-item-clear text-purple-500 hover:text-red-600">
                        ✕
                      </button>
                    </span>
                  </div>
                  <button @click="togglePriceDropdown" class="itbms-price-filter-button">
                    <svg xmlns="http://www.w3.org/2000/svg" class="w-5 h-5 text-gray-700" fill="currentColor"
                      viewBox="0 0 24 24">
                      <path d="M19 9l-7 7-7-7" />
                    </svg>
                  </button>
                </div>

                <div v-if="showPriceDropdown" @click.stop
                  class="absolute z-50 mt-2 w-full bg-white border border-gray-200 rounded-2xl shadow-lg max-h-60 overflow-y-auto">
                  <label v-for="(price, index) in priceOptions" :key="index"
                    class="itbms-price-item flex items-center px-4 py-2 text-sm cursor-pointer hover:bg-purple-50">
                    <input type="checkbox" :value="price" v-model="selectedPriceRanges"
                      class="mr-2 rounded text-purple-600 focus:ring-purple-500" />
                    {{ price.label }}
                  </label>
                  <div class="px-4 py-2 border-t border-gray-200">
                    <p class="text-sm font-semibold mb-2">Custom Price</p>
                    <div class="flex items-center gap-2">
                      <input type="number" v-model.number="customPrice.min" @input="handleCustomPriceChange"
                        placeholder="Min Price"
                        class="itbms-price-item-min w-1/2 p-2 text-sm border rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-500" />
                      <span class="text-gray-500">-</span>
                      <input type="number" v-model.number="customPrice.max" @input="handleCustomPriceChange"
                        placeholder="Max Price"
                        class="itbms-price-item-max w-1/2 p-2 text-sm border rounded-lg focus:outline-none focus:ring-2 focus:ring-purple-500" />
                    </div>
                  </div>
                </div>
              </div>

              <div class="relative w-full sm:w-72">
                <div
                  @click="toggleStorageDropdown" class="w-full min-h-[48px] flex items-center justify-between px-4 py-2 text-base bg-white/90 backdrop-blur-sm border-2 border-gray-200 rounded-2xl shadow-md hover:shadow-lg cursor-pointer text-gray-700 transition-all">
                  <div 
                    class="itbms-storage-size-filter flex flex-wrap items-center gap-1 overflow-hidden">
                    <span v-if="selectedStorages.length === 0" class="text-gray-400" >Storage Size</span>
                    <span v-for="(displayLabel, index) in displayedStorages" :key="selectedStorages[index]"
                      class="itbms-storage-size-item bg-purple-100 text-purple-700 text-sm px-2 py-1 rounded-lg flex items-center gap-1">
                      {{ displayLabel }}
                      <button @click.stop="removeStorage(selectedStorages[index])"
                        class="itbms-storage-size-item-clear text-purple-500 hover:text-red-600">
                        ✕
                      </button>
                    </span>
                  </div>
                  <button @click="toggleStorageDropdown" class="itbms-storage-size-filter-button">
                    <svg xmlns="http://www.w3.org/2000/svg" class="w-5 h-5 text-gray-700" fill="currentColor"
                      viewBox="0 0 24 24">
                      <path d="M19 9l-7 7-7-7" />
                    </svg>
                  </button>
                </div>

                <div v-if="showStorageDropdown" @click.stop
                  class="absolute z-50 mt-2 w-full bg-white border border-gray-200 rounded-2xl shadow-lg max-h-60 overflow-y-auto">
                  <label v-for="(storage, index) in storageOptions" :key="index"
                    class="itbms-storage-size-item flex items-center px-4 py-2 text-sm cursor-pointer hover:bg-purple-50">
                    <input type="checkbox" :value="storage.value" v-model="selectedStorages"
                      class="mr-2 rounded text-purple-600 focus:ring-purple-500" />
                    {{ storage.label }}
                  </label>
                </div>
              </div>
            </div>

            <button @click="clearAllFilters"
              class="itbms-brand-filter-clear px-4 py-2 text-sm font-medium bg-purple-50 text-purple-700 border border-purple-200 rounded-xl hover:bg-red-500 hover:text-white transition-all">
              Clear All
            </button>
          </div>

          <div
            class="flex gap-2 w-full lg:w-auto bg-gradient-to-r from-gray-100 to-gray-200 p-2 rounded-2xl shadow-inner">
            <button disabled
              class="flex-1 lg:flex-none px-6 py-3 rounded-xl bg-purple-600 text-white shadow-md flex items-center justify-center gap-2 text-base font-semibold bg-gradient-to-r from-blue-600 to-purple-600">
              <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z">
                </path>
              </svg>
              Gallery
            </button>
            <button @click="goToList"
              class="flex-1 lg:flex-none px-6 py-3 rounded-xl transition-all duration-300 flex items-center justify-center gap-2 bg-white text-black hover:bg-gray-600 font-semibold text-base">
              <span class="font-mono">≡</span>
              List
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="saleItems.length === 0" class="text-center py-32">
      <div class="itbms-row max-w-lg mx-auto">
        <div class="relative mb-8">
          <div
            class="w-32 h-32 mx-auto bg-gradient-to-br from-blue-100 to-purple-100 rounded-full flex items-center justify-center shadow-2xl">
            <svg class="w-16 h-16 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2 2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4">
              </path>
            </svg>
          </div>
          <div
            class="absolute -top-2 -right-2 w-8 h-8 bg-yellow-400 rounded-full flex items-center justify-center animate-bounce">
            <span class="text-lg">✨</span>
          </div>
        </div>
        <h3 class="itbms-message text-4xl font-bold mb-4 text-gray-700">
          no sale item
        </h3>
        <p class="text-gray-500 text-xl mb-8">
          Start building your inventory by adding your first mobile device
        </p>
        <router-link to="/sale-items/add"
          class="inline-flex items-center gap-3 bg-gradient-to-r from-blue-600 to-purple-600 text-white px-8 py-4 rounded-2xl font-semibold text-lg hover:from-blue-700 hover:to-purple-700 transition-all duration-300 shadow-xl hover:shadow-2xl transform hover:-translate-y-1">
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6v6m0 0v6m0-6h6m-6 0H6"></path>
          </svg>
          Add Your First Item
        </router-link>
      </div>
    </div>

    <main class="max-w-6xl mx-auto px-1 pb-8 flex flex-col gap-4">
      <div v-if="saleItems.length !== 0" class="flex justify-end gap-3 mt-4">
        <button @click="sortOrder = 'default'" class="itbms-brand-none" :class="[
          'p-2 rounded-lg',
          sortOrder === 'default'
            ? 'bg-purple-600 text-white'
            : 'bg-gray-100 text-gray-700',
        ]">
          <svg xmlns="http://www.w3.org/2000/svg" class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16" />
          </svg>
        </button>
        <button @click="sortOrder = 'asc'" :class="[
          'p-2 rounded-lg',
          sortOrder === 'asc'
            ? 'bg-purple-600 text-white'
            : 'bg-gray-100 text-gray-700',
        ]" class="itbms-brand-asc">
          <img src="@/assets/icons/view-sort-ascending-svgrepo-com.svg" alt="Sort Ascending" class="w-5 h-5" />
        </button>
        <button @click="sortOrder = 'desc'" :class="[
          'p-2 rounded-lg',
          sortOrder === 'desc'
            ? 'bg-purple-600 text-white'
            : 'bg-gray-100 text-gray-700',
        ]" class="itbms-brand-desc">
          <img src="@/assets/icons/view-sort-descending-svgrepo-com.svg" alt="Sort Descending" class="w-5 h-5" />
        </button>
      </div>
    </main>

    <main
      class="max-w-7xl mx-auto grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-6 px-6 pb-16">
      <div v-for="(product, index) in saleItems" :key="product.id"
        class="bg-white p-4 rounded-2xl hover:bg-purple-50 transition-all duration-300">
        <ProductCard class="itbms-row" :product="product" :imageUrl="imageArray[index % imageArray.length]?.url" />
      </div>
    </main>

    <div class="max-w-7xl mx-auto px-6 pb-12">
      <PageBar :currentPage="currentPage" :totalPages="pageResponse.totalPages" :pageSize="Number(pageSize)"
        @update:currentPage="(val) => (currentPage = val)" @update:pageSize="(val) => (pageSize = val)"
        @clickButton="clickbutton = !clickbutton" @goLastPage="goToLastPage" />
    </div>

    <Footer />
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch,onUnmounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import Alert from "../components/Alert.vue";
import Footer from "../components/Footer.vue";
import Header from "../components/Header.vue";
import ProductCard from "../components/ProductCard.vue";
import images from "../data/image.json";
import { fetchBrands } from "../libs/fetchBrand";
import { fetchSaleItemByCondition } from "../libs/fetchSaleItem";
import PageBar from "../components/PageBar.vue";
import { usePageStore } from "../stores/pageStore.js";
import { useAlertStore } from "../stores/alertStore";

// STORE (page , alert)
const pageStore = usePageStore();
const alertStore = useAlertStore();

// loop image
const imageArray = images;

// PAGE HANDLER
const currentPage = ref(0);
const pageSize = ref(Number(sessionStorage.getItem("pageSize")) || 10);
const pageResponse = ref({ totalPages: 0 });

// ROUTER
const router = useRouter();
const route = useRoute();

// go to list
function goToList() {
  router.push("/sale-items/list");
}

const goToLastPage = async () => {
  await fetchData();
  currentPage.value = pageResponse.value.totalPages - 1;
  await fetchData();
};

// alert handler
const added = computed(() => alertStore.getModuleAlert('saleItem') === "created");
const deleted = computed(() => alertStore.getModuleAlert('saleItem') === "deleted");
const register = computed(() => alertStore.getModuleAlert('users') === "register");
const activate = computed(() => alertStore.getModuleAlert('users') === "activate");
const failActivate = computed(() => alertStore.getModuleAlert('users') === "fail-activate");
const login = computed(() => alertStore.getModuleAlert('users') === "login");
const saleItems = ref([]);
// all brands
const brands = ref([]);
// searchKeyword state
const searchKeyword = ref('');

// ONMOUNTED data on component mount
onMounted(async () => {
  try {
    brands.value = await fetchBrands();

    const savedBrands = sessionStorage.getItem("selectedBrands");
    if (savedBrands) {
      selectedBrands.value = JSON.parse(savedBrands);
    }

    const savedPrices = sessionStorage.getItem("selectedPriceRanges");
    if (savedPrices) {
      selectedPriceRanges.value = JSON.parse(savedPrices);
    }

    const savedCustomPrice = sessionStorage.getItem("customPrice");
    if (savedCustomPrice) {
      customPrice.value = JSON.parse(savedCustomPrice);
    }

    const savedStorages = sessionStorage.getItem("selectedStorages");
    if (savedStorages) {
      selectedStorages.value = JSON.parse(savedStorages);
    }

    const savedSearchKeyword = sessionStorage.getItem("searchKeyword");
    if (savedSearchKeyword) {
      searchKeyword.value = savedSearchKeyword;
    }

    currentPage.value = pageStore.getPageNumber() || 0;
    await fetchData();

    window.addEventListener("searchUpdated", () => {
      const latestKeyword = sessionStorage.getItem("searchKeyword") || '';
      searchKeyword.value = latestKeyword;
      currentPage.value = 0;
      fetchData(true);
    });

    document.addEventListener('click', closeAllDropdowns);
    setTimeout(() => {
      alertStore.setModuleAlert('users',null)
    },4000)
  } catch (error) {
    console.error("Error in onMounted:", error);
  }
});

onUnmounted(() => {
  // ลบ Event Listener เมื่อ Component ถูกทำลาย
  document.removeEventListener('click', closeAllDropdowns);
});

// SORT HANDLER
const sortedBrands = computed(() => {
  return [...brands.value].sort((a, b) => a.name.localeCompare(b.name));
});

const sortOrder = ref(sessionStorage.getItem("sortOrder") || "default");

const sortDirection = computed(() => {
  if (sortOrder.value === "asc") return "ASC";
  if (sortOrder.value === "desc") return "DESC";
  return "default";
});

// custom price
const customPriceLabel = computed(() => {
  let label = "";
  if (customPrice.value.min && customPrice.value.max) {
    label = `${customPrice.value.min} - ${customPrice.value.max} Baht`;
  } else if (customPrice.value.min) {
    label = `Min: ${customPrice.value.min} Baht`;
  } else if (customPrice.value.max) {
    label = `Max: ${customPrice.value.max} Baht`;
  }
  return label;
});

// display storage
const displayedStorages = computed(() => {
  return selectedStorages.value.map(selectedValue => {
    const option = storageOptions.value.find(opt => opt.value === selectedValue);
    return option ? option.label : selectedValue;
  });
});

// ⭐ FETCH current data พร้อมส่ง searchKeyword ไปด้วย
const fetchData = async (resetPage = false) => {
  if (isLoading.value) return;

  try {
    isLoading.value = true;

    if (resetPage) {
      currentPage.value = 0;
    }

    const priceRangesPayload = selectedPriceRanges.value.map(range => ({
      minPrice: range.min,
      maxPrice: range.max,
    }));

    if (customPrice.value.min || customPrice.value.max) {
      priceRangesPayload.push({
        minPrice: customPrice.value.min,
        maxPrice: customPrice.value.max,
      });
    }

    const payload = {
      filterBrands: selectedBrands.value,
      filterPrices: priceRangesPayload,
      filterStorages: selectedStorages.value,
      searchKeyword: searchKeyword.value, // ⭐ เพิ่ม searchKeyword ใน payload
      page: currentPage.value || 0,
      size: pageSize.value || 10,
      sortField: sortDirection.value === "default" ? "createdOn" : "brand.name",
      sortDirection: sortDirection.value,
    };

    pageStore.setPayLoad(JSON.stringify(payload));

    const response = await fetchSaleItemByCondition(payload);

    if (response.totalPages > 0 && currentPage.value > response.totalPages) {
      currentPage.value = response.totalPages;
      const correctedPayload = { ...payload, page: currentPage.value };
      const correctedResponse = await fetchSaleItemByCondition(correctedPayload);
      saleItems.value = correctedResponse.content || [];
      pageResponse.value.totalPages = correctedResponse.totalPages || 0;
    }

    if (response.content.length <= 0 && currentPage.value > pageResponse.value.totalPages - 1) {
      currentPage.value = pageStore.setPageNumber(pageStore.getPageNumber() - 1);
      currentPage.value = pageStore.getPageNumber();
    } else {
      saleItems.value = response.content || [];
      pageResponse.value.totalPages = response.totalPages || 0;
    }

    pageStore.setPageNumber(currentPage.value);
  } catch (error) {
    console.error("Error fetching data:", error);
    saleItems.value = [];
    pageResponse.value.totalPages = 0;
  } finally {
    isLoading.value = false;
  }
};

// FILTER EVENT HANDLER
const selectedBrands = ref([]);
const showBrandDropdown = ref(false);
function toggleBrandDropdown() { showBrandDropdown.value = !showBrandDropdown.value; }
function clearAllBrands() { selectedBrands.value = []; }
function removeBrand(brand) { selectedBrands.value = selectedBrands.value.filter((b) => b !== brand); }

const selectedPriceRanges = ref([]);
const showPriceDropdown = ref(false);
const customPrice = ref({ min: null, max: null });
function togglePriceDropdown() { showPriceDropdown.value = !showPriceDropdown.value; }
const priceOptions = ref([
  { label: "0 - 5,000 Baht", min: 0, max: 5000 },
  { label: "5,001 - 10,000 Baht", min: 5001, max: 10000 },
  { label: "10,001 - 20,000 Baht", min: 10001, max: 20000 },
  { label: "20,001 - 30,000 Baht", min: 20001, max: 30000 },
  { label: "30,001 - 40,000 Baht", min: 30001, max: 40000 },
  { label: "40,001 - 50,000 Baht", min: 40001, max: 50000 },
]);
function clearAllPrices() { selectedPriceRanges.value = []; clearCustomPrice(); }
function clearCustomPrice() { customPrice.value = { min: null, max: null }; }
function handleCustomPriceChange() { selectedPriceRanges.value = []; }
function removePrice(price) { selectedPriceRanges.value = selectedPriceRanges.value.filter((p) => p !== price); }

const selectedStorages = ref([]);
const showStorageDropdown = ref(false);
function toggleStorageDropdown() { showStorageDropdown.value = !showStorageDropdown.value; }
const storageOptions = ref([
  { label: "Not Specified", value: -1 },
  { label: "64Gb", value: 64 },
  { label: "128Gb", value: 128 },
  { label: "256Gb", value: 256 },
  { label: "512Gb", value: 512 },
  { label: "1Tb", value: 1024 },
]);
function clearAllStorages() { selectedStorages.value = []; }
function removeStorage(storage) { selectedStorages.value = selectedStorages.value.filter((s) => s !== storage); }

// ⭐ ล้างค่าทั้งหมดรวมถึง searchKeyword
function clearAllFilters() {
  clearAllBrands();
  clearAllPrices();
  clearAllStorages();
  searchKeyword.value = ''; // ⭐ ล้างค่า searchKeyword
}

// WATCH FILTER to fetch new data
watch([selectedBrands, selectedPriceRanges, selectedStorages, customPrice, sortOrder, pageSize], () => {
  fetchData(true);
}, { deep: true });

// WATCH PAGE change for fetch new Data
watch(currentPage, () => {
  if (currentPage.value >= 0) {
    fetchData();
  }
});

const clickbutton = ref(false);
const isLoading = ref(false);
watch(clickbutton, () => {
  fetchData();
});

// SAVE TO SESSION STORAGE
watch(pageSize, (newVal) => { sessionStorage.setItem("pageSize", newVal.toString()); });
watch(sortOrder, (newVal) => { sessionStorage.setItem("sortOrder", newVal); });
watch(selectedBrands, (newVal) => { sessionStorage.setItem("selectedBrands", JSON.stringify(newVal)); });
watch(selectedPriceRanges, (newVal) => { sessionStorage.setItem("selectedPriceRanges", JSON.stringify(newVal)); });
watch(selectedStorages, (newVal) => { sessionStorage.setItem("selectedStorages", JSON.stringify(newVal)); });
watch(customPrice, (newVal) => { sessionStorage.setItem("customPrice", JSON.stringify(newVal)); }, { deep: true });

// ⭐ เพิ่ม watch เพื่อตรวจจับการเปลี่ยนแปลงของ URL query
// watch(() => route.query.searchKeyword, (newKeyword) => {
//   // เมื่อค่า searchKeyword ใน URL เปลี่ยนแปลง
//   searchKeyword.value = newKeyword || '';
//   currentPage.value = 0; // รีเซ็ตหน้าเป็นหน้าแรก
//   fetchData(); // เรียก fetchData ใหม่
// }, { immediate: true });


function closeAllDropdowns(event) {
  // ตรวจสอบว่าคลิกที่ Element ที่ไม่ใช่ dropdown หรือปุ่ม filter
  const isClickInsideFilter = event.target.closest('.filter-container');
  if (!isClickInsideFilter) {
    showBrandDropdown.value = false;
    showPriceDropdown.value = false;
    showStorageDropdown.value = false;
  }
}
</script>