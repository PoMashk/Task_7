package ru.university.Task_7.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.university.Task_7.api.NameRequest;
import ru.university.Task_7.model.Category;
import ru.university.Task_7.model.MediaType;
import ru.university.Task_7.service.CollectionService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DictionaryController {
    private final CollectionService service;

    public DictionaryController(CollectionService service) {
        this.service = service;
    }

    @GetMapping("/media-types")
    public List<MediaType> getMediaTypes() {
        return service.getMediaTypes();
    }

    @PostMapping("/media-types")
    @ResponseStatus(HttpStatus.CREATED)
    public void addMediaType(@RequestBody NameRequest request) {
        service.addMediaType(request.name());
    }

    @GetMapping("/categories")
    public List<Category> getCategories() {
        return service.getCategories();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public void addCategory(@RequestBody NameRequest request) {
        service.addCategory(request.name());
    }
}
