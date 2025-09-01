<template>
  <div>
    <form
      @submit.prevent="handleSubmit"
      class="flex flex-col md:flex-row gap-12"
    >
      <div class="md:w-1/2 w-full">
        <div
          class="bg-gray-50 rounded-xl border border-gray-200 shadow-sm p-3 transition-all duration-300 hover:shadow-md"
        >
          <img
            :src="mainImagePreview"
            class="w-full rounded-lg object-cover aspect-square mb-4"
          />

          <div class="flex gap-2 overflow-x-auto pb-2">
            <div
              v-for="item in fileList"
              :key="item.order"
              class="w-24 h-24 flex-shrink-0 bg-gray-200 rounded-lg overflow-hidden border-2 cursor-pointer transition-all duration-200"
              :class="{
                'border-blue-500 ring-2 ring-blue-300':
                  mainImagePreview === item.previewUrl,
              }"
              @click="setMainImage(item.previewUrl || item)"
            >
              <img
                :src="item.previewUrl || item"
                class="w-full h-full object-cover"
              />
            </div>
            <label
              v-if="fileList.length !== 4"
              for="file-upload"
              class="w-24 h-24 flex-shrink-0 bg-gray-100 rounded-lg border-2 border-dashed border-gray-300 flex items-center justify-center cursor-pointer text-gray-500 hover:bg-gray-200 transition-colors duration-200"
              :class="{ 'cursor-not-allowed opacity-50': fileList.length >= 4 }"
            >
              <svg
                xmlns="http://www.w3.org/2000/svg"
                class="h-8 w-8"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M12 6v6m0 0v6m0-6h6m-6 0H6"
                />
              </svg>
            </label>
          </div>
        </div>

        <input
          type="file"
          id="file-upload"
          multiple
          accept="image/*"
          @change="handleFileChange"
          class="hidden"
        />
        <label
          for="file-upload"
          class="itbms-upload-button mt-4 inline-flex items-center gap-2 px-6 py-3 bg-blue-600 text-white font-semibold rounded-lg hover:bg-blue-700 transition-colors duration-200 cursor-pointer shadow-md"
        >
          <svg
            xmlns="http://www.w3.org/2000/svg"
            class="h-5 w-5"
            fill="none"
            viewBox="0 0 24 24"
            stroke="currentColor"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-8l-4-4m0 0L8 8m4-4v12"
            />
          </svg>
          Upload Pictures
        </label>
        <p v-if="errors.images" class="itbms-message text-red-500 text-sm mt-2">
          {{ errors.images }}
        </p>

        <div class="mt-4 space-y-2">
          <div
            v-for="(item, index) in fileList"
            :key="item.order"
            :class="`itbms-picture-file${index + 1}`"
            class="flex items-center justify-between bg-white p-3 rounded-lg shadow-sm border border-gray-200"
          >
            <span
              :class="{ 'text-red-700 line-through': item.isDeleted }"
              class="text-gray-700 truncate mr-2"
              >{{ item.fileName }}</span
            >
            <div class="flex items-center gap-2">
              <button
                type="button"
                @click="moveFileUp(item.fileName)"
                :class="`itbms-picture-file${index + 1}-up`"
                :disabled="index === 0"
                class="p-1 rounded-full text-gray-500 hover:bg-gray-100 disabled:opacity-50 disabled:cursor-not-allowed"
              >
                <svg
                  xmlns="http://www.w3.org/2000/svg"
                  class="h-4 w-4"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke="currentColor"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M5 15l7-7 7 7"
                  />
                </svg>
              </button>
              <button
                type="button"
                @click="moveFileDown(item.fileName)"
                :class="`itbms-picture-file${index + 1}-down`"
                :disabled="index === fileList.length - 1"
                class="p-1 rounded-full text-gray-500 hover:bg-gray-100 disabled:opacity-50 disabled:cursor-not-allowed"
              >
                <svg
                  xmlns="http://www.w3.org/2000/svg"
                  class="h-4 w-4"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke="currentColor"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M19 9l-7 7-7-7"
                  />
                </svg>
              </button>
              <button
                type="button"
                @click="removeFile(item.fileName)"
                :class="`itbms-picture-file${index + 1}-clear`"
                class="p-1 rounded-full text-red-500 hover:bg-red-100"
              >
                <svg
                  xmlns="http://www.w3.org/2000/svg"
                  class="h-4 w-4"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke="currentColor"
                >
                  <path
                    stroke-linecap="round"
                    stroke-linejoin="round"
                    stroke-width="2"
                    d="M6 18L18 6M6 6l12 12"
                  />
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>

      <div class="md:w-1/2 w-full text-base itbms-row">
        <slot name="header"></slot>

        <div class="space-y-5">
          <div>
            <div class="flex justify-between mb-1">
              <label class="text-gray-700 font-medium">Brand</label>
              <span class="text-red-500 text-sm font-medium">Required*</span>
            </div>
            <select
              @blur="trim('brandName')"
              v-model="form.brandName"
              class="itbms-brand w-full border border-gray-300 p-3 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all duration-200"
              required
              :ref="(el) => (inputRefs[0] = el)"
              @keydown.enter.prevent="handleEnter(0)"
            >
              <option v-if="formtype !== 'edit'" value="" selected></option>
              <option
                v-for="(brand, index) in brands"
                :key="brand.id || index"
                :value="brand.name"
              >
                {{ brand?.name }}
              </option>
            </select>
            <p
              v-if="errors.brandName"
              class="itbms-message text-red-500 text-sm mt-1"
            >
              {{ errors.brandName }}
            </p>
          </div>

          <div>
            <label class="text-gray-700 font-medium block mb-1"
              >Model <span class="text-red-500">*</span></label
            >
            <input
              @blur="trim('model')"
              v-model="form.model"
              type="text"
              placeholder="Enter model name"
              class="itbms-model w-full border border-gray-300 p-3 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all duration-200"
              maxlength="80"
              :ref="(el) => (inputRefs[1] = el)"
              @keydown.enter.prevent="handleEnter(1)"
            />
            <p
              v-if="errors.model"
              class="itbms-message text-red-500 text-sm mt-1"
            >
              {{ errors.model }}
            </p>
          </div>

          <div class="grid grid-cols-2 gap-5">
            <div>
              <label class="text-gray-700 font-medium block mb-1"
                >Price <span class="text-red-500">*</span></label
              >
              <div class="relative">
                <input
                  @blur="trim('price')"
                  v-model.number="form.price"
                  type="number"
                  placeholder="0"
                  class="itbms-price w-full border border-gray-300 p-3 pl-16 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all duration-200"
                  :ref="(el) => (inputRefs[2] = el)"
                  @keydown.enter.prevent="handleEnter(2)"
                />
                <div
                  class="absolute inset-y-0 left-0 flex items-center px-3 pointer-events-none bg-gray-100 rounded-l-lg border-r border-gray-300 text-gray-700 font-medium"
                >
                  Baht
                </div>
              </div>
              <p
                v-if="errors.price"
                class="itbms-message text-red-500 text-sm mt-1"
              >
                {{ errors.price }}
              </p>
            </div>
            <div>
              <label class="text-gray-600 text-sm block mb-1"
                >Quantity <span class="text-red-500">*</span></label
              >
              <input
                @blur="trim('quantity')"
                v-model="form.quantity"
                type="number"
                placeholder="1"
                class="itbms-quantity w-full border border-gray-300 p-3 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all duration-200"
                :ref="(el) => (inputRefs[8] = el)"
                @keydown.enter.prevent="handleEnter(8)"
              />
              <p
                v-if="errors.quantity"
                class="itbms-message text-red-500 text-sm mt-1"
              >
                {{ errors.quantity }}
              </p>
            </div>
          </div>

          <div>
            <label class="text-gray-700 font-medium block mb-1"
              >Description <span class="text-red-500">*</span></label
            >
            <textarea
              v-model="form.description"
              placeholder="Enter product description"
              class="itbms-description w-full border border-gray-300 p-3 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all duration-200"
              rows="3"
              @blur="trim('description')"
              :ref="(el) => (inputRefs[3] = el)"
              @keydown.enter.prevent="handleEnter(3)"
            ></textarea>
            <p
              v-if="errors.description"
              class="itbms-message text-red-500 text-sm mt-1"
            >
              {{ errors.description }}
            </p>
          </div>

          <div class="mt-8">
            <h3
              class="text-gray-700 font-medium pb-2 border-b border-gray-200 mb-4"
            >
              Additional Information (Optional)
            </h3>
            <div class="grid grid-cols-2 gap-5">
              <div>
                <label class="text-gray-600 text-sm block mb-1">RAM</label>
                <div class="relative">
                  <input
                    @blur="trim('ramGb')"
                    v-model="form.ramGb"
                    type="number"
                    placeholder="0"
                    class="itbms-ramGb w-full border border-gray-300 p-3 pl-12 rounded-lg focus:ring-1 focus:ring-blue-400 focus:border-blue-400 outline-none transition-all duration-200"
                    :ref="(el) => (inputRefs[4] = el)"
                    @keydown.enter.prevent="handleEnter(4)"
                  />
                  <div
                    class="absolute inset-y-0 left-0 flex items-center px-3 pointer-events-none text-gray-500 font-medium"
                  >
                    GB
                  </div>
                </div>
                <p
                  v-if="errors.ramGb"
                  class="itbms-message text-red-500 text-sm mt-1"
                >
                  {{ errors.ramGb }}
                </p>
              </div>
              <div>
                <label class="text-gray-600 text-sm block mb-1"
                  >Screen Size</label
                >
                <div class="relative">
                  <input
                    @blur="trim('screenSizeInch')"
                    v-model="form.screenSizeInch"
                    type="number"
                    step="0.01"
                    placeholder="0.0"
                    class="itbms-screenSizeInch w-full border border-gray-300 p-3 pl-16 rounded-lg focus:ring-1 focus:ring-blue-400 focus:border-blue-400 outline-none transition-all duration-200"
                    :ref="(el) => (inputRefs[5] = el)"
                    @keydown.enter.prevent="handleEnter(5)"
                  />
                  <div
                    class="absolute inset-y-0 left-0 flex items-center px-2 pointer-events-none text-gray-500 font-medium"
                  >
                    inches
                  </div>
                </div>
                <p
                  v-if="errors.screenSizeInch"
                  class="itbms-message text-red-500 text-sm mt-1"
                >
                  {{ errors.screenSizeInch }}
                </p>
              </div>
              <div>
                <label class="text-gray-600 text-sm block mb-1">Storage</label>
                <div class="relative">
                  <input
                    @blur="trim('storageGb')"
                    v-model="form.storageGb"
                    type="number"
                    placeholder="0"
                    class="itbms-storageGb w-full border border-gray-300 p-3 pl-12 rounded-lg focus:ring-1 focus:ring-blue-400 focus:border-blue-400 outline-none transition-all duration-200"
                    :ref="(el) => (inputRefs[6] = el)"
                    @keydown.enter.prevent="handleEnter(6)"
                  />
                  <div
                    class="absolute inset-y-0 left-0 flex items-center px-3 pointer-events-none text-gray-500 font-medium"
                  >
                    GB
                  </div>
                </div>
                <p
                  v-if="errors.storageGb"
                  class="itbms-message text-red-500 text-sm mt-1"
                >
                  {{ errors.storageGb }}
                </p>
              </div>
              <div>
                <label class="text-gray-600 text-sm block mb-1">Color</label>
                <input
                  @blur="trim('color')"
                  v-model="form.color"
                  type="text"
                  placeholder="Enter color"
                  class="itbms-color w-full border border-gray-300 p-3 rounded-lg focus:ring-1 focus:ring-blue-400 focus:border-blue-400 outline-none transition-all duration-200"
                  :ref="(el) => (inputRefs[7] = el)"
                  @keydown.enter.prevent="handleEnter(7)"
                />
                <p
                  v-if="errors.color"
                  class="itbms-message text-red-500 text-sm mt-1"
                >
                  {{ errors.color }}
                </p>
              </div>
            </div>
          </div>

          <div
            class="flex items-center gap-4 pt-6 mt-8 border-t border-gray-200"
          >
            <button
              ref="submitButton"
              type="submit"
              :disabled="!isFormValid || submitting || !isFormModified"
              :class="[
                'itbms-save-button px-6 py-3 rounded-lg font-medium transition-all duration-200',
                isFormValid && !submitting && isFormModified
                  ? 'bg-blue-600 text-white hover:bg-blue-700 shadow-md hover:shadow-lg'
                  : 'bg-gray-100 text-gray-400 border border-gray-300 cursor-not-allowed opacity-50',
              ]"
            >
              Save
            </button>
            <button
              type="button"
              @click="router.back()"
              class="itbms-cancel-button px-6 py-3 bg-white border border-gray-300 text-gray-700 rounded-lg hover:bg-gray-50 hover:text-red-600 hover:border-red-200 transition-all duration-200"
            >
              Cancel
            </button>
          </div>
        </div>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed, nextTick } from "vue";
