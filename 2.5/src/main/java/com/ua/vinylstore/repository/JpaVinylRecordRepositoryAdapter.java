package com.ua.vinylstore.repository;

import com.ua.vinylstore.domain.VinylRecord;
import com.ua.vinylstore.web.dto.VinylCatalogDto;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaVinylRecordRepositoryAdapter implements VinylRecordRepository {
    private final VinylRecordJpaRepository jpa;

    public JpaVinylRecordRepositoryAdapter(VinylRecordJpaRepository jpa) { this.jpa = jpa; }
    @Override public List<VinylRecord> findAll() { return jpa.findAll(); }
    @Override public Page<VinylRecord> findAll(Pageable pageable) { return jpa.findAll(pageable); }
    @Override public Page<VinylRecord> findByGenre(String genre, Pageable pageable) {
        return jpa.findByGenreContainingIgnoreCase(genre, pageable);
    }
    @Override public Page<VinylRecord> searchFullText(String query, Pageable pageable) {
        return jpa.searchFullText(query, pageable);
    }
    @Override public List<VinylCatalogDto> findCatalogView() {
        return jpa.findCatalogView().stream().map(v -> new VinylCatalogDto(v.getId(), v.getAlbumTitle(),
                v.getArtist(), v.getGenre(), v.getPrice())).toList();
    }
    @Override public long countUsingGenreFunction(String genre) {
        return jpa.countUsingGenreFunction(genre);
    }
    @Override public Optional<VinylRecord> findById(Long id) { return jpa.findById(id); }
    @Override public VinylRecord save(VinylRecord record) { return jpa.save(record); }
    @Override public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) return false;
        jpa.deleteById(id);
        return true;
    }
}
