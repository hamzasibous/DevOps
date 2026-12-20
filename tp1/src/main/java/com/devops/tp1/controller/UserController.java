package com.devops.tp1.controller;

import com.devops.tp1.dto.DeletedDTO;
import com.devops.tp1.dto.ListResponseDTO;
import com.devops.tp1.dto.UserPreviewDTO;
import com.devops.tp1.dto.UserRequestDTO;
import com.devops.tp1.dto.UserResponseDTO;
import com.devops.tp1.service.UserService;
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
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** GET /api/users?page=0&limit=20 */
    @GetMapping("/users")
    public ListResponseDTO<UserPreviewDTO> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "${app.pagination.default-limit:20}") int limit) {
        return userService.list(page, limit);
    }

    @GetMapping("/users/{id}")
    public UserResponseDTO get(@PathVariable Long id) {
        return userService.get(id);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO create(@Valid @RequestBody UserRequestDTO body) {
        return userService.create(body);
    }

    @PatchMapping("/users/{id}")
    public UserResponseDTO update(@PathVariable Long id, @Valid @RequestBody UserRequestDTO body) {
        return userService.update(id, body);
    }

    @DeleteMapping("/users/{id}")
    public DeletedDTO delete(@PathVariable Long id) {
        return userService.delete(id);
    }
}
