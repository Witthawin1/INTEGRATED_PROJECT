package org.example.backend.controllers;

import org.example.backend.dtos.*;
import org.example.backend.entities.SaleItemBase;
import org.example.backend.exceptions.StorageException;
import org.example.backend.services.BrandBaseService;
import org.example.backend.services.FileSystemStorageService;
import org.example.backend.services.SaleItemService;
import org.example.backend.utils.ListMapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/itb-mshop")
@CrossOrigin(origins = {
        "http://localhost:5173"
})

public class SaleItemController {
    @Autowired
    private SaleItemService saleItemService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private ListMapper listMapper;
    @Autowired
    private BrandBaseService brandBaseService;

    @Autowired
    private FileSystemStorageService fileSystemStorageService;

    @GetMapping("/v1/sale-items")
    public ResponseEntity<List<SaleItemDTO>> getSalesItems() {
        List<SaleItemBase> items = saleItemService.getAllByCreateTime();
        List<SaleItemDTO> dto = listMapper.mapList(items, SaleItemDTO.class, modelMapper);

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/v2/sale-items")
    public ResponseEntity<PageResponseDTO> getSalesItemsWithPage(@ModelAttribute PageRequestDTO request) {
        Page<SaleItemBase> saleItems = saleItemService.getByFilters(
                request.getFilterBrands(),
                request.getFilterStorages(),
                request.getFilterPriceLower(),
                request.getFilterPriceUpper(),
                request.getPage(),
                request.getSize(),
                request.getSortField(),
                request.getSortDirection()
        );

        List<SaleItemDetailDTO> contentDTOs = saleItems.getContent()
                .stream()
                .map(item -> modelMapper.map(item, SaleItemDetailDTO.class))
                .collect(Collectors.toList());

        PageResponseDTO pageResponseDTO = new PageResponseDTO();
        pageResponseDTO.setContent(contentDTOs);
        pageResponseDTO.setPage(saleItems.getNumber());
        pageResponseDTO.setSize(saleItems.getSize());
        pageResponseDTO.setTotalElements((int) saleItems.getTotalElements());
        pageResponseDTO.setTotalPages(saleItems.getTotalPages());
        pageResponseDTO.setFirst(saleItems.isFirst());
        pageResponseDTO.setLast(saleItems.isLast());
        pageResponseDTO.setSort(request.getSortField() + ": " + request.getSortDirection());
        return ResponseEntity.ok(pageResponseDTO);
    }


    @GetMapping("/v1/sale-items/{id}")
    public ResponseEntity<SaleItemDetailDTO> getSaleItemById(@PathVariable Integer id) {
        return ResponseEntity.ok(modelMapper.map(saleItemService.getById(id), SaleItemDetailDTO.class));
    }

    @GetMapping("/v2/sale-items/{id}")
    public ResponseEntity<SaleItemDetailDTO> getSaleItemByIdAndImage(@PathVariable Integer id) {
        return ResponseEntity.ok(saleItemService.getSaleItemByIdWithImage(id));
    }

    @PostMapping("/v1/sale-items")
    public ResponseEntity<SaleItemDetailDTO> createSaleItem(@RequestBody SaleItemCreateDTO dto) {

        SaleItemBase saleItemBase = modelMapper.map(dto, SaleItemBase.class);
        saleItemBase.setBrand(brandBaseService.getById(dto.getBrand().getId()));
        SaleItemBase saved = saleItemService.createSaleItem(saleItemBase);
        SaleItemDetailDTO responseDto = modelMapper.map(saved, SaleItemDetailDTO.class);
        responseDto.setBrandName(saved.getBrand().getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @PostMapping("/v2/sale-items")
    public ResponseEntity<SaleItemDetailDTO> createSaleItem(
            @RequestParam(value = "files", required = false)  List<MultipartFile> files,
            @ModelAttribute SaleItemCreateDTO dto) {

        SaleItemBase saleItemBase = modelMapper.map(dto, SaleItemBase.class);
        saleItemBase.setBrand(brandBaseService.getById(dto.getBrand().getId()));
        SaleItemBase saved = saleItemService.createSaleItem(saleItemBase);
        if (files != null && !files.isEmpty()) {
            fileSystemStorageService.store(files , saved.getId());
        }
        SaleItemDetailDTO responseDto = modelMapper.map(saved, SaleItemDetailDTO.class);
        responseDto.setBrandName(saved.getBrand().getName());
        responseDto.setSaleItemImages(fileSystemStorageService.getSaleItemImages(saved.getId()));
        System.out.println(fileSystemStorageService.getSaleItemImages(saved.getBrand().getId()));
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @PutMapping("/v1/sale-items/{id}")
    public ResponseEntity<SaleItemDetailDTO> updateSaleItem(@PathVariable Integer id, @RequestBody SaleItemEditDTO dto) {
        SaleItemBase existingItem = saleItemService.getById(id);

        SaleItemBase saleItemBase = modelMapper.map(dto, SaleItemBase.class);
        saleItemBase.setId(existingItem.getId());
        saleItemBase.setBrand(brandBaseService.getById(dto.getBrand().getId()));

        SaleItemBase saved = saleItemService.updateSaleItem(saleItemBase);

        SaleItemDetailDTO responseDto = modelMapper.map(saved, SaleItemDetailDTO.class);

        responseDto.setBrandName(saved.getBrand().getName());
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping(value = "/v2/sale-items/{id}")
    public ResponseEntity<SaleItemDetailDTO> updateSaleItemWithImages(
            @PathVariable Integer id,
            @ModelAttribute SaleItemWithImageInfo dto) {

        // --- Load existing item ---
        SaleItemBase existingItem = saleItemService.getById(id);
        if (existingItem == null) {
            return ResponseEntity.notFound().build();
        }

        // --- Update sale item info ---
        SaleItemBase saleItemBase = modelMapper.map(dto.getSaleItem(), SaleItemBase.class);
        saleItemBase.setId(existingItem.getId());
        saleItemBase.setBrand(brandBaseService.getById(dto.getSaleItem().getBrand().getId()));
        SaleItemBase saved = saleItemService.updateSaleItem(saleItemBase);

        List<SaleItemImageRequest> requests = dto.getImageInfos();

        requests.stream()
                .filter(imgReq -> "DELETE".equalsIgnoreCase(imgReq.getStatus()))
                .forEach(imgReq -> {
                    if (imgReq.getFileName() != null && !imgReq.getFileName().isBlank()) {
                        fileSystemStorageService.deleteFileByFileName(saved.getId(), imgReq.getFileName());
                    } else {
                        throw new StorageException("DELETE request missing fileName");
                    }
                });

// --- 2) MOVE (after delete) ---
        Set<Integer> deleteOrders = requests.stream()
                .filter(r -> "DELETE".equalsIgnoreCase(r.getStatus()))
                .map(SaleItemImageRequest::getOrder)
                .collect(Collectors.toSet());

        List<SaleItemImageRequest> moveRequests = requests.stream()
                .filter(r -> "MOVE".equalsIgnoreCase(r.getStatus()) && !deleteOrders.contains(r.getOrder()))
                .toList();

        if (!moveRequests.isEmpty()) {
            fileSystemStorageService.renameFileOrder(saved.getId(), moveRequests);
        }
        // --- 3) NEW / ONLINE ---
        for (SaleItemImageRequest imgReq : requests) {
            String status = imgReq.getStatus();
            switch (status.toUpperCase()) {
                case "NEW":
                    if (imgReq.getImageFile() != null && !imgReq.getImageFile().isEmpty()) {
                        fileSystemStorageService.storeSingle(imgReq.getImageFile(), saved.getId(), imgReq.getOrder());
                    }
                    break;
                case "ONLINE":
                    // keep as is
                    break;
                case "MOVE":
                case "DELETE":
                    // already handled
                    break;
                default:
                    throw new IllegalArgumentException("Unknown image status: " + status);
            }
        }

        // --- Build response ---
        SaleItemDetailDTO responseDto = modelMapper.map(saved, SaleItemDetailDTO.class);
        responseDto.setBrandName(saved.getBrand().getName());

        List<SaleItemImageDTO> imageDtos = fileSystemStorageService
                .loadImagesBySaleItemId(saved.getId())
                .stream()
                .map(info -> {
                    SaleItemImageDTO dtoImg = new SaleItemImageDTO();
                    dtoImg.setFileName(info.getFileName());
                    dtoImg.setImageViewOrder(info.getImageViewOrder());
                    return dtoImg;
                })
                .toList();

        responseDto.setSaleItemImages(imageDtos);
        return ResponseEntity.ok(responseDto);
    }




    @DeleteMapping("/v1/sale-items/{id}")
    public ResponseEntity<Void> deleteSaleItem(@PathVariable Integer id) {
        saleItemService.deleteById(id);
        //อันนี้คือการลบรูปไปด้วยตอนลบสินค้า
        fileSystemStorageService.deleteByItemId(id);
        return ResponseEntity.noContent().build();
    }
}