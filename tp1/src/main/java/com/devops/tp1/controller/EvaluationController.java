package com.devops.tp1.controller;

import com.devops.tp1.dto.DeletedDTO;
import com.devops.tp1.dto.EvaluationCreateDTO;
import com.devops.tp1.dto.EvaluationDTO;
import com.devops.tp1.dto.ListResponseDTO;
import com.devops.tp1.service.EvaluationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EvaluationController {

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @GetMapping("/evaluations")
    public ListResponseDTO<EvaluationDTO> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "${app.pagination.default-limit:20}") int limit) {
        return evaluationService.list(page, limit);
    }

    @GetMapping("/models/{modelId}/evaluations")
    public ListResponseDTO<EvaluationDTO> listByModel(
            @PathVariable Long modelId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "${app.pagination.default-limit:20}") int limit) {
        return evaluationService.listByModel(modelId, page, limit);
    }

    @GetMapping("/users/{userId}/evaluations")
    public ListResponseDTO<EvaluationDTO> listByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "${app.pagination.default-limit:20}") int limit) {
        return evaluationService.listByUser(userId, page, limit);
    }

    @PostMapping("/evaluations")
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluationDTO create(@Valid @RequestBody EvaluationCreateDTO body) {
        return evaluationService.create(body);
    }

    @DeleteMapping("/evaluations/{id}")
    public DeletedDTO delete(@PathVariable Long id) {
        return evaluationService.delete(id);
    }
}
