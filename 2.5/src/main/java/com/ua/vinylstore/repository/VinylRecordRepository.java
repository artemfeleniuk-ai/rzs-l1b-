package com.ua.vinylstore.repository;

import com.ua.vinylstore.domain.VinylRecord;
import com.ua.vinylstore.web.dto.VinylCatalogDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface VinylRecordRepository {
    List<VinylRecord> findAll();
    Page<VinylRecord> findAll(Pageable pageable);
    Page<VinylRecord> findByGenre(String genre, Pageable pageable);
    Page<VinylRecord> searchFullText(String query, Pageable pageable);
    List<VinylCatalogDto> findCatalogView();
    long countUsingGenreFunction(String genre);
    Optional<VinylRecord> findById(Long id);
    VinylRecord save(VinylRecord record);
    boolean deleteById(Long id);
}
