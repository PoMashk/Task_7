package ru.university.Task_7.service;

import org.springframework.stereotype.Service;
import ru.university.Task_7.api.DiskRequest;
import ru.university.Task_7.exception.EntityNotFoundException;
import ru.university.Task_7.exception.InvalidInputException;
import ru.university.Task_7.model.*;
import ru.university.Task_7.repository.CollectionRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CollectionService {
    private final CollectionRepository repository;

    public CollectionService(CollectionRepository repository) {
        this.repository = repository;
    }

    public Disk addDisk(DiskRequest request) {
        Disk disk = toDisk(UUID.randomUUID(), request);
        repository.addDisk(disk);
        return disk;
    }

    public Disk updateDisk(UUID id, DiskRequest request) {
        Disk disk = toDisk(id, request);
        updateDisk(disk);
        return disk;
    }

    private Disk toDisk(UUID id, DiskRequest request) {
        String description = requiredText(request.description(), "Введите описание диска");
        MediaType type = getMediaTypes().stream()
                .filter(item -> item.getId().equals(request.mediaTypeId()))
                .findFirst()
                .orElseThrow(() -> new InvalidInputException("Тип носителя не найден"));

        Set<UUID> categoryIds = request.categoryIds() == null
                ? Set.of() : new HashSet<>(request.categoryIds());
        List<Category> categories = getCategories().stream()
                .filter(item -> categoryIds.contains(item.getId()))
                .toList();
        if (categories.size() != categoryIds.size()) {
            throw new InvalidInputException("Категория не найдена");
        }
        return new Disk(id, type, categories, description);
    }

    public void updateDisk(Disk disk) {
        if (!repository.updateDisk(disk)) {
            throw new EntityNotFoundException("Диск не найден для обновления.");
        }
    }

    public List<Disk> getAllDiscs() {
        return repository.getDiscs();
    }

    public void addDisk(MediaType type, List<Category> cats, String desc) {
        Disk disk = new Disk(UUID.randomUUID(), type, cats, desc);
        repository.addDisk(disk);
    }

    public Disk findDiskById(UUID id) {
        return repository.getDiscs().stream()
                .filter(d -> d.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Диск с ID " + id + " не найден."));
    }

    public void removeDisk(UUID id) {
        if (!repository.deleteDisk(id)) {
            throw new EntityNotFoundException("Диск не найден для удаления.");
        }
    }

    public List<Disk> searchByDescription(String query) {
        String search = query.toLowerCase(Locale.ROOT);
        return repository.getDiscs().stream()
                .filter(d -> d.getDescription().toLowerCase(Locale.ROOT).contains(search))
                .collect(Collectors.toList());
    }

    public List<MediaType> getMediaTypes() {
        return repository.getMediaTypes();
    }

    public void addMediaType(String name) {
        repository.addMediaType(new MediaType(UUID.randomUUID(), requiredText(name, "Введите название типа")));
    }

    public List<Category> getCategories() {
        return repository.getCategories();
    }

    public void addCategory(String name) {
        repository.addCategory(new Category(UUID.randomUUID(), requiredText(name, "Введите название категории")));
    }

    private String requiredText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(message);
        }
        return value.trim();
    }
}
