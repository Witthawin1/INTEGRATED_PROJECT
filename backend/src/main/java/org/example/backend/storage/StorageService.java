package org.example.backend.storage;

import org.example.backend.dtos.SaleItemImageRequest;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public interface StorageService {
    void init();
    void store(List<MultipartFile> files , Integer id);
    void storeSingle(MultipartFile file, Integer id, Integer order);
    Stream<Path> loadAll();
    Path load(String filename);
    Resource loadAsResource(String filename);
    void deleteAll();
    void deleteByItemId(Integer id);
    void deleteFileByOrder(Integer id, Integer order);
    void renameFileOrder(Integer id, List<SaleItemImageRequest> newOrderList);

    void deleteFileByFileName(Integer id, String fileName);
}
