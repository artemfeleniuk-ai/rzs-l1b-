package com.ua.vinylstore.web;

import com.ua.vinylstore.exception.VinylRecordNotFoundException;
import com.ua.vinylstore.service.VinylRecordService;
import com.ua.vinylstore.web.dto.PageDto;
import com.ua.vinylstore.web.dto.VinylCardDto;
import com.ua.vinylstore.web.dto.VinylDetailDto;
import com.ua.vinylstore.web.dto.VinylRecordRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VinylRecordController.class)
class VinylRecordControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockBean private VinylRecordService service;

    @Test
    void list_returnsCardsAndSupportsGenreFilter() throws Exception {
        when(service.findAll("Jazz")).thenReturn(List.of(
                new VinylCardDto(1L, "Kind of Blue", "Miles Davis", 1959, "Jazz",
                        new BigDecimal("1650.00"), "/covers/kind-of-blue.jpg")));
        mockMvc.perform(get("/api/vinyl-records").param("genre", "Jazz"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].albumTitle").value("Kind of Blue"));
    }

    @Test
    void search_returnsMatchingPage() throws Exception {
        when(service.search(eq("miles davis"), any(Pageable.class))).thenReturn(new PageDto<>(
                List.of(new VinylCardDto(1L, "Kind of Blue", "Miles Davis", 1959, "Jazz",
                        new BigDecimal("1650.00"), "/covers/kind-of-blue.jpg")),
                0, 5, 1, 1));
        mockMvc.perform(get("/api/vinyl-records/search").param("q", "miles davis")
                        .param("page", "0").param("size", "5"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].albumTitle").value("Kind of Blue"));
    }

    @Test
    void getOne_returnsDetails() throws Exception {
        when(service.findById(1L)).thenReturn(detail(1L));
        mockMvc.perform(get("/api/vinyl-records/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.albumTitle").value("Kind of Blue"))
                .andExpect(jsonPath("$.genre").value("Jazz"));
    }

    @Test
    void getOne_missingReturnsStructured404() throws Exception {
        when(service.findById(999L)).thenThrow(new VinylRecordNotFoundException(999L));
        mockMvc.perform(get("/api/vinyl-records/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404)).andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Платівку з id=999 не знайдено"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void create_validRequestReturns201() throws Exception {
        when(service.create(any(VinylRecordRequest.class))).thenReturn(detail(8L));
        mockMvc.perform(post("/api/vinyl-records").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(8));
    }

    @Test
    void create_invalidRequestReturnsStructured400() throws Exception {
        mockMvc.perform(post("/api/vinyl-records").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"albumTitle\":\" \",\"artist\":\"\",\"label\":\"\",\"price\":0,\"releaseYear\":0,\"genre\":\"\",\"durationMinutes\":0}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.details").isArray()).andExpect(jsonPath("$.details.length()").value(7));
        verifyNoInteractions(service);
    }

    @Test
    void update_validRequestReturns200() throws Exception {
        when(service.update(eq(1L), any(VinylRecordRequest.class))).thenReturn(detail(1L));
        mockMvc.perform(put("/api/vinyl-records/1").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update_missingReturns404() throws Exception {
        when(service.update(eq(999L), any(VinylRecordRequest.class))).thenThrow(new VinylRecordNotFoundException(999L));
        mockMvc.perform(put("/api/vinyl-records/999").contentType(MediaType.APPLICATION_JSON).content(validJson()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/vinyl-records/1")).andExpect(status().isNoContent());
        verify(service).delete(1L);
    }

    @Test
    void delete_missingReturns404() throws Exception {
        doThrow(new VinylRecordNotFoundException(999L)).when(service).delete(999L);
        mockMvc.perform(delete("/api/vinyl-records/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private VinylDetailDto detail(Long id) {
        return new VinylDetailDto(id, "Kind of Blue", "Miles Davis", "Columbia Records",
                new BigDecimal("1650.00"), 1959, "Jazz", 45, "/covers/kind-of-blue.jpg", "Опис");
    }

    private String validJson() {
        return "{\"albumTitle\":\"Kind of Blue\",\"artist\":\"Miles Davis\",\"label\":\"Columbia Records\",\"price\":1650.00,\"releaseYear\":1959,\"genre\":\"Jazz\",\"durationMinutes\":45,\"coverUrl\":\"/covers/kind-of-blue.jpg\",\"description\":\"Опис\"}";
    }
}
