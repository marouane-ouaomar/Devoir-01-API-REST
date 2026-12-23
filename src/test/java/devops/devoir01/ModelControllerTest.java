package devops.devoir01;

import devops.devoir01.dao.UserDao;
import devops.devoir01.model.UserFull;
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
class ModelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDao userDao;

    @Test
    void listModelsWithCustomLimit() throws Exception {
        mockMvc.perform(get("/model").param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.limit").value(5));
    }

    @Test
    void createModelAndFindItByTag() throws Exception {
        UserFull owner = new UserFull();
        owner.setFirstName("Sara");
        owner.setLastName("Amrani");
        owner.setEmail("owner@example.com");
        userDao.save(owner);

        mockMvc.perform(post("/model")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "name":"IrisClassifier", "framework":"sklearn", "version":"1.0",
                          "owner":"%s", "tags":["iris"]
                        }
                        """.formatted(owner.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.owner.id").value(owner.getId()));

        mockMvc.perform(get("/tag/iris/model"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("IrisClassifier"));
    }

    @Test
    void rejectModelWithoutOwner() throws Exception {
        mockMvc.perform(post("/model")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"IrisClassifier","framework":"sklearn","version":"1.0"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BODY_NOT_VALID"));
    }
}
