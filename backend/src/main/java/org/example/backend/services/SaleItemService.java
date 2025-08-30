package org.example.backend.services;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.example.backend.dtos.saleItemDTO.SaleItemDetailDTO;
import org.example.backend.dtos.saleItemDTO.SaleItemImageDTO;
import org.example.backend.entities.SaleItemBase;
import org.example.backend.exceptions.SaleItemNotFoundException;
import org.example.backend.repositories.SaleItemBaseRepository;
import org.example.backend.exceptions.StorageException;
import org.example.backend.storage.StorageProperties;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Slf4j
@Service
public class SaleItemService {
    @Autowired
    private SaleItemBaseRepository saleItemBaseRepository;

    @Autowired
    private ModelMapper modelMapper;

    private final Path rootLocation;
    @PersistenceContext
    private EntityManager em;

    // root location
    @Autowired
    public SaleItemService(StorageProperties properties) {

        if(properties.getLocation().trim().length() == 0){
            throw new StorageException("File upload location can not be Empty.");
        }

        this.rootLocation = Paths.get(properties.getLocation());
    }

    public List<SaleItemBase> getAll() {
        return saleItemBaseRepository.findAll();
    }

    public List<SaleItemBase> getAllByCreateTime() {
        return saleItemBaseRepository.findAllByOrderByCreatedOnAscIdAsc();
    }

    public SaleItemBase getById(int id) {
        return saleItemBaseRepository.findById(id).orElseThrow(
                () -> new SaleItemNotFoundException("SaleItem not found for this id :: " + id)
        );
    }

    public SaleItemDetailDTO getSaleItemByIdWithImage(int id) {
        SaleItemBase saleItem = saleItemBaseRepository.findById(id)
                .orElseThrow(() -> new SaleItemNotFoundException("SaleItem not found for this id :: " + id));


        SaleItemDetailDTO dto = modelMapper.map(saleItem, SaleItemDetailDTO.class);

        List<SaleItemImageDTO> images = new ArrayList<>();

        Path rootLocation = this.rootLocation;

        for (int i = 1; i <= 4; i++) {
            final int order = i;
            try (Stream<Path> stream = Files.list(rootLocation)) {
                stream.filter(path -> {
                            String fileName = path.getFileName().toString();
                            return fileName.matches("^" + id + "\\." + order + "\\..+");
                        })
                        .findFirst()
                        .ifPresent(path -> {
                            String foundFileName = path.getFileName().toString();
                            SaleItemImageDTO imageDto = new SaleItemImageDTO();
                            imageDto.setFileName(foundFileName);
                            imageDto.setImageViewOrder(order);
                            images.add(imageDto);
                        });
            } catch (IOException e) {
                System.err.println("Error listing files: " + e.getMessage());
            }
        }

        System.out.println(images);
        dto.setSaleItemImages(images);

        return dto;
    }

    @Transactional
    public SaleItemBase createSaleItem(SaleItemBase saleItemBase) {
        SaleItemBase created = saleItemBaseRepository.save(saleItemBase);
        em.flush();
        em.refresh(created);
        return created;
    }

    @Transactional
    public SaleItemBase updateSaleItem(SaleItemBase saleItemBase) {
        SaleItemBase saved = saleItemBaseRepository.save(saleItemBase);
        em.flush();
        em.refresh(saved);
        return saved;
    }


    public void deleteById(int id) {
        SaleItemBase saleItem = getById(id);
        saleItemBaseRepository.delete(saleItem);
    }

    public List<SaleItemBase> getAllByBrandId(int brandId) {
        return saleItemBaseRepository.findAllByBrandId(brandId);
    }

    public Page<SaleItemBase> getByBrandNameIn(List<String> filterBrands, Integer pageNum, Integer pageSize, String sortField, String sortDirection) {

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);

        Sort sort = Sort.by(direction, sortField).and(Sort.by(Sort.Direction.ASC, "id"));

        PageRequest pageRequest = PageRequest.of(pageNum, pageSize, sort);

        if (filterBrands == null || filterBrands.isEmpty()) {
            return saleItemBaseRepository.findAll(pageRequest);
        } else {
            return saleItemBaseRepository.findByBrandNameIn(filterBrands, pageRequest);
        }
    }

    public Page<SaleItemBase> getByFilters(List<String> brands, List<Integer> storages, Integer priceLower, Integer priceUpper, int page, int size, String sortField, String sortDirection, String searchKeyword) {
        if (brands != null && brands.isEmpty()) brands = null;

        boolean searchNullStorage = false;
        // เพิ่ม flag นี้เพื่อเช็คว่ามีการส่ง filter storage มาหรือไม่
        boolean storagesFilterIsActive = storages != null && !storages.isEmpty();

        if (storagesFilterIsActive) {
            if (storages.stream().anyMatch(s -> s < 0)) {
                searchNullStorage = true;
                storages.removeIf(s -> s < 0);
            }
        }

        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Sort sort = Sort.by(direction, sortField).and(Sort.by(Sort.Direction.ASC, "id"));
        Pageable pageable = PageRequest.of(page, size, sort);

        // ส่ง flag ตัวใหม่เข้าไปในเมธอดของ repository
        return saleItemBaseRepository.findByFilters(brands, storages, priceLower, priceUpper, searchNullStorage, storagesFilterIsActive,searchKeyword,pageable);
    }
}

