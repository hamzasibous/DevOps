package com.devops.tp1.service;

import com.devops.tp1.dao.EvaluationRepository;
import com.devops.tp1.dao.ModelRepository;
import com.devops.tp1.dao.UserRepository;
import com.devops.tp1.dto.DeletedDTO;
import com.devops.tp1.dto.ListResponseDTO;
import com.devops.tp1.dto.UserPreviewDTO;
import com.devops.tp1.dto.UserRequestDTO;
import com.devops.tp1.dto.UserResponseDTO;
import com.devops.tp1.exception.ApiException;
import com.devops.tp1.model.Evaluation;
import com.devops.tp1.model.Model;
import com.devops.tp1.model.User;
import com.devops.tp1.util.ApiSupport;
import com.devops.tp1.util.DtoMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final ModelRepository modelRepository;
    private final EvaluationRepository evaluationRepository;

    @Value("${app.pagination.max-limit:100}")
    private int maxLimit;

    public UserService(UserRepository userRepository, ModelRepository modelRepository,
                       EvaluationRepository evaluationRepository) {
        this.userRepository = userRepository;
        this.modelRepository = modelRepository;
        this.evaluationRepository = evaluationRepository;
    }

    @Transactional(readOnly = true)
    public ListResponseDTO<UserPreviewDTO> list(int page, int limit) {
        Page<User> result = userRepository.findAll(
                ApiSupport.pageable(page, limit, maxLimit, "registerDate"));
        List<UserPreviewDTO> data = result.getContent().stream().map(DtoMapper::userPreview).toList();
        return new ListResponseDTO<>(data, result.getTotalElements(), page, limit);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO get(long id) {
        return DtoMapper.userFull(findOrThrow(id));
    }

    public UserResponseDTO create(UserRequestDTO dto) {
        requireText(dto.firstName(), "firstName");
        requireText(dto.lastName(), "lastName");
        requireText(dto.email(), "email");
        ApiSupport.validateDateOfBirth(dto.dateOfBirth());
        ApiSupport.validateTimezone(dto.location());
        checkEmailAvailable(dto.email(), null);

        User user = new User();
        apply(dto, user);
        user.setEmail(dto.email());
        userRepository.saveAndFlush(user);

        // The picture URL depends on the generated id, so it is set after the first insert.
        user.generatePicture();
        return DtoMapper.userFull(userRepository.saveAndFlush(user));
    }

    public UserResponseDTO update(long id, UserRequestDTO dto) {
        User user = findOrThrow(id);
        if (dto.email() != null) {
            throw ApiException.body("email", "email cannot be modified");
        }
        ApiSupport.validateDateOfBirth(dto.dateOfBirth());
        ApiSupport.validateTimezone(dto.location());
        apply(dto, user);
        checkEmailAvailable(user.getEmail(), id);
        return DtoMapper.userFull(userRepository.saveAndFlush(user));
    }

    /**
     * Deleting a user cascades to everything that would become an orphan:
     * his/her models, the evaluations authored by the user and the evaluations
     * published on his/her models. Referential integrity is preserved.
     */
    public DeletedDTO delete(long id) {
        User user = findOrThrow(id);

        List<Model> ownedModels = modelRepository.findByOwnerId(id);
        Map<Long, Evaluation> toDelete = new LinkedHashMap<>();
        evaluationRepository.findByAuthorId(id).forEach(e -> toDelete.put(e.getId(), e));
        evaluationRepository.findByModelOwnerId(id).forEach(e -> toDelete.put(e.getId(), e));

        if (!toDelete.isEmpty()) {
            evaluationRepository.deleteAll(toDelete.values());
            evaluationRepository.flush();
        }
        if (!ownedModels.isEmpty()) {
            modelRepository.deleteAll(ownedModels);
            modelRepository.flush();
        }
        userRepository.delete(user);
        userRepository.flush();
        return new DeletedDTO(DtoMapper.id(id));
    }

    private User findOrThrow(long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("User", String.valueOf(id)));
    }

    private void checkEmailAvailable(String email, Long currentId) {
        if (email == null) {
            return;
        }
        userRepository.findByEmail(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw ApiException.body("email", "email is already used");
            }
        });
    }

    private void apply(UserRequestDTO dto, User user) {
        if (dto.title() != null) {
            user.setTitle(dto.title());
        }
        if (dto.firstName() != null) {
            user.setFirstName(dto.firstName());
        }
        if (dto.lastName() != null) {
            user.setLastName(dto.lastName());
        }
        if (dto.organization() != null) {
            user.setOrganization(dto.organization());
        }
        if (dto.dateOfBirth() != null) {
            user.setDateOfBirth(dto.dateOfBirth());
        }
        if (dto.phone() != null) {
            user.setPhone(dto.phone());
        }
        if (dto.location() != null) {
            user.setLocation(dto.location());
        }
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw ApiException.body(field, field + " is required");
        }
    }
}
