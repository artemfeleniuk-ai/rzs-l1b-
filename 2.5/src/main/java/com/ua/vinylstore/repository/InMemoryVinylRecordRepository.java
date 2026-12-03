package com.ua.vinylstore.repository;

import com.ua.vinylstore.domain.VinylRecord;
import com.ua.vinylstore.web.dto.VinylCatalogDto;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryVinylRecordRepository implements VinylRecordRepository {
    private final Map<Long, VinylRecord> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override public List<VinylRecord> findAll() { return new ArrayList<>(storage.values()); }
    @Override public Page<VinylRecord> findAll(Pageable pageable) {
        return new PageImpl<>(findAll().stream().sorted(java.util.Comparator.comparing(VinylRecord::getId))
                .skip(pageable.getOffset()).limit(pageable.getPageSize()).toList(), pageable, storage.size());
    }
    @Override public Page<VinylRecord> findByGenre(String genre, Pageable pageable) {
        List<VinylRecord> matches = findAll().stream()
                .filter(r -> r.getGenre().toLowerCase().contains(genre.toLowerCase())).toList();
        return new PageImpl<>(matches.stream().sorted(java.util.Comparator.comparing(VinylRecord::getId))
                .skip(pageable.getOffset()).limit(pageable.getPageSize()).toList(), pageable, matches.size());
    }
    @Override public Page<VinylRecord> searchFullText(String query, Pageable pageable) {
        java.util.Set<String> terms = java.util.Arrays.stream(query.toLowerCase().trim().split("\\s+"))
                .collect(java.util.stream.Collectors.toSet());
        List<VinylRecord> matches = findAll().stream().filter(r -> {
            String text = (r.getAlbumTitle() + " " + r.getArtist() + " " + r.getGenre() + " " + r.getLabel()).toLowerCase();
            return terms.stream().allMatch(term -> java.util.Arrays.asList(text.split("[^\\p{L}\\p{N}]+"))
                    .contains(term));
        }).toList();
        return new PageImpl<>(matches.stream().sorted(java.util.Comparator.comparing(VinylRecord::getId))
                .skip(pageable.getOffset()).limit(pageable.getPageSize()).toList(), pageable, matches.size());
    }
    @Override public List<VinylCatalogDto> findCatalogView() {
        return findAll().stream().map(r -> new VinylCatalogDto(r.getId(), r.getAlbumTitle(),
                r.getArtist(), r.getGenre(), r.getPrice())).toList();
    }
    @Override public long countUsingGenreFunction(String genre) {
        return findAll().stream().filter(r -> r.getGenre().equalsIgnoreCase(genre)).count();
    }
    @Override public Optional<VinylRecord> findById(Long id) { return Optional.ofNullable(storage.get(id)); }
    @Override public VinylRecord save(VinylRecord record) {
        if (record.getId() == null) record.setId(sequence.incrementAndGet());
        storage.put(record.getId(), record);
        return record;
    }
    @Override public boolean deleteById(Long id) { return storage.remove(id) != null; }
}