import { useRouter } from "vue-router";
import { useStateStore } from "../stores/stateStore.js";
import { fetchBrands } from "../libs/fetchBrand.js";
import { fetchFile } from "@/libs/fetchFile.js";
import { useRoute } from "vue-router";
import { useAlertStore } from "@/stores/alertStore.js";

// STORE
const alertStore = useAlertStore()
const stateStore = useStateStore();
const { getImageUrl } = stateStore;

// PROPS
const props = defineProps({
  formtype: String,
  form: Object,
});

// FORM
const form = ref({ ...props.form });
// FILELIST
const fileList = ref([]);

// ORIGIN_DATA - Initialize as null to track when it's properly set
const originData = ref(null);
const isOriginDataInitialized = ref(false);

// ROUTER
const route = useRoute();
const router = useRouter();

// BRANDS
const brands = ref([]);

// Function to create a deep copy for comparison
const createDeepCopy = (obj) => {
  return JSON.parse(JSON.stringify(obj));
};

// Function to initialize origin data
const initializeOriginData = async () => {
  await nextTick(); // Wait for all reactive updates
  
  originData.value = createDeepCopy({
    ...form.value,
    saleItemImages: fileList.value.map(item => ({
      id: item.id,
      fileName: item.fileName,
      order: item.order,
      isNew: item.isNew,
      isDeleted: item.isDeleted,
      previewUrl: item.previewUrl
    }))
  });
  
  isOriginDataInitialized.value = true;
  console.log("Origin data initialized:", originData.value);
};

