package org.example.backend.dtos.saleItemDTO;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class SaleItemImageRequest {
    private Integer order;
    private String fileName;
    private String status;
    private MultipartFile imageFile;
}
