package com.ua.vinylstore.service;

import com.ua.vinylstore.domain.VinylRecord;
import com.ua.vinylstore.exception.VinylRecordNotFoundException;
import com.ua.vinylstore.repository.VinylRecordRepository;
import com.ua.vinylstore.service.mapper.VinylRecordMapper;
import com.ua.vinylstore.web.dto.VinylDetailDto;
import com.ua.vinylstore.web.dto.VinylRecordRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class VinylRecordServiceImplTest {
    private final VinylRecordRepository repository = mock(VinylRecordRepository.class);
    private final VinylRecordMapper mapper = mock(VinylRecordMapper.class);
    private final VinylRecordService service = new VinylRecordServiceImpl(repository, mapper);

    @Test
    void findById_returnsDetails() {
        VinylRecord record = new VinylRecord(7L, "Kind of Blue", "Miles Davis", "Columbia Records",
                new BigDecimal("1650.00"), 1959, "Jazz", 45, "/covers/kind-of-blue.jpg", "Опис");
        VinylDetailDto dto = new VinylDetailDto(7L, "Kind of Blue", "Miles Davis", "Columbia Records",
                new BigDecimal("1650.00"), 1959, "Jazz", 45, "/covers/kind-of-blue.jpg", "Опис");
        when(repository.findById(7L)).thenReturn(Optional.of(record));
        when(mapper.toDetail(record)).thenReturn(dto);

        assertThat(service.findById(7L)).isEqualTo(dto);
        verify(mapper).toDetail(record);
    }

    @Test
    void findById_throwsWhenMissing() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L)).isInstanceOf(VinylRecordNotFoundException.class);
        verifyNoInteractions(mapper);
    }

    @Test
    void create_savesAndReturnsAssignedId() {
        VinylRecordRequest request = new VinylRecordRequest("Kind of Blue", "Miles Davis", "Columbia Records",
                new BigDecimal("1650.00"), 1959, "Jazz", 45, "/covers/kind-of-blue.jpg", "Опис");
        VinylRecord unsaved = new VinylRecord(null, request.albumTitle(), request.artist(), request.label(),
                request.price(), request.releaseYear(), request.genre(), request.durationMinutes(),
                request.coverUrl(), request.description());
        VinylRecord saved = new VinylRecord(12L, request.albumTitle(), request.artist(), request.label(),
                request.price(), request.releaseYear(), request.genre(), request.durationMinutes(),
                request.coverUrl(), request.description());
        VinylDetailDto dto = new VinylDetailDto(12L, request.albumTitle(), request.artist(), request.label(),
                request.price(), request.releaseYear(), request.genre(), request.durationMinutes(),
                request.coverUrl(), request.description());
        when(mapper.toDomain(request)).thenReturn(unsaved);
        when(repository.save(unsaved)).thenReturn(saved);
        when(mapper.toDetail(saved)).thenReturn(dto);

        VinylDetailDto result = service.create(request);
        assertThat(result).isEqualTo(dto);
        assertThat(result.id()).isEqualTo(12L);
        verify(repository).save(unsaved);
    }
}