// Watch form changes to update fileList
watch(
  () => props.form,
  (newForm) => {
    console.log("Props form changed:", newForm);
    form.value = { ...newForm };
  },
  { deep: true }
);

watch(
  fileList,
  (newFileList) => {
    form.value.saleItemImages = [...newFileList];
    console.log("Form updated with new images:", form.value);
  },
  { deep: true }
);

onMounted(async () => {
  const accessToken = localStorage.getItem("access_token");
    if (!accessToken) {
        console.log("No access token found, redirecting to login.");
        alertStore.setModuleAlert("users","notSignIn")
        router.replace({ name: 'Sign In' }); 
        return;
    } 
  try {
    brands.value = await fetchBrands();
    brands.value.sort((a, b) => a.name.localeCompare(b.name));

    if (props.formtype !== "edit") {
      if (brands.value.length > 0 && !form.value.brandId) {
        form.value.brandId = brands.value[0].id;
      }

      if (
        form.value.quantity === undefined ||
        form.value.quantity === null ||
        isNaN(Number(form.value.quantity))
      ) {
        form.value.quantity = 1;
      }

      if (
        form.value.price === undefined ||
        form.value.price === null ||
        isNaN(Number(form.value.price))
      ) {
        form.value.price = 0;
      }
      
      // Initialize origin data for new forms
      await initializeOriginData();
    }
  } catch (err) {
    console.error("Failed to load brands", err);
  }

  if (props.formtype === "edit") {
    // image management
    const files = await fetchFile(route.params.id);
    console.log("Fetched files:", files);

    if (files && files.length > 0) {
      fileList.value = files.map((file, index) => {
        return {
          id: file.id || Math.random(),
          order: file.order,
          fileName: file.name,
          status: file.status,
          imageFile: file,
          isNew: false,
          isDeleted: false,
          previewUrl: URL.createObjectURL(file),
        };
      });

      mainImagePreview.value = fileList.value[0].previewUrl;
    } else {
      fileList.value = [];
      mainImagePreview.value =
        "https://placehold.co/400x400/E5E7EB/A0AEC0?text=No+Picture";
    }
    
    // Initialize origin data for edit forms after files are loaded
    await initializeOriginData();
  }
});

