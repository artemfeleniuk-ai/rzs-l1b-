package com.ua.vinylstore.repository;

import com.ua.vinylstore.domain.VinylRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers(disabledWithoutDocker = true)
class VinylRecordJpaRepositoryDataJpaTest {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("vinylstore")
            .withUsername("vinylstore")
            .withPassword("vinylstore");

    @Autowired private VinylRecordJpaRepository repository;
    @Autowired private TestEntityManager entityManager;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
        repository.flush();
    }

    @Test
    void searchFindsWholeWordsRanksRelevantResultsAndCombinesTerms() {
        entityManager.persist(record("Quantum Physics", "Rock"));
        entityManager.persist(record("Quantum Quantum Physics", "Rock"));
        entityManager.persist(record("Quantum Algorithms", "Rock"));
        entityManager.persist(record("Quantumized Physics", "Rock"));
        entityManager.flush();

        Page<VinylRecord> oneWord = repository.searchFullText("quantum", PageRequest.of(0, 10));
        assertThat(oneWord.getTotalElements()).isEqualTo(3);
        assertThat(oneWord.getContent()).extracting(VinylRecord::getAlbumTitle)
                .containsExactly("Quantum Quantum Physics", "Quantum Physics", "Quantum Algorithms");
        assertThat(oneWord.getContent()).extracting(VinylRecord::getAlbumTitle)
                .doesNotContain("Quantumized Physics");

        Page<VinylRecord> twoWords = repository.searchFullText("quantum physics", PageRequest.of(0, 10));
        assertThat(twoWords.getTotalElements()).isEqualTo(2);
        assertThat(twoWords.getContent()).extracting(VinylRecord::getAlbumTitle)
                .contains("Quantum Quantum Physics", "Quantum Physics");
    }

    @Test
    void pageReturnsRequestedSizeMetadataAndSort() {
        for (int i = 24; i >= 0; i--) {
            entityManager.persist(record("Subject %02d".formatted(i), "Paging"));
        }
        entityManager.flush();

        Page<VinylRecord> first = repository.findAll(PageRequest.of(0, 10, Sort.by("albumTitle").ascending()));
        Page<VinylRecord> second = repository.findAll(PageRequest.of(1, 10, Sort.by("albumTitle").ascending()));

        assertThat(first.getContent()).hasSize(10);
        assertThat(first.getTotalElements()).isEqualTo(25);
        assertThat(first.getTotalPages()).isEqualTo(3);
        assertThat(first.getContent().getFirst().getAlbumTitle()).isEqualTo("Subject 00");
        assertThat(second.getContent()).hasSize(10);
        assertThat(second.getContent().getFirst().getAlbumTitle()).isEqualTo("Subject 10");
    }

    @Test
    void derivedFilterFindsGenreIgnoringCase() {
        entityManager.persist(record("Progressive Night", "Progressive Rock"));
        entityManager.persist(record("Linear Algebra", "Mathematics"));
        entityManager.flush();

        List<VinylRecord> results = repository.findByGenreContainingIgnoreCase(
                "rock", PageRequest.of(0, 10)).getContent();

        assertThat(results).extracting(VinylRecord::getAlbumTitle).containsExactly("Progressive Night");
    }

    private VinylRecord record(String albumTitle, String genre) {
        return new VinylRecord(null, albumTitle, "Test Artist", "Test Label",
                new BigDecimal("10.00"), 2000, genre, 40, null, null);
    }
}
