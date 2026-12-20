package com.devops.tp1.service;

import com.devops.tp1.dao.EvaluationRepository;
import com.devops.tp1.dao.ModelRepository;
import com.devops.tp1.dao.UserRepository;
import com.devops.tp1.dto.DeletedDTO;
import com.devops.tp1.dto.EvaluationCreateDTO;
import com.devops.tp1.dto.EvaluationDTO;
import com.devops.tp1.dto.ListResponseDTO;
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

import java.util.List;

@Service
@Transactional
public class EvaluationService {

    private final EvaluationRepository evaluationRepository;
    private final UserRepository userRepository;
    private final ModelRepository modelRepository;

    @Value("${app.pagination.max-limit:100}")
    private int maxLimit;

    public EvaluationService(EvaluationRepository evaluationRepository, UserRepository userRepository,
                             ModelRepository modelRepository) {
        this.evaluationRepository = evaluationRepository;
        this.userRepository = userRepository;
        this.modelRepository = modelRepository;
    }

    @Transactional(readOnly = true)
    public ListResponseDTO<EvaluationDTO> list(int page, int limit) {
        Page<Evaluation> result = evaluationRepository.findAll(
                ApiSupport.pageable(page, limit, maxLimit, "publishDate"));
        return response(result, page, limit);
    }

    @Transactional(readOnly = true)
    public ListResponseDTO<EvaluationDTO> listByModel(long modelId, int page, int limit) {
        if (!modelRepository.existsById(modelId)) {
            throw ApiException.notFound("Model", String.valueOf(modelId));
        }
        Page<Evaluation> result = evaluationRepository.findByModelId(modelId,
                ApiSupport.pageable(page, limit, maxLimit, "publishDate"));
        return response(result, page, limit);
    }

    @Transactional(readOnly = true)
    public ListResponseDTO<EvaluationDTO> listByUser(long userId, int page, int limit) {
        if (!userRepository.existsById(userId)) {
            throw ApiException.notFound("User", String.valueOf(userId));
        }
        Page<Evaluation> result = evaluationRepository.findByAuthorId(userId,
                ApiSupport.pageable(page, limit, maxLimit, "publishDate"));
        return response(result, page, limit);
    }

    public EvaluationDTO create(EvaluationCreateDTO dto) {
        ApiSupport.validateMetricValue(dto.metric(), dto.value());
        long authorId = ApiSupport.parseBodyId(dto.author(), "author");
        long modelId = ApiSupport.parseBodyId(dto.model(), "model");

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> ApiException.notFound("User", dto.author()));
        Model model = modelRepository.findById(modelId)
                .orElseThrow(() -> ApiException.notFound("Model", dto.model()));

        Evaluation evaluation = new Evaluation();
        evaluation.setMetric(dto.metric());
        evaluation.setValue(dto.value());
        evaluation.setDatasetName(dto.datasetName());
        evaluation.setComment(dto.comment());
        evaluation.setAuthor(author);
        evaluation.setModel(model);
        return DtoMapper.evaluation(evaluationRepository.saveAndFlush(evaluation));
    }

    public DeletedDTO delete(long id) {
        Evaluation evaluation = evaluationRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Evaluation", String.valueOf(id)));
        evaluationRepository.delete(evaluation);
        evaluationRepository.flush();
        return new DeletedDTO(DtoMapper.id(id));
    }

    private ListResponseDTO<EvaluationDTO> response(Page<Evaluation> page, int pageNumber, int limit) {
        List<EvaluationDTO> data = page.getContent().stream().map(DtoMapper::evaluation).toList();
        return new ListResponseDTO<>(data, page.getTotalElements(), pageNumber, limit);
    }
}