// INPUTREFS
const inputRefs = ref([]);
const submitting = ref(false);

// HANDLE ENTER
const handleEnter = (index) => {
  const nextInput = inputRefs.value[index + 1];
  if (nextInput) nextInput.focus();
};

// SET_MAIN_IMAGE
const mainImagePreview = ref(
  getImageUrl.value ||
    "https://placehold.co/400x400/E5E7EB/A0AEC0?text=No+Picture"
);

const setMainImage = (url) => {
  mainImagePreview.value = url;
};

const handleFileChange = (event) => {
  const files = Array.from(event.target.files);
  const maxFileSize = 2 * 1024 * 1024;
  let sizeExceeded = false;
  let filesToAdd = [];

  files.forEach((file) => {
if (file.size > maxFileSize) {
      sizeExceeded = true;
    } else if (filesToAdd.length < 4 - fileList.value.length) {
      filesToAdd.push(file);
    }
  });

   if (sizeExceeded) {
    errors.images = "The picture file size cannot be larger than 2MB.";
  } else if (fileList.value.length + filesToAdd.length === 0) {
    errors.images = "Please select at least one image.";
  } else if (files.length > filesToAdd.length) {
    errors.images = `Maximum 4 pictures are allowed.`;
  } else {
    errors.images = "";
  }

  if (filesToAdd.length === 0) {
    return;
  }

  filesToAdd.forEach((file) => {
    const id = Math.random();
    fileList.value.push({
      id,
      order: fileList.value.length + 1,
      fileName: file.name,
      imageFile: file,
      isNew: true,
      isDeleted: false,
      previewUrl: URL.createObjectURL(file),
    });

    if (
      mainImagePreview.value.startsWith("https://placehold.co/") ||
      !mainImagePreview.value
    ) {
      mainImagePreview.value = URL.createObjectURL(file);
    }
  });
};

