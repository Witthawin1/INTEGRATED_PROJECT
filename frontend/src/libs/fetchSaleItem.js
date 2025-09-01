const getAuthHeaders = () => {
  const accessToken = localStorage.getItem("access_token");
  if (!accessToken) {
    return {};
  }
  return {
    "Content-Type": "application/json",
    Authorization: `Bearer ${accessToken}`,
  };
};

const getAuthHeadersMultipart = () => {
  const accessToken = localStorage.getItem("access_token");
  if (!accessToken) {
    return {};
  }
  return {
    Authorization: `Bearer ${accessToken}`,
  };
};

async function fetchSaleItems() {
  try {
    const res = await fetch(`${import.meta.env.VITE_APP_URL}/sale-items`);
    const data = await res.json();
    return data;
  } catch (err) {
    throw err;
  }
}

async function fetchSaleItemById(id) {
  try {
    const res = await fetch(`${import.meta.env.VITE_APP_URL_2}/sale-items/${id}`);
    const data = await res.json();

    if (!res.ok) {
      throw new Error(`แก้ไขสินค้าไม่สำเร็จ (HTTP ${res.status})`);
    }

    return data;
  } catch (error) {
    throw error;
  }
}

async function postSaleItem(formData) {
  try {
    const response = await fetch(`${import.meta.env.VITE_APP_URL_2}/sale-items`, {
      method: "POST",
      headers: getAuthHeadersMultipart(),
      body: formData,
    });
    return response;
  } catch (error) {
    throw error;
  }
}


async function editSaleItem(id, formData) {
  try {
    const response = await fetch(
      `${import.meta.env.VITE_APP_URL_2}/sale-items/${id}`,
      {
        method: "PUT",
        headers: getAuthHeadersMultipart(),
        // ลบ 'Content-Type': 'application/json'
        body: formData,
      }
    );

    if (!response.ok) {
      throw new Error(`แก้ไขสินค้าไม่สำเร็จ (HTTP ${response.status})`);
    }

    return response;
  } catch (error) {
    throw error;
  }
}

async function deleteSaleItem(id) {
  try {
    const response = await fetch(
      `${import.meta.env.VITE_APP_URL}/sale-items/${id}`,
      {
        method: "DELETE",
        headers: getAuthHeaders(),
      }
    );
    return response;
  } catch (error) {
    console.log({error});
    return { error };
  }
}


async function fetchSaleItemByCondition(payload) {
  try {
    const params = new URLSearchParams();

    if (payload.filterBrands && payload.filterBrands.length > 0) {
      payload.filterBrands.forEach((brand) => {
        params.append("filterBrands", brand);
      });
    }

    let overallMinPrice = null;
    let overallMaxPrice = null;

    if (payload.filterPrices && payload.filterPrices.length > 0) {
      payload.filterPrices.forEach((priceRange) => {
        const currentMin = priceRange.minPrice;
        const currentMax = priceRange.maxPrice;

        if (currentMin !== null) {
          if (overallMinPrice === null || currentMin < overallMinPrice) {
            overallMinPrice = currentMin;
          }
        }
        if (currentMax !== null) {
          if (overallMaxPrice === null || currentMax > overallMaxPrice) {
            overallMaxPrice = currentMax;
          }
        }
      });
    }

    if (overallMinPrice !== null) {
      params.append("filterPriceLower", overallMinPrice.toString());
    }
    if (overallMaxPrice !== null) {
      params.append("filterPriceUpper", overallMaxPrice.toString());
    }

    if (payload.filterStorages && payload.filterStorages.length > 0) {
      payload.filterStorages.forEach((storage) => {
        params.append("filterStorages", storage.toString());
      });
    }
    if (payload.searchKeyword) {
      params.append("searchKeyword", payload.searchKeyword);
    }

    params.append("page", payload.page);
    params.append("size", payload.size);
    params.append("sortField", payload.sortField);
    params.append("sortDirection", payload.sortDirection);

    const queryString = params.toString(); // สร้าง Query String ที่ถูกต้อง

    const response = await fetch(
      `${import.meta.env.VITE_APP_URL_2}/sale-items?${queryString}`,
      {
        method: "GET",
        headers: {
          "Content-Type": "application/json",
        },
      }
    );

    if (!response.ok) {
      const errorData = await response.json();
      console.error("Backend Error Response:", errorData);
      throw new Error(
        `เกิดข้อผิดพลาดในการดึงข้อมูลสินค้า (HTTP ${response.status}): ${
          errorData.message || "Unknown error"
        }`
      );
    }

    const data = await response.json();
    return data;
  } catch (error) {
    console.error("Error in fetchSaleItemByCondition:", error);
    throw error;
  }
}

export {
  fetchSaleItems,
  fetchSaleItemById,
  postSaleItem,
  editSaleItem,
  deleteSaleItem,
  fetchSaleItemByCondition
};