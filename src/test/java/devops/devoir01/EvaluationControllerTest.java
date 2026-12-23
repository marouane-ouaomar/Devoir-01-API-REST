package devops.devoir01;

import devops.devoir01.dao.ModelDao;
import devops.devoir01.dao.UserDao;
import devops.devoir01.model.Model;
import devops.devoir01.model.UserFull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EvaluationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ModelDao modelDao;

    private UserFull author;
    private Model model;

    @BeforeEach
    void prepareData() {
        author = new UserFull();
        author.setFirstName("Yassine");
        author.setLastName("Amrani");
        author.setEmail("author@example.com");
        userDao.save(author);

        model = new Model();
        model.setName("IrisClassifier");
        model.setFramework("sklearn");
        model.setVersion("1.0");
        model.setOwner(author);
        modelDao.save(model);
    }

    private String evaluation(double value) {
        return """
                {"author":"%s","model":"%s","metric":"accuracy","value":%s}
                """.formatted(author.getId(), model.getId(), value);
    }

    @Test
    void listEvaluations() throws Exception {
        mockMvc.perform(get("/evaluation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.page").value(0));
    }

    @Test
    void createEvaluation() throws Exception {
        mockMvc.perform(post("/evaluation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(evaluation(0.95)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.model").value(model.getId()))
                .andExpect(jsonPath("$.metric").value("accuracy"))
                .andExpect(jsonPath("$.value").value(0.95));
    }

    @Test
    void rejectAccuracyAboveOne() throws Exception {
        mockMvc.perform(post("/evaluation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(evaluation(1.2)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BODY_NOT_VALID"));
    }
}
