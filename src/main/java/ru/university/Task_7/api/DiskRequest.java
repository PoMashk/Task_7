package ru.university.Task_7.api;

import java.util.List;
import java.util.UUID;

public record DiskRequest(UUID mediaTypeId, List<UUID> categoryIds, String description) {
}
