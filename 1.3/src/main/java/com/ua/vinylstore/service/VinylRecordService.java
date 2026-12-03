package com.ua.vinylstore.service;

import com.ua.vinylstore.web.dto.VinylCardDto;
import com.ua.vinylstore.web.dto.VinylDetailDto;
import com.ua.vinylstore.web.dto.VinylRecordRequest;
import java.util.List;

public interface VinylRecordService {
    List<VinylCardDto> findAll(String genre);
    VinylDetailDto findById(Long id);
    VinylDetailDto create(VinylRecordRequest request);
    VinylDetailDto update(Long id, VinylRecordRequest request);
    void delete(Long id);
}
