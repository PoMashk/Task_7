package ru.university.Task_7.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.university.Task_7.api.DiskRequest;
import ru.university.Task_7.model.Disk;
import ru.university.Task_7.service.CollectionService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/disks")
public class DiskController {
    private final CollectionService service;

    public DiskController(CollectionService service) {
        this.service = service;
    }

    @GetMapping
    public List<Disk> getDisks(@RequestParam(defaultValue = "") String query) {
        return query.isBlank() ? service.getAllDiscs() : service.searchByDescription(query.trim());
    }

    @GetMapping("/{id}")
    public Disk getDisk(@PathVariable UUID id) {
        return service.findDiskById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Disk addDisk(@RequestBody DiskRequest request) {
        return service.addDisk(request);
    }

    @PutMapping("/{id}")
    public Disk updateDisk(@PathVariable UUID id, @RequestBody DiskRequest request) {
        return service.updateDisk(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDisk(@PathVariable UUID id) {
        service.removeDisk(id);
    }
}
