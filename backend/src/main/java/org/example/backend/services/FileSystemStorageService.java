package org.example.backend.services;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Stream;

import jakarta.annotation.PostConstruct;
import org.example.backend.dtos.saleItemDTO.SaleItemImageDTO;
import org.example.backend.dtos.saleItemDTO.SaleItemImageRequest;
import org.example.backend.exceptions.StorageException;
import org.example.backend.exceptions.StorageFileNotFoundException;
import org.example.backend.storage.StorageProperties;
import org.example.backend.storage.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileSystemStorageService implements StorageService {

    private final Path baseLocation;
    private final Set<String> allowedTypes = Set.of("sale-items", "users");

    @Autowired
    public FileSystemStorageService(StorageProperties properties) {
        if (properties.getLocation().trim().isEmpty()) {
            throw new StorageException("File upload location can not be Empty.");
        }
        this.baseLocation = Paths.get(properties.getLocation()).toAbsolutePath().normalize();
    }

    @PostConstruct
    public void initStorage() {
        init();
    }

    private Path resolveLocation(String type) {
        if (!allowedTypes.contains(type)) {
            throw new IllegalArgumentException("Invalid location type: " + type);
        }
        Path newPath = baseLocation.resolve(type).normalize().toAbsolutePath();
        try {
            Files.createDirectories(newPath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create directory for location: " + type, e);
        }
        return newPath;
    }

    @Override
    public void store(List<MultipartFile> files, Integer id, String type) {
        Path storagePath = resolveLocation(type);
        if (id == null) {
            throw new IllegalArgumentException("File ID must not be null.");
        }

        int existingFilesCount = getExistingFileCount(id, storagePath);

        if (existingFilesCount + files.size() > 4) {
            throw new StorageException("Cannot upload more than 4 pictures for ID: " + id);
        }

        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new StorageException("Failed to store empty file.");
            }

            String fileExtension = getFileExtension(file.getOriginalFilename());

            int nextFileNumber = ++existingFilesCount;
            String newFilename = id + "." + nextFileNumber + fileExtension;

            Path destinationFile = storagePath.resolve(newFilename).normalize().toAbsolutePath();

            if (!destinationFile.getParent().equals(storagePath)) {
                throw new StorageException("Cannot store file outside current directory.");
            }

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile);
            } catch (IOException e) {
                throw new StorageException("Failed to store file: " + newFilename, e);
            }
        }
    }

    public List<SaleItemImageDTO> getSaleItemImages(Integer id, String type) {
        Path storagePath = resolveLocation(type);
        if (id == null) {
            throw new IllegalArgumentException("File ID must not be null.");
        }

        List<SaleItemImageDTO> images = new ArrayList<>();
        try (Stream<Path> stream = Files.list(storagePath)) {
            stream.filter(path -> {
                        String fileName = path.getFileName().toString();
                        return fileName.matches("^" + id + "\\.[1-4]\\..+");
                    })
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .forEach(path -> {
                        String fileName = path.getFileName().toString();
                        int imageViewOrder = Integer.parseInt(fileName.split("\\.")[1]);

                        SaleItemImageDTO imageDto = new SaleItemImageDTO();
                        imageDto.setFileName(fileName);
                        imageDto.setImageViewOrder(imageViewOrder);
                        images.add(imageDto);
                    });
        } catch (IOException e) {
            System.err.println("Error listing files for ID " + id + ": " + e.getMessage());
        }

        return images;
    }

    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex != -1) {
            return fileName.substring(lastDotIndex);
        }
        return "";
    }

    private int getExistingFileCount(Integer id, Path storagePath) {
        try {
            long count = Files.list(storagePath)
                    .filter(path -> path.getFileName().toString().startsWith(id + "."))
                    .count();
            return (int) count;
        } catch (IOException e) {
            return 0;
        }
    }

    @Override
    public Stream<Path> loadAll() {
        try {
            return Files.walk(baseLocation, 1)
                    .filter(path -> !path.equals(baseLocation))
                    .map(baseLocation::relativize);
        } catch (IOException e) {
            throw new StorageException("Failed to read stored files", e);
        }
    }

    @Override
    public Path load(String filename) {
        return baseLocation.resolve(filename);
    }

    @Override
    public Resource loadAsResource(String filename, String type) {
        Path storagePath = resolveLocation(type);
        try {
            Path file = storagePath.resolve(filename).normalize();
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            }
            throw new StorageFileNotFoundException("Could not read file: " + filename);
        } catch (MalformedURLException e) {
            throw new StorageFileNotFoundException("Could not read file: " + filename, e);
        }
    }

    @Override
    public void deleteAll() {
        FileSystemUtils.deleteRecursively(baseLocation.toFile());
    }

    @Override
    public void init() {
        try {
            Files.createDirectories(baseLocation);
        } catch (IOException e) {
            throw new StorageException("Could not initialize storage", e);
        }
    }

    @Override
    public void storeSingle(MultipartFile file, Integer id, Integer order) {
        Path storagePath = resolveLocation("sale-items");
        if (file.isEmpty()) {
            throw new StorageException("Failed to store empty file for order " + order);
        }
        try {
            Files.list(storagePath)
                    .filter(path -> path.getFileName().toString().startsWith(id + "." + order + "."))
                    .forEach(path -> {
                        try { Files.deleteIfExists(path); }
                        catch (IOException e) { throw new StorageException("Failed to delete file: " + path, e); }
                    });

            String filename = id + "." + order + "." + file.getOriginalFilename();
            Path destinationFile = storagePath.resolve(Paths.get(filename)).normalize().toAbsolutePath();

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException e) {
            throw new StorageException("Failed to store file for id " + id + " order " + order, e);
        }
    }

    public List<SaleItemImageDTO> loadImagesBySaleItemId(Integer saleItemId) {
        Path storagePath = resolveLocation("sale-items");
        try (Stream<Path> stream = Files.list(storagePath)) {
            return stream
                    .filter(Files::isRegularFile)
                    .map(Path::getFileName)
                    .map(Path::toString)
                    .filter(fileName -> fileName.startsWith(saleItemId + "."))
                    .map(fileName -> {
                        String[] parts = fileName.split("\\.", 3);
                        int order = Integer.parseInt(parts[1]);
                        SaleItemImageDTO dto = new SaleItemImageDTO();
                        dto.setFileName(fileName);
                        dto.setImageViewOrder(order);
                        return dto;
                    })
                    .sorted(Comparator.comparing(SaleItemImageDTO::getImageViewOrder))
                    .toList();
        } catch (IOException e) {
            throw new StorageException("Failed to load images for item " + saleItemId, e);
        }
    }

    public Path getStorageLocation(String type) {
        return resolveLocation(type);
    }

    @Override
    public void deleteByItemId(Integer id) {
        Path storagePath = resolveLocation("sale-items");
        try {
            Files.list(storagePath)
                    .filter(path -> path.getFileName().toString().startsWith(id + "."))
                    .forEach(path -> {
                        try { Files.deleteIfExists(path); }
                        catch (IOException e) { throw new StorageException("Failed to delete file: " + path, e); }
                    });
        } catch (IOException e) {
            throw new StorageException("Failed to delete files for item ID: " + id, e);
        }
    }

    @Override
    public void deleteFileByOrder(Integer id, Integer order) {
        Path storagePath = resolveLocation("sale-items");
        try {
            Files.list(storagePath)
                    .filter(path -> path.getFileName().toString().startsWith(id + "." + order + "."))
                    .forEach(path -> {
                        try { Files.deleteIfExists(path); }
                        catch (IOException e) { throw new StorageException("Failed to delete file: " + path, e); }
                    });

            Files.list(storagePath)
                    .filter(path -> {
                        String[] parts = path.getFileName().toString().split("\\.");
                        return parts.length >= 3
                                && parts[0].equals(id.toString())
                                && Integer.parseInt(parts[1]) > order;
                    })
                    .sorted(Comparator.comparingInt(p -> Integer.parseInt(p.getFileName().toString().split("\\.")[1])))
                    .forEach(path -> {
                        String[] parts = path.getFileName().toString().split("\\.", 3);
                        int currentOrder = Integer.parseInt(parts[1]);
                        String newFileName = id + "." + (currentOrder - 1) + "." + parts[2];
                        try {
                            Files.move(path, storagePath.resolve(newFileName), StandardCopyOption.REPLACE_EXISTING);
                        } catch (IOException e) {
                            throw new StorageException("Failed to reorder file: " + path, e);
                        }
                    });

        } catch (IOException e) {
            throw new StorageException("Failed to delete files for order " + order, e);
        }
    }

    @Override
    public void renameFileOrder(Integer id, List<SaleItemImageRequest> imageInfos) {
        Path storagePath = resolveLocation("sale-items");

        Map<Integer, Integer> moveOperations = new LinkedHashMap<>();

        // Get all current files
        Map<Integer, Path> currentFiles = new HashMap<>();
        try (Stream<Path> stream = Files.list(storagePath)) {
            stream.forEach(p -> {
                String name = p.getFileName().toString();
                if (!name.startsWith(id + ".")) return;
                String[] parts = name.split("\\.", 3);
                if (parts.length < 3) return;
                try {
                    int ord = Integer.parseInt(parts[1]);
                    currentFiles.put(ord, p);
                } catch (NumberFormatException ignored) {}
            });
        } catch (IOException e) {
            throw new StorageException("Failed to list storage", e);
        }

        for (SaleItemImageRequest req : imageInfos) {
            String status = req.getStatus() == null ? "" : req.getStatus().trim();
            if (!"MOVE".equalsIgnoreCase(status)) continue;

            String[] fnParts = req.getFileName().split("\\.");
            if (fnParts.length < 2) {
                throw new StorageException("Invalid payload fileName: " + req.getFileName());
            }
            int sourceOrder = Integer.parseInt(fnParts[1]);
            int targetOrder = req.getOrder();

            if (sourceOrder != targetOrder && currentFiles.containsKey(sourceOrder)) {
                moveOperations.put(sourceOrder, targetOrder);
            }
        }

        if (moveOperations.isEmpty()) return;

        Map<Path, Path> tempToFinal = new LinkedHashMap<>();

        try {
            // Phase 1: Move all affected files to temporary locations
            for (Map.Entry<Integer, Integer> entry : moveOperations.entrySet()) {
                int sourceOrder = entry.getKey();
                int targetOrder = entry.getValue();

                Path sourceFile = currentFiles.get(sourceOrder);
                if (sourceFile == null) continue;

                String[] parts = sourceFile.getFileName().toString().split("\\.", 3);
                String suffix = parts[2];

                Path tempFile = storagePath.resolve("temp-" + UUID.randomUUID() + "." + suffix);
                Files.move(sourceFile, tempFile, StandardCopyOption.REPLACE_EXISTING);

                Path finalFile = storagePath.resolve(id + "." + targetOrder + "." + suffix);
                tempToFinal.put(tempFile, finalFile);
            }

            // Phase 2: Move from temp to final positions
            for (Map.Entry<Path, Path> entry : tempToFinal.entrySet()) {
                Files.move(entry.getKey(), entry.getValue(), StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException io) {
            // Cleanup temp files on error
            for (Path tempFile : tempToFinal.keySet()) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {}
            }
            throw new StorageException("Failed to reorder files for sale item " + id, io);
        }
    }

    @Override
    public void deleteFileByFileName(Integer id, List<String> fileNames) {
        Path storagePath = resolveLocation("sale-items");

        // เรียงลำดับจาก order มาก -> น้อย
        List<String> sortedFileNames = fileNames.stream()
                .sorted((a, b) -> {
                    int orderA = Integer.parseInt(a.split("\\.")[1]);
                    int orderB = Integer.parseInt(b.split("\\.")[1]);
                    return Integer.compare(orderB, orderA);
                })
                .toList();

        for (String fileName : sortedFileNames) {
            deleteSingleFileWithoutShift(id, fileName, storagePath);
        }

        // หลังจากลบทั้งหมดแล้ว ค่อย shift ไฟล์ใหม่
        shiftRemainingFiles(id, storagePath);
    }

    private void deleteSingleFileWithoutShift(Integer id, String fileName, Path storagePath) {
        if (fileName == null || fileName.isBlank()) {
            throw new StorageException("Invalid file name for deletion");
        }

        try {
            String[] parts = fileName.split("\\.", 3);
            if (parts.length < 2 || !parts[0].equals(id.toString())) {
                throw new StorageException("Invalid file name format: " + fileName);
            }

            Path target = storagePath.resolve(fileName);
            if (!Files.exists(target)) {
                // try to match with unknown suffix
                Optional<Path> match = Files.list(storagePath)
                        .filter(path -> {
                            String[] p = path.getFileName().toString().split("\\.", 3);
                            return p.length >= 2
                                    && p[0].equals(id.toString())
                                    && p[1].equals(parts[1]); // order match
                        })
                        .findFirst();
                if (match.isEmpty()) {
                    throw new StorageException("File not found for: " + fileName);
                }
                target = match.get();
            }

            Files.deleteIfExists(target);

        } catch (IOException e) {
            throw new StorageException("Failed to delete file: " + fileName, e);
        }
    }

    private void shiftRemainingFiles(Integer id, Path storagePath) {
        try {
            List<Path> files = Files.list(storagePath)
                    .filter(path -> {
                        String[] p = path.getFileName().toString().split("\\.", 3);
                        return p.length >= 2 && p[0].equals(id.toString());
                    })
                    .sorted(Comparator.comparingInt(
                            p -> Integer.parseInt(p.getFileName().toString().split("\\.")[1])
                    ))
                    .toList();

            Map<Path, Path> tempToFinal = new LinkedHashMap<>();

            int newOrder = 1;
            for (Path path : files) {
                String[] p = path.getFileName().toString().split("\\.", 3);
                String suffix = (p.length == 3) ? "." + p[2] : "";
                Path temp = storagePath.resolve("tmp-" + UUID.randomUUID() + suffix);
                Files.move(path, temp, StandardCopyOption.REPLACE_EXISTING);

                Path finalTarget = storagePath.resolve(id + "." + newOrder + suffix);
                tempToFinal.put(temp, finalTarget);
                newOrder++;
            }

            for (Map.Entry<Path, Path> e : tempToFinal.entrySet()) {
                Files.move(e.getKey(), e.getValue(), StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException e) {
            throw new StorageException("Failed to shift files for ID: " + id, e);
        }
    }

    public void applyImageChanges(Integer id, List<SaleItemImageRequest> imageInfos) {
        Path storagePath = resolveLocation("sale-items");

        boolean hasMoveOperations = imageInfos.stream()
                .anyMatch(req -> "MOVE".equalsIgnoreCase(
                        req.getStatus() == null ? "" : req.getStatus().trim()));

        List<String> toDelete = imageInfos.stream()
                .filter(req -> "DELETE".equalsIgnoreCase(
                        req.getStatus() == null ? "" : req.getStatus().trim()))
                .map(SaleItemImageRequest::getFileName)
                .toList();

        for (String fileName : toDelete) {
            deleteSingleFileWithoutShift(id, fileName, storagePath);
        }

        renameFileOrder(id, imageInfos);

        // If there are MOVE operations, renameFileOrder handles final positioning
        if (!hasMoveOperations) {
            shiftRemainingFiles(id, storagePath);
        }
    }
}
