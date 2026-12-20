package com.devops.tp1.controller;

import com.devops.tp1.dto.DeletedDTO;
import com.devops.tp1.dto.ListResponseDTO;
import com.devops.tp1.dto.ModelCreateDTO;
import com.devops.tp1.dto.ModelDTO;
import com.devops.tp1.dto.ModelPreviewDTO;
import com.devops.tp1.dto.ModelUpdateDTO;
import com.devops.tp1.service.ModelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ModelController {

    private final ModelService modelService;

    public ModelController(ModelService modelService) {
        this.modelService = modelService;
    }

    @GetMapping("/models")
    public ListResponseDTO<ModelPreviewDTO> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "${app.pagination.default-limit:20}") int limit) {
        return modelService.list(page, limit);
    }

    @GetMapping("/models/{id}")
    public ModelDTO get(@PathVariable Long id) {
        return modelService.get(id);
    }

    /** Sub-collection owned by a user -> GET /api/users/{userId}/models */
    @GetMapping("/users/{userId}/models")
    public ListResponseDTO<ModelPreviewDTO> listByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "${app.pagination.default-limit:20}") int limit) {
        return modelService.listByUser(userId, page, limit);
    }

    /** Models classified by a tag -> GET /api/tags/{tag}/models */
    @GetMapping("/tags/{tag}/models")
    public ListResponseDTO<ModelPreviewDTO> listByTag(
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "${app.pagination.default-limit:20}") int limit) {
        return modelService.listByTag(tag, page, limit);
    }

    @PostMapping("/models")
    @ResponseStatus(HttpStatus.CREATED)
    public ModelDTO create(@Valid @RequestBody ModelCreateDTO body) {
        return modelService.create(body);
    }

    @PatchMapping("/models/{id}")
    public ModelDTO update(@PathVariable Long id, @Valid @RequestBody ModelUpdateDTO body) {
        return modelService.update(id, body);
    }

    @DeleteMapping("/models/{id}")
    public DeletedDTO delete(@PathVariable Long id) {
        return modelService.delete(id);
    }
}
