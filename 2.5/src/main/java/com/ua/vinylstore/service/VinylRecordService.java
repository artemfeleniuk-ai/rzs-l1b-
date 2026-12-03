package com.ua.vinylstore.service;

import com.ua.vinylstore.web.dto.VinylCardDto;
import com.ua.vinylstore.web.dto.VinylCatalogDto;
import com.ua.vinylstore.web.dto.VinylDetailDto;
import com.ua.vinylstore.web.dto.VinylRecordRequest;
import com.ua.vinylstore.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface VinylRecordService {
    List<VinylCardDto> findAll(String genre);
    PageDto<VinylCardDto> findPage(String genre, Pageable pageable);
    PageDto<VinylCardDto> search(String query, Pageable pageable);
    List<VinylCatalogDto> findCatalogView();
    long countByGenre(String genre);
    VinylDetailDto findById(Long id);
    VinylDetailDto create(VinylRecordRequest request);
    VinylDetailDto update(Long id, VinylRecordRequest request);
    void delete(Long id);
}
