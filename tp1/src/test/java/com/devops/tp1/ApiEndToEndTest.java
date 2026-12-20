package com.devops.tp1;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Exercises every feature and every documented error code against the seeded database. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional // each test rolls back its writes: the seeded dataset stays identical
class ApiEndToEndTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void infoEndpointExposesDeployedVersion() throws Exception {
        mvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.application").value("ML Model Registry"))
                .andExpect(jsonPath("$.version").isString())
                .andExpect(jsonPath("$.database").exists());
    }

    @Test
    void usersListIsPaginatedAndSortedByRegistrationDateDesc() throws Exception {
        mvc.perform(get("/api/users").param("page", "0").param("limit", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(5))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.limit").value(2))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].lastName").value("Bouchard"))
                .andExpect(jsonPath("$.data[0].email").doesNotExist())
                .andExpect(jsonPath("$.data[0].picture").exists());
    }

    @Test
    void userByIdReturnsTheFullRepresentation() throws Exception {
        mvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.email").value("alice.martin@datalab.ma"))
                .andExpect(jsonPath("$.location.timezone").value("+1:00"))
                .andExpect(jsonPath("$.registerDate").exists());
    }

    @Test
    void userCreateUpdateDeleteAndEmailIsReadOnlyOnUpdate() throws Exception {
        String body = """
                {"firstName":"Test","lastName":"Utilisateur","email":"test.user@exemple.ma",
                 "organization":"Equipe Qualite","dateOfBirth":"1999-01-01",
                 "location":{"street":"1 Rue Test","city":"Rabat","state":"Rabat","country":"Morocco","timezone":"+1:00"}}
                """;
        String id = create("/api/users", body);
        assertThat(id).isNotBlank();

        mvc.perform(patch("/api/users/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Modifie\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Modifie"))
                .andExpect(jsonPath("$.email").value("test.user@exemple.ma"));

        mvc.perform(patch("/api/users/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"autre@exemple.ma\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BODY_NOT_VALID"));

        mvc.perform(delete("/api/users/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mvc.perform(get("/api/users/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void modelsListRelationsAndFilters() throws Exception {
        mvc.perform(get("/api/models").param("limit", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(8))
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].owner.id").exists())
                .andExpect(jsonPath("$.data[0].artifactUrl").doesNotExist());

        mvc.perform(get("/api/users/1/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));

        mvc.perform(get("/api/tags/nlp/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));

        mvc.perform(get("/api/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.total").value(15));

        mvc.perform(get("/api/models/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.artifactUrl").exists())
                .andExpect(jsonPath("$.description")
                        .value("Fine-tuned BERT classifier for French product reviews"));
    }

    @Test
    void modelCreateUpdateDeleteAndOwnerIsReadOnly() throws Exception {
        String body = """
                {"name":"Modele Test","description":"Un modele de test pour la regression",
                 "framework":"sklearn","version":"1.0.0",
                 "artifactUrl":"https://artifacts.exemple.fr/modele.zip",
                 "tags":["test","demo"],"owner":"1"}
                """;
        String id = create("/api/models", body);

        mvc.perform(get("/api/models/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.downloads").value(0))
                .andExpect(jsonPath("$.owner.id").value("1"));

        mvc.perform(patch("/api/models/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"downloads\":12,\"tags\":[\"demo\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.downloads").value(12))
                .andExpect(jsonPath("$.tags.length()").value(1));

        mvc.perform(patch("/api/models/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"owner\":\"2\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BODY_NOT_VALID"));

        mvc.perform(delete("/api/models/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void evaluationsListsCreationValidationAndDeletion() throws Exception {
        mvc.perform(get("/api/evaluations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(12));
        mvc.perform(get("/api/models/1/evaluations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));
        mvc.perform(get("/api/users/1/evaluations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3));

        String body = """
                {"metric":"accuracy","value":0.87,"datasetName":"jeu-test-2026",
                 "comment":"Resultat conforme","author":"1","model":"1"}
                """;
        String id = create("/api/evaluations", body);
        mvc.perform(get("/api/evaluations").param("limit", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].author.firstName").value("Alice"))
                .andExpect(jsonPath("$.data[0].model").value("1"));

        mvc.perform(post("/api/evaluations").contentType(MediaType.APPLICATION_JSON)
                        .content(body.replace("0.87", "1.5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BODY_NOT_VALID"));

        mvc.perform(post("/api/evaluations").contentType(MediaType.APPLICATION_JSON)
                        .content(body.replace("\"model\":\"1\"", "\"model\":\"9999\"")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));

        mvc.perform(delete("/api/evaluations/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void deletingAUserCascadesToHisModelsAndEvaluations() throws Exception {
        String userId = create("/api/users", """
                {"firstName":"Cascade","lastName":"Testing","email":"cascade@exemple.ma"}
                """);
        String modelId = create("/api/models", """
                {"name":"Modele Cascade","description":"Modele ephemeral pour le test de cascade",
                 "framework":"other","version":"0.0.1","owner":"%s"}
                """.formatted(userId));
        String evaluationId = create("/api/evaluations", """
                {"metric":"rmse","value":0.4,"datasetName":"cascade-test",
                 "author":"%s","model":"%s"}
                """.formatted(userId, modelId));

        mvc.perform(delete("/api/users/" + userId))
                .andExpect(status().isOk());
        mvc.perform(get("/api/models/" + modelId))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/evaluations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(12))
                .andExpect(jsonPath("$.data[?(@.id == '" + evaluationId + "')]").doesNotExist());
    }

    @Test
    void documentedErrorCodesAreReturned() throws Exception {
        mvc.perform(get("/api/users/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMS_NOT_VALID"));
        mvc.perform(get("/api/users").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PARAMS_NOT_VALID"));
        mvc.perform(get("/api/models/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        mvc.perform(get("/api/route-inexistante"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PATH_NOT_FOUND"));
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BODY_NOT_VALID"));
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Aa\",\"lastName\":\"Bb\",\"email\":\"pas-un-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BODY_NOT_VALID"))
                .andExpect(jsonPath("$.details[0].field").value("email"));
        mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Aa\",\"lastName\":\"Bb\",\"email\":\"a@b.ma\",\"cleInconnue\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BODY_NOT_VALID"));
    }

    private String create(String path, String body) throws Exception {
        MvcResult result = mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = mapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asText();
    }
}
