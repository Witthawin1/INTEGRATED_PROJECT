package org.example.backend.dtos.saleItemDTO;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
public class SaleItemWithImageInfo {
    private SaleItemDetailForCreateOrUpdateDto saleItem;
    private List<SaleItemImageRequest> imageInfos = new ArrayList<>();
}
