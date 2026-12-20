package com.devops.tp1.service;

import com.devops.tp1.dao.ModelRepository;
import com.devops.tp1.dto.ListResponseDTO;
import com.devops.tp1.util.ApiSupport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TagService {

    private final ModelRepository modelRepository;

    @Value("${app.pagination.max-limit:100}")
    private int maxLimit;

    public TagService(ModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    public ListResponseDTO<String> list(int page, int limit) {
        ApiSupport.pageable(page, limit, maxLimit, "id"); // validates page and limit
        List<String> tags = modelRepository.findAllTags();
        int from = Math.min(page * limit, tags.size());
        int to = Math.min(from + limit, tags.size());
        return new ListResponseDTO<>(tags.subList(from, to), tags.size(), page, limit);
    }
}