const removeFile = (fileName) => {
  const indexToRemove = fileList.value.findIndex(
    (item) => item.fileName === fileName
  );
  if (indexToRemove !== -1) {
    const removedItem = fileList.value[indexToRemove];

    if (!removedItem.isNew) {
      removedItem.isDeleted = !removedItem.isDeleted;
    } else {
      fileList.value.splice(indexToRemove, 1);
    }

    if (mainImagePreview.value === removedItem.previewUrl) {
      const nextValid = fileList.value.find((f) => !f.isDeleted);
      if (nextValid) {
        mainImagePreview.value = nextValid.previewUrl;
      } else {
        mainImagePreview.value =
          "https://placehold.co/400x400/E5E7EB/A0AEC0?text=No+Picture";
      }
    }
    updateOrders();
  }
};

// UPDATE FILE ORDER
const updateOrders = () => {
  fileList.value.forEach((item, index) => {
    item.order = index + 1;
  });
};

// MOVEFILE
const moveFile = (fromIndex, toIndex) => {
  if (
    fromIndex < 0 ||
    fromIndex >= fileList.value.length ||
    toIndex < 0 ||
    toIndex >= fileList.value.length ||
    fromIndex === toIndex
  ) {
    return;
  }
  const element = fileList.value.splice(fromIndex, 1)[0];
  fileList.value.splice(toIndex, 0, element);
  if (mainImagePreview.value === element.previewUrl) {
    mainImagePreview.value = element.previewUrl;
  }
};

