package ru.university.Task_7.repository;

import ru.university.Task_7.model.*;
import java.util.List;
import java.util.UUID;

public interface CollectionRepository {
    List<Disk> getDiscs();
    void addDisk(Disk disk);
    boolean updateDisk(Disk disk);
    boolean deleteDisk(UUID id);
    List<MediaType> getMediaTypes();
    void addMediaType(MediaType type);
    List<Category> getCategories();
    void addCategory(Category category);
}
