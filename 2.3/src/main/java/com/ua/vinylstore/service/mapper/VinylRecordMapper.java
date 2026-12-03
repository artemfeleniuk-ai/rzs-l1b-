package com.ua.vinylstore.service.mapper;

import com.ua.vinylstore.domain.VinylRecord;
import com.ua.vinylstore.web.dto.VinylCardDto;
import com.ua.vinylstore.web.dto.VinylDetailDto;
import com.ua.vinylstore.web.dto.VinylRecordRequest;
import org.springframework.stereotype.Component;

@Component
public class VinylRecordMapper {
    public VinylCardDto toCard(VinylRecord r) {
        return new VinylCardDto(r.getId(), r.getAlbumTitle(), r.getArtist(), r.getReleaseYear(),
                r.getGenre(), r.getPrice(), r.getCoverUrl());
    }

    public VinylDetailDto toDetail(VinylRecord r) {
        return new VinylDetailDto(r.getId(), r.getAlbumTitle(), r.getArtist(), r.getLabel(),
                r.getPrice(), r.getReleaseYear(), r.getGenre(), r.getDurationMinutes(),
                r.getCoverUrl(), r.getDescription());
    }

    public VinylRecord toDomain(VinylRecordRequest r) {
        return new VinylRecord(null, r.albumTitle(), r.artist(), r.label(), r.price(),
                r.releaseYear(), r.genre(), r.durationMinutes(), r.coverUrl(), r.description());
    }
}
