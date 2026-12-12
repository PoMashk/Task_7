package ru.university.Task_7.service;

import ru.university.Task_7.exception.EntityNotFoundException;
import ru.university.Task_7.model.*;
import ru.university.Task_7.repository.CollectionRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class CollectionService {
    private final CollectionRepository repository;

    public CollectionService(CollectionRepository repository) {
        this.repository = repository;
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
        return repository.getDiscs().stream()
                .filter(d -> d.getDescription().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<MediaType> getMediaTypes() { return repository.getMediaTypes(); }
    public void addMediaType(String name) { repository.addMediaType(new MediaType(UUID.randomUUID(), name)); }

    public List<Category> getCategories() { return repository.getCategories(); }
    public void addCategory(String name) { repository.addCategory(new Category(UUID.randomUUID(), name)); }
}