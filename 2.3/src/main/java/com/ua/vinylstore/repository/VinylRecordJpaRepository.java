package com.ua.vinylstore.repository;

import com.ua.vinylstore.domain.VinylRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface VinylRecordJpaRepository extends JpaRepository<VinylRecord, Long> {
    org.springframework.data.domain.Page<VinylRecord> findByGenreContainingIgnoreCase(
            String genre, org.springframework.data.domain.Pageable pageable);

    @Query(value = "select id, album_title as \"albumTitle\", artist, genre, price "
            + "from vinyl_catalog_view order by id", nativeQuery = true)
    List<CatalogProjection> findCatalogView();

    @Query(value = "select count_vinyl_records_by_genre(:genre)", nativeQuery = true)
    long countUsingGenreFunction(@Param("genre") String genre);

    interface CatalogProjection {
        Long getId();
        String getAlbumTitle();
        String getArtist();
        String getGenre();
        BigDecimal getPrice();
    }
}