const moveFileUp = (fileName) => {
  const index = fileList.value.findIndex((item) => item.fileName === fileName);
  if (index > 0) {
    moveFile(index, index - 1);
    updateOrders();
  }
};

const moveFileDown = (fileName) => {
  const index = fileList.value.findIndex((item) => item.fileName === fileName);
  if (index !== -1 && index < fileList.value.length - 1) {
    moveFile(index, index + 1);
    updateOrders();
  }
};

// VALIDATE
const errors = reactive({
  brandName: "",
  model: "",
  description: "",
  price: "",
  ramGb: "",
  screenSizeInch: "",
  storageGb: "",
  quantity: "",
  color: "",
  images: "",
});

const validateForm = () => {
  let isValid = true;
  [
    "brandName",
    "model",
    "description",
    "price",
    "ramGb",
    "screenSizeInch",
    "storageGb",
    "quantity",
    "color",
  ].forEach((key) => {
    validateField(key);
    if (errors[key]) isValid = false;
  });
  return isValid;
};

const validateField = (key) => {
  const value = form.value[key];
  switch (key) {
    case "brandName":
      errors.brandName =
        !value || value.trim() === "" ? "Brand must be selected." : "";
      break;
    case "model":
      const trimmedModel = value?.trim() || "";
      errors.model =
        trimmedModel.length === 0 || trimmedModel.length > 60
          ? "Model must be 1-60 characters long."
          : "";
      break;
    case "description":
      const trimmedDescription = value?.trim() || "";
      errors.description =
        trimmedDescription.length === 0 || trimmedDescription.length > 16384
          ? "Description must be 1-16,384 characters long."
          : "";
      break;
    case "price":
      errors.price =
        value === "" || isNaN(Number(value)) || Number(value) < 0
          ? "Price must be non-negative integer."
          : "";
      break;
    case "ramGb":
      errors.ramGb =
        value !== "" &&
        value !== null &&
        value !== undefined &&
        Number(value) <= 0
          ? "RAM size must be positive integer or not specified."
          : "";
      break;
    case "screenSizeInch":
      const isValidDecimal = (val) => {
        if (val === "" || val === null || val === undefined) return true;
        const num = Number(val);
        if (isNaN(num) || num <= 0) return false;
        const decimalPart = val.toString().split(".")[1];
        return !decimalPart || decimalPart.length <= 2;
      };
      errors.screenSizeInch =
        value !== "" && !isValidDecimal(value)
          ? "Screen size must be positive number with at most 2 decimal points or not specified."
          : "";
      break;
    case "storageGb":
      errors.storageGb =
        value !== "" &&
        value !== null &&
        value !== undefined &&
        Number(value) <= 0
          ? "Storage size must be positive integer or not specified."
          : "";
      break;
    case "quantity":
      errors.quantity =
        value !== "" && Number(value) < 0
          ? "Quantity must be non-negative integer."
          : "";
      break;
    case "color":
      const trimmedColor = value?.trim() || "";
      errors.color =
        trimmedColor.length > 40
          ? "Color must be 1-40 characters long or not specified."
          : "";
      break;
  }
};

