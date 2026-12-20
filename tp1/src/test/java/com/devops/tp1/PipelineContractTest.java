package com.devops.tp1;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Contrats verifies par le pipeline apres chaque deploiement.
 *
 * Ces tests complements de {@link ApiEndToEndTest} se concentrent sur les points
 * observes par le job de deploiement : disponibilite de l'endpoint /api/info,
 * enveloppe de pagination et codes d'erreur des parametres.
 *
 * Auteure : Hanae El haddani (co-autrice : hamza sibous).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional // aucun test n'ecrit en base : le jeu de donnees reste stable
class PipelineContractTest {

    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("L'endpoint utilise par le pipeline expose une version semver")
    void infoEndpointIsStableEnoughForTheDeployJob() throws Exception {
        // Le job de deploiement lit ce JSON pour prouver quelle image est en ligne.
        mvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.application").value("ML Model Registry"))
                .andExpect(jsonPath("$.version").value(matchesPattern("\\d+\\.\\d+\\.\\d+")))
                .andExpect(jsonPath("$.database").value("H2 en memoire"));
    }

    @Test
    @DisplayName("Les listes respectent l'enveloppe documentee")
    void listEnveloppeIsDocumentedAndTotalIgnoresPagination() throws Exception {
        // total doit compter les elements avant pagination, pas la page courante.
        mvc.perform(get("/api/users").param("page", "0").param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(5))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.limit").value(2))
                .andExpect(jsonPath("$.data.length()").value(2));

        mvc.perform(get("/api/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(8));

        mvc.perform(get("/api/evaluations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(12));

        mvc.perform(get("/api/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(15));
    }

    @Test
    @DisplayName("Les relations imbriquees renvoient les bonnes collections")
    void nestedCollectionsAreAvailableForEveryParentResource() throws Exception {
        mvc.perform(get("/api/users/1/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));

        mvc.perform(get("/api/tags/nlp/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));

        mvc.perform(get("/api/models/1/evaluations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));

        mvc.perform(get("/api/users/1/evaluations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3));
    }

    @Test
    @DisplayName("Les bornes de pagination sont controlees cote serveur")
    void paginationBoundsAreRejectedWithParamsNotValid() throws Exception {
        // limit doit etre compris entre 1 et 100.
        mvc.perform(get("/api/users").param("limit", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMS_NOT_VALID"));

        mvc.perform(get("/api/users").param("limit", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMS_NOT_VALID"));

        // page ne peut pas etre negative.
        mvc.perform(get("/api/models").param("page", "-2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMS_NOT_VALID"));
    }

    @Test
    @DisplayName("Les identifiants non numeriques sont rejetes")
    void nonNumericIdentifiersAreRejectedBeforeAnyDatabaseLookup() throws Exception {
        mvc.perform(get("/api/users/pas-un-id"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMS_NOT_VALID"));

        mvc.perform(get("/api/models/abc/evaluations"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMS_NOT_VALID"));
    }

    @Test
    @DisplayName("Un chemin inconnu passe par le gestionnaire d'erreurs global")
    void unknownPathUsesTheGlobalErrorHandler() throws Exception {
        mvc.perform(get("/api/route-qui-nexiste-pas"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PATH_NOT_FOUND"))
                .andExpect(jsonPath("$.path").exists());
    }
}
