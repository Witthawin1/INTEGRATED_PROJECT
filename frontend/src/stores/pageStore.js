import { ref, computed } from "vue";
import { acceptHMRUpdate, defineStore } from "pinia";

export const usePageStore = defineStore("counter", () => {
  const pageNumber = ref(Number(sessionStorage.getItem("pageNumber")) || 0);
  const pageSize = ref(Number(sessionStorage.getItem("pageSize")) || 10);
  const payLoad = ref(
    sessionStorage.getItem("payload")
      ? JSON.parse(sessionStorage.getItem("payload"))
      : null
  );

  const setPageNumber = (pageNum) => {
    pageNumber.value = pageNum;
    sessionStorage.setItem("pageNumber", pageNum);
  };

  const setPageSize = (size) => {
    pageSize.value = size;
    sessionStorage.setItem("pageSize", size);
  };

  const setPayLoad = (payload) => {
    payLoad.value = payload;
    sessionStorage.setItem("payload", JSON.stringify(payload));
  };

  const getPageNumber = () => {
    return Number(pageNumber.value);
  };

  const getPageSize = () => {
    return Number(pageSize.value);
  };

  const getPayLoad = () => {
    return payLoad.value;
  };

  return {
    setPageNumber,
    getPageNumber,
    setPageSize,
    getPageSize,
    setPayLoad,
    getPayLoad,
  };
});

if (import.meta.hot) {
  import.meta.hot.accept(acceptHMRUpdate(usePageStore, import.meta.hot));
}
