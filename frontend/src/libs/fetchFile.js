const BASE_URL = import.meta.env.VITE_APP_BASE_URL_2;

export const editSaleItem = async (id, payload) => {
    try {
        const formData = new FormData();
        
        formData.append('saleItem', JSON.stringify(payload.saleItem));
        formData.append('imageInfos', JSON.stringify(payload.imageInfos));

        payload.files.forEach((file) => {
            formData.append(`files`, file);
        });

        // ใช้ fetch API แทน axios
        const response = await fetch(`${BASE_URL}/v2/sale-items/${id}`, {
            method: 'PUT',
            body: formData,
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || 'Network response was not ok.');
        }
        
        const data = await response.json();
        return data;

    } catch (error) {
        console.error("Error updating sale item:", error);
        throw error;
    }
};