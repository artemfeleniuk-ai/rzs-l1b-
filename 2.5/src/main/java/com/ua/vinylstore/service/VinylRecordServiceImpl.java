package com.ua.vinylstore.service;

import com.ua.vinylstore.domain.VinylRecord;
import com.ua.vinylstore.exception.VinylRecordNotFoundException;
import com.ua.vinylstore.repository.VinylRecordRepository;
import com.ua.vinylstore.service.mapper.VinylRecordMapper;
import com.ua.vinylstore.web.dto.VinylCardDto;
import com.ua.vinylstore.web.dto.VinylCatalogDto;
import com.ua.vinylstore.web.dto.VinylDetailDto;
import com.ua.vinylstore.web.dto.VinylRecordRequest;
import com.ua.vinylstore.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    @Override public PageDto<VinylCardDto> findPage(String genre, Pageable pageable) {
        Page<VinylRecord> page = genre == null || genre.isBlank()
                ? repository.findAll(pageable)
                : repository.findByGenre(genre.trim(), pageable);
        return new PageDto<>(page.getContent().stream().map(mapper::toCard).toList(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
    @Override public PageDto<VinylCardDto> search(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return new PageDto<>(List.of(), pageable.getPageNumber(), pageable.getPageSize(), 0, 0);
        }
        Pageable relevancePage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.unsorted());
        Page<VinylRecord> page = repository.searchFullText(query.trim(), relevancePage);
        return new PageDto<>(page.getContent().stream().map(mapper::toCard).toList(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
    @Override public List<VinylCatalogDto> findCatalogView() { return repository.findCatalogView(); }
    @Override public long countByGenre(String genre) { return repository.countUsingGenreFunction(genre); }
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
