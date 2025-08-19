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
    const files = [];
    try {
        for (let index = 1; index <= 4; index++) {
            const filename = `${id}.${index}`;
            const response = await fetch(`${BASE_URL}/file/${filename}`);
            
            if (!response.ok) {
                // หากไฟล์ไม่พบ ให้หยุดการทำงานของ loop
                console.warn(`File ${filename} not found (${response.status}). Stopping loop.`);
                break;
            }
            
            // ดึงชื่อไฟล์จาก Content-Disposition header
            const contentDisposition = response.headers.get('Content-Disposition');
            let realFilename = null;
            if (contentDisposition) {
                const filenameMatch = contentDisposition.match(/filename="?(.+)"?/);
                if (filenameMatch && filenameMatch.length > 1) {
                    realFilename = filenameMatch[1];
                }
            }

            // อ่านข้อมูลไฟล์ในรูปแบบ Blob
            const fileBlob = await response.blob();
            
            // สร้าง File object ด้วยข้อมูล Blob และชื่อไฟล์ที่ได้มา
            const file = new File([fileBlob], realFilename || filename, { type: fileBlob.type });

            files.push(file);
        }
        return files;
    } catch (error) {
        console.error("An error occurred during file fetch:", error);
        return null;
    }
};
