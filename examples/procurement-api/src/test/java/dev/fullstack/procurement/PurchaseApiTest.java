package dev.fullstack.procurement;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PurchaseApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcClient jdbc;
    private final List<Long> createdIds = new ArrayList<>();

    @AfterEach
    void removeTestRows() {
        for (long id : createdIds) {
            jdbc.sql("DELETE FROM purchase_transition WHERE purchase_id = :id").param("id", id).update();
            jdbc.sql("DELETE FROM purchase_request WHERE id = :id").param("id", id).update();
        }
    }

    @Test
    void validatesBodiesAndPaginationAndReportsMissingResource() throws Exception {
        mvc.perform(post("/api/purchases").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","amount":"0.00"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fields.title").exists())
                .andExpect(jsonPath("$.fields.amount").exists());

        mvc.perform(get("/api/purchases").param("size", "101"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/purchases/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    void createsAndApprovesARequestWithHistory() throws Exception {
        long id = createPurchase();
        mvc.perform(get("/api/purchases/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("离心管"));
        mvc.perform(get("/api/purchases").param("status", "DRAFT").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].status").value("DRAFT"))
                .andExpect(jsonPath("$.page").value(1));

        assertEquals(409, changeStatus(id, "APPROVED", ""));
        assertEquals(200, changeStatus(id, "SUBMITTED", ""));
        assertEquals(400, changeStatus(id, "REJECTED", "   "));
        assertEquals(200, changeStatus(id, "APPROVED", "预算确认"));
        assertEquals(409, changeStatus(id, "APPROVED", "再次审批"));

        mvc.perform(get("/api/purchases/{id}/history", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].from").value("DRAFT"))
                .andExpect(jsonPath("$[1].to").value("APPROVED"))
                .andExpect(jsonPath("$[1].reason").value("预算确认"));
    }

    @Test
    void onlyOneConcurrentDecisionWins() throws Exception {
        long id = createPurchase();
        assertEquals(200, changeStatus(id, "SUBMITTED", ""));
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var approve = executor.submit(() -> {
                ready.countDown();
                assertTrue(start.await(10, TimeUnit.SECONDS));
                return changeStatus(id, "APPROVED", "通过");
            });
            var reject = executor.submit(() -> {
                ready.countDown();
                assertTrue(start.await(10, TimeUnit.SECONDS));
                return changeStatus(id, "REJECTED", "预算不足");
            });
            assertTrue(ready.await(10, TimeUnit.SECONDS));
            start.countDown();
            var codes = List.of(approve.get(15, TimeUnit.SECONDS), reject.get(15, TimeUnit.SECONDS));
            assertEquals(List.of(200, 409), codes.stream().sorted().toList());
        }
        mvc.perform(get("/api/purchases/{id}/history", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    private long createPurchase() throws Exception {
        var result = mvc.perform(post("/api/purchases").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"离心管","amount":"39.80"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.amount").value("39.80"))
                .andReturn();
        long id = mapper.readTree(result.getResponse().getContentAsString(StandardCharsets.UTF_8)).get("id").asLong();
        createdIds.add(id);
        return id;
    }

    private int changeStatus(long id, String target, String reason) throws Exception {
        var payload = mapper.createObjectNode().put("target", target).put("reason", reason);
        return mvc.perform(post("/api/purchases/{id}/transitions", id)
                        .contentType(MediaType.APPLICATION_JSON).content(payload.toString()))
                .andReturn().getResponse().getStatus();
    }
}
