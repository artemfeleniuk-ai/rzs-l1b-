package com.ua.vinylstore;

import com.ua.vinylstore.domain.VinylRecord;
import com.ua.vinylstore.repository.VinylRecordJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class VinylRecordIntegrationTest extends AbstractPostgresIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private VinylRecordJpaRepository repository;

    @BeforeEach
    void cleanDatabase() { repository.deleteAll(); }

    @Test
    void crudWorksAgainstPostgres() throws Exception {
        String request = "{\"albumTitle\":\"Тестовий альбом\",\"artist\":\"Тестовий виконавець\",\"label\":\"Тестовий лейбл\",\"price\":1990.00,\"releaseYear\":1982,\"genre\":\"Pop\",\"durationMinutes\":42,\"coverUrl\":\"/covers/test.jpg\",\"description\":\"Опис\"}";
        String created = mockMvc.perform(post("/api/vinyl-records").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        long id = com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(created).get("id").asLong();

        mockMvc.perform(get("/api/vinyl-records/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.albumTitle").value("Тестовий альбом"));
        String updated = request.replace("Тестовий альбом", "Тестовий альбом 2");
        mockMvc.perform(put("/api/vinyl-records/{id}", id).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk()).andExpect(jsonPath("$.albumTitle").value("Тестовий альбом 2"));
        mockMvc.perform(delete("/api/vinyl-records/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/vinyl-records/{id}", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void pageReturnsMetadataAndSortsRows() throws Exception {
        for (int i = 24; i >= 0; i--) repository.save(record("Subject %02d".formatted(i), "Rock"));

        mockMvc.perform(get("/api/vinyl-records/page").param("page", "0").param("size", "10")
                        .param("sort", "albumTitle,asc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10)).andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.content[0].albumTitle").value("Subject 00"));

        mockMvc.perform(get("/api/vinyl-records/page").param("page", "1").param("size", "10")
                        .param("sort", "albumTitle,asc"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.content[0].albumTitle").value("Subject 10"));
    }

    @Test
    void pageCanFilterByGenre() throws Exception {
        repository.save(record("Jazz Album", "Jazz"));
        repository.save(record("Blues Album", "Blues"));

        mockMvc.perform(get("/api/vinyl-records/page").param("genre", "jazz").param("page", "0").param("size", "5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].albumTitle").value("Jazz Album"));
    }

    @Test
    void viewAndStoredFunctionAreExposedThroughApi() throws Exception {
        repository.save(record("Jazz One", "Jazz"));
        repository.save(record("Jazz Two", "Jazz"));

        mockMvc.perform(get("/api/vinyl-records/insights/catalog"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].albumTitle").value("Jazz One"));
        mockMvc.perform(get("/api/vinyl-records/insights/count").param("genre", "Jazz"))
                .andExpect(status().isOk()).andExpect(content().string("2"));
    }

    private VinylRecord record(String albumTitle, String genre) {
        return new VinylRecord(null, albumTitle, "Test Artist", "Test Label",
                new BigDecimal("10.00"), 2000, genre, 40, null, null);
    }
}
