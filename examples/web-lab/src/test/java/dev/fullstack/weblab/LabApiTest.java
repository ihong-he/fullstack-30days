package dev.fullstack.weblab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LabApiTest {
    @Autowired MockMvc mvc;

    @Test
    void readsHelloAndTheSeedPurchase() throws Exception {
        mvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello Java"));

        mvc.perform(get("/api/purchases/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value("39.80"))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    void createsThenFiltersARequest() throws Exception {
        mvc.perform(post("/api/purchases").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"冻存盒","amount":"26.80"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.amount").value("26.80"));

        mvc.perform(get("/api/purchases").param("status", "DRAFT").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].status").value("DRAFT"))
                .andExpect(jsonPath("$.page").value(1));
    }

    @Test
    void returnsActionableErrors() throws Exception {
        mvc.perform(post("/api/purchases").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","amount":"0.00"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fields.title").exists())
                .andExpect(jsonPath("$.fields.amount").exists());

        mvc.perform(get("/api/purchases").param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        mvc.perform(get("/api/purchases/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PURCHASE_NOT_FOUND"));
    }
}
