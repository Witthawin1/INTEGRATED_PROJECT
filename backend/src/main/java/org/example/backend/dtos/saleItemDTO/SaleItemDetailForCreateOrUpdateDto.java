package org.example.backend.dtos.saleItemDTO;

import lombok.Getter;
import lombok.Setter;
import org.example.backend.dtos.brandDTO.BrandBaseDTO;

import java.math.BigDecimal;

@Getter
@Setter
public class SaleItemDetailForCreateOrUpdateDto {
//    private Integer id;
    private String model;
    private BrandBaseDTO brand;
    private String description;
    private Integer price;
    private Integer ramGb;
    private BigDecimal screenSizeInch;
    private Integer storageGb;
    private String color;
    private Integer quantity;
}
