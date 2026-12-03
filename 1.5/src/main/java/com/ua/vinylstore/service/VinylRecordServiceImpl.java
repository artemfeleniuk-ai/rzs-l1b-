package com.ua.vinylstore.service;

import com.ua.vinylstore.domain.VinylRecord;
import com.ua.vinylstore.exception.VinylRecordNotFoundException;
import com.ua.vinylstore.repository.VinylRecordRepository;
import com.ua.vinylstore.service.mapper.VinylRecordMapper;
import com.ua.vinylstore.web.dto.VinylCardDto;
import com.ua.vinylstore.web.dto.VinylDetailDto;
import com.ua.vinylstore.web.dto.VinylRecordRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class VinylRecordServiceImpl implements VinylRecordService {
    private final VinylRecordRepository repository;
    private final VinylRecordMapper mapper;

    public VinylRecordServiceImpl(VinylRecordRepository repository, VinylRecordMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }
    @Override public List<VinylCardDto> findAll(String genre) {
        return repository.findAll().stream()
                .filter(r -> genre == null || r.getGenre().equalsIgnoreCase(genre.trim()))
                .map(mapper::toCard).toList();
    }
    @Override public VinylDetailDto findById(Long id) { return mapper.toDetail(require(id)); }
    @Override public VinylDetailDto create(VinylRecordRequest request) {
        return mapper.toDetail(repository.save(mapper.toDomain(request)));
    }
    @Override public VinylDetailDto update(Long id, VinylRecordRequest request) {
        require(id);
        VinylRecord updated = mapper.toDomain(request);
        updated.setId(id);
        return mapper.toDetail(repository.save(updated));
    }
    @Override public void delete(Long id) {
        if (!repository.deleteById(id)) throw new VinylRecordNotFoundException(id);
    }
    private VinylRecord require(Long id) {
        return repository.findById(id).orElseThrow(() -> new VinylRecordNotFoundException(id));
    }
}
