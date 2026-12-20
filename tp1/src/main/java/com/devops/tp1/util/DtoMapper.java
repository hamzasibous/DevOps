package com.devops.tp1.util;

import com.devops.tp1.dto.EvaluationDTO;
import com.devops.tp1.dto.ModelDTO;
import com.devops.tp1.dto.ModelPreviewDTO;
import com.devops.tp1.dto.UserPreviewDTO;
import com.devops.tp1.dto.UserResponseDTO;
import com.devops.tp1.model.Evaluation;
import com.devops.tp1.model.Model;
import com.devops.tp1.model.User;

/** Maps JPA entities to the public DTOs (no entity is ever returned by a controller). */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static String id(Long id) {
        return id == null ? null : id.toString();
    }

    public static UserPreviewDTO userPreview(User user) {
        if (user == null) {
            return null;
        }
        return new UserPreviewDTO(id(user.getId()), user.getTitle(), user.getFirstName(),
                user.getLastName(), user.getPicture());
    }

    public static UserResponseDTO userFull(User user) {
        return new UserResponseDTO(id(user.getId()), user.getTitle(), user.getFirstName(),
                user.getLastName(), user.getEmail(), user.getOrganization(), user.getDateOfBirth(),
                ApiSupport.iso(user.getRegisterDate()), user.getPhone(), user.getPicture(),
                user.getLocation());
    }

    public static ModelDTO modelFull(Model model) {
        return new ModelDTO(id(model.getId()), model.getName(), model.getDescription(),
                model.getFramework(), model.getVersion(), model.getArtifactUrl(), model.getDownloads(),
                model.getTags(), ApiSupport.iso(model.getPublishDate()), userPreview(model.getOwner()));
    }

    public static ModelPreviewDTO modelPreview(Model model) {
        return new ModelPreviewDTO(id(model.getId()), model.getName(),
                ApiSupport.preview(model.getDescription()), model.getFramework(), model.getVersion(),
                model.getDownloads(), model.getTags(), ApiSupport.iso(model.getPublishDate()),
                userPreview(model.getOwner()));
    }

    public static EvaluationDTO evaluation(Evaluation evaluation) {
        return new EvaluationDTO(id(evaluation.getId()), evaluation.getMetric(), evaluation.getValue(),
                evaluation.getDatasetName(), evaluation.getComment(), userPreview(evaluation.getAuthor()),
                id(evaluation.getModel().getId()), ApiSupport.iso(evaluation.getPublishDate()));
    }
}
