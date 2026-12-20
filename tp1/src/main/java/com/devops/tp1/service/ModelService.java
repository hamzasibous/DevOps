package com.devops.tp1.service;

import com.devops.tp1.dao.EvaluationRepository;
import com.devops.tp1.dao.ModelRepository;
import com.devops.tp1.dao.UserRepository;
import com.devops.tp1.dto.DeletedDTO;
import com.devops.tp1.dto.ListResponseDTO;
import com.devops.tp1.dto.ModelCreateDTO;
import com.devops.tp1.dto.ModelDTO;
import com.devops.tp1.dto.ModelPreviewDTO;
import com.devops.tp1.dto.ModelUpdateDTO;
import com.devops.tp1.exception.ApiException;
import com.devops.tp1.model.Model;
import com.devops.tp1.model.User;
import com.devops.tp1.util.ApiSupport;
import com.devops.tp1.util.DtoMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ModelService {

    private final ModelRepository modelRepository;
    private final UserRepository userRepository;
    private final EvaluationRepository evaluationRepository;

    @Value("${app.pagination.max-limit:100}")
    private int maxLimit;

    public ModelService(ModelRepository modelRepository, UserRepository userRepository,
                        EvaluationRepository evaluationRepository) {
        this.modelRepository = modelRepository;
        this.userRepository = userRepository;
        this.evaluationRepository = evaluationRepository;
    }

    @Transactional(readOnly = true)
    public ListResponseDTO<ModelPreviewDTO> list(int page, int limit) {
        Page<Model> result = modelRepository.findAll(
                ApiSupport.pageable(page, limit, maxLimit, "publishDate"));
        return response(result, page, limit);
    }

    @Transactional(readOnly = true)
    public ListResponseDTO<ModelPreviewDTO> listByUser(long userId, int page, int limit) {
        if (!userRepository.existsById(userId)) {
            throw ApiException.notFound("User", String.valueOf(userId));
        }
        Page<Model> result = modelRepository.findByOwnerId(userId,
                ApiSupport.pageable(page, limit, maxLimit, "publishDate"));
        return response(result, page, limit);
    }

    @Transactional(readOnly = true)
    public ListResponseDTO<ModelPreviewDTO> listByTag(String tag, int page, int limit) {
        if (tag == null || tag.isBlank()) {
            throw ApiException.params("tag must not be empty");
        }
        Page<Model> result = modelRepository.findByTag(tag,
                ApiSupport.pageable(page, limit, maxLimit, "publishDate"));
        return response(result, page, limit);
    }

    @Transactional(readOnly = true)
    public ModelDTO get(long id) {
        return DtoMapper.modelFull(findOrThrow(id));
    }

    public ModelDTO create(ModelCreateDTO dto) {
        long ownerId = ApiSupport.parseBodyId(dto.owner(), "owner");
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> ApiException.notFound("User", dto.owner()));

        Model model = new Model();
        model.setName(dto.name());
        model.setDescription(dto.description());
        model.setFramework(dto.framework());
        model.setVersion(dto.version());
        model.setArtifactUrl(dto.artifactUrl());
        model.setDownloads(dto.downloads() == null ? 0 : dto.downloads());
        model.setTags(dto.tags() == null ? new ArrayList<>() : new ArrayList<>(dto.tags()));
        model.setOwner(owner);
        return DtoMapper.modelFull(modelRepository.saveAndFlush(model));
    }

    public ModelDTO update(long id, ModelUpdateDTO dto) {
        Model model = findOrThrow(id);
        if (dto.name() != null) {
            model.setName(dto.name());
        }
        if (dto.description() != null) {
            model.setDescription(dto.description());
        }
        if (dto.framework() != null) {
            model.setFramework(dto.framework());
        }
        if (dto.version() != null) {
            model.setVersion(dto.version());
        }
        if (dto.artifactUrl() != null) {
            model.setArtifactUrl(dto.artifactUrl());
        }
        if (dto.downloads() != null) {
            model.setDownloads(dto.downloads());
        }
        if (dto.tags() != null) {
            model.setTags(new ArrayList<>(dto.tags()));
        }
        return DtoMapper.modelFull(modelRepository.saveAndFlush(model));
    }

    /** Deleting a model also deletes its evaluations (an evaluation cannot reference a missing model). */
    public DeletedDTO delete(long id) {
        Model model = findOrThrow(id);
        var evaluations = evaluationRepository.findByModelId(id);
        if (!evaluations.isEmpty()) {
            evaluationRepository.deleteAll(evaluations);
            evaluationRepository.flush();
        }
        modelRepository.delete(model);
        modelRepository.flush();
        return new DeletedDTO(DtoMapper.id(id));
    }

    private Model findOrThrow(long id) {
        return modelRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Model", String.valueOf(id)));
    }

    private ListResponseDTO<ModelPreviewDTO> response(Page<Model> page, int pageNumber, int limit) {
        List<ModelPreviewDTO> data = page.getContent().stream().map(DtoMapper::modelPreview).toList();
        return new ListResponseDTO<>(data, page.getTotalElements(), pageNumber, limit);
    }
}
