const BASE_URL = import.meta.env.VITE_APP_URL_2;

export const editSaleItem = async (id, payload) => {
    try {
        const formData = new FormData();
        
        formData.append('saleItem', JSON.stringify(payload.saleItem));
        formData.append('imageInfos', JSON.stringify(payload.imageInfos));

        payload.files.forEach((file) => {
            formData.append(`files`, file);
        });

        // ใช้ fetch API แทน axios
        const response = await fetch(`${BASE_URL}/sale-items/${id}`, {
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

export const fetchFile = async (id) => {
    const files = []
    try {
        for (let index = 1; index <= 4; index++) {
            const filename = `${id}.${index}`
            console.log(`${BASE_URL}/file/${filename}`);
            const response = await fetch(`${BASE_URL}/file/${filename}`)
           
            if (!response.ok) {
                console.warn(`File ${filename} not found (${response.status}). Stopping loop.`)
                break
            }
            
            // ถ้า fetch สำเร็จ ให้อ่านไฟล์และเพิ่มลงใน array
            const file = await response.blob()
            files.push(file)
        }
        return files
    } catch (error) {
        return null;
    }
}