const trim = (key) => {
  if (typeof form.value[key] === "string") {
    form.value[key] = form.value[key].trim();
  }
  validateField(key);
};

// PAYLOAD
const payload = computed(() => {
  const dtoPayload = {
    model: form.value.model.trim(),
    description: form.value.description.trim(),
    price: Number(form.value.price),
    quantity: Number(form.value.quantity),
    color: form.value.color?.trim() || null,
    ramGb: form.value.ramGb ? Number(form.value.ramGb) : null,
    screenSizeInch: form.value.screenSizeInch
      ? Number(form.value.screenSizeInch)
      : null,
    storageGb: form.value.storageGb ? Number(form.value.storageGb) : null,
    brand: {
      id: form.value.brandId,
      name: form.value.brandName,
    },
  };

  const imageInfos = fileList.value
    .filter((item) => !item.isDeleted)
    .map((item, index) => {
      let status = "ONLINE";
      if (item.isNew) {
        status = "NEW";
      } else if (originData.value?.saleItemImages) {
        const originalImage = originData.value.saleItemImages.find(
          (img) => img.fileName === item.fileName
        );
        if (originalImage && originalImage.order !== item.order) {
          status = "MOVE";
        }
      }
      return {
        order: index + 1,
        fileName: item.fileName,
        status,
        id: item.id,
      };
    });

  const deletedImageInfos = fileList.value
    .filter((item) => !item.isNew && item.isDeleted)
    .map((item) => {
      const originalImage = originData.value?.saleItemImages?.find(
        (img) => img.id === item.id
      );
      return {
        id: item.id,
        fileName: item.fileName || originalImage?.fileName || '',
        order: originalImage?.order || item.order,
        status: "DELETE",
      };
    });

  const filesToUpload = fileList.value
    .filter((item) => item.isNew && !item.isDeleted)
    .map((item) => item.imageFile);

  return {
    saleItem: dtoPayload,
    imageInfos: [...imageInfos, ...deletedImageInfos],
    files: filesToUpload,
  };
});

const isFormValid = computed(() => {
  return (
    form.value.brandName &&
    form.value.model?.trim().length > 0 &&
    form.value.description?.trim().length > 0 &&
    form.value.price >= 0 &&
    form.value.quantity >= 0
  );
});

// FORM MODIFIED - Fixed comparison logic
const isFormModified = computed(() => {
  // If origin data hasn't been initialized yet, don't allow saving
  if (!isOriginDataInitialized.value || !originData.value) {
    return false;
  }

  // Compare form fields (excluding saleItemImages)
  const currentFormData = { ...form.value };
  delete currentFormData.saleItemImages;
  
  const originalFormData = { ...originData.value };
  delete originalFormData.saleItemImages;

  const formFieldsModified = JSON.stringify(currentFormData) !== JSON.stringify(originalFormData);

  // Compare images
  const currentImages = fileList.value.map(item => ({
    id: item.id,
    fileName: item.fileName,
    order: item.order,
    isNew: item.isNew,
    isDeleted: item.isDeleted
  }));

  const originalImages = (originData.value.saleItemImages || []).map(item => ({
    id: item.id,
    fileName: item.fileName,
    order: item.order,
    isNew: item.isNew,
    isDeleted: item.isDeleted
  }));

  const imagesModified = JSON.stringify(currentImages) !== JSON.stringify(originalImages);

  console.log("Form fields modified:", formFieldsModified);
  console.log("Images modified:", imagesModified);
  console.log("Overall modified:", formFieldsModified || imagesModified);

  return formFieldsModified || imagesModified;
});

// EMIT
const emits = defineEmits(["payload"]);

// SUBMIT_FORM
const handleSubmit = () => {
  if (validateForm()) {
    console.log("Submitting payload:", payload.value);
    emits("payload", payload.value);
  }
};
</script>

<style scoped></style>
