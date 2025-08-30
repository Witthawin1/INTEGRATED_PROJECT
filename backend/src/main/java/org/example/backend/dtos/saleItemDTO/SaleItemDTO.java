package org.example.backend.dtos.saleItemDTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleItemDTO {
    private Integer id;
    private String model;
    private String brandName;
    private Integer price;
    private Integer ramGb;
    private Integer storageGb;
    private String color;
}
