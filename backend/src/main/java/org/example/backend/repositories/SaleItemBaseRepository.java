package org.example.backend.repositories;

import org.example.backend.entities.SaleItemBase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SaleItemBaseRepository extends JpaRepository<SaleItemBase, Integer> {
    List<SaleItemBase> findAllByOrderByCreatedOnAscIdAsc();

    List<SaleItemBase> findAllByBrandId(Integer brandId);

    @Query("SELECT s FROM SaleItemBase s JOIN s.brand b WHERE b.name IN :brandNames")
    Page<SaleItemBase> findByBrandNameIn(List<String> brandNames, Pageable pageable);


    @Query("""
    SELECT s FROM SaleItemBase s
    JOIN s.brand b
    WHERE (:brands IS NULL OR b.name IN :brands)
      AND (
            :storagesFilterIsActive = FALSE 
            OR s.storageGb IN :storages
            OR (:searchNullStorage = TRUE AND s.storageGb IS NULL)
          )
      AND (:priceLower IS NULL OR s.price >= :priceLower)
      AND (:priceUpper IS NULL OR s.price <= :priceUpper)
      AND (:searchKeyword IS NULL OR LOWER(s.description) LIKE LOWER(CONCAT('%', :searchKeyword, '%'))
            OR LOWER(s.model) LIKE LOWER(CONCAT('%', :searchKeyword, '%'))
            OR LOWER(s.color) LIKE LOWER(CONCAT('%', :searchKeyword, '%'))
            OR LOWER(b.name) LIKE LOWER(CONCAT('%', :searchKeyword, '%')) )
    """)
    Page<SaleItemBase> findByFilters(
            @Param("brands") List<String> brands,
            @Param("storages") List<Integer> storages,
            @Param("priceLower") Integer priceLower,
            @Param("priceUpper") Integer priceUpper,
            @Param("searchNullStorage") Boolean searchNullStorage,
            @Param("storagesFilterIsActive") Boolean storagesFilterIsActive,
            @Param("searchKeyword") String searchKeyword, // เพิ่ม Parameter สำหรับ keyword
            Pageable pageable
    );
}

