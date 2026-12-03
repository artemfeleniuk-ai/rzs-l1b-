package com.ua.vinylstore.web;

import com.ua.vinylstore.service.VinylRecordService;
import com.ua.vinylstore.web.dto.VinylCardDto;
import com.ua.vinylstore.web.dto.VinylCatalogDto;
import com.ua.vinylstore.web.dto.VinylDetailDto;
import com.ua.vinylstore.web.dto.VinylRecordRequest;
import com.ua.vinylstore.web.dto.PageDto;
import org.springframework.data.domain.Pageable;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vinyl-records")
public class VinylRecordController {
    private final VinylRecordService service;
    public VinylRecordController(VinylRecordService service) { this.service = service; }

    @GetMapping public List<VinylCardDto> list(@RequestParam(required = false) String genre) {
        return service.findAll(genre);
    }
    @GetMapping("/page") public PageDto<VinylCardDto> page(
            @RequestParam(required = false) String genre, Pageable pageable) {
        return service.findPage(genre, pageable);
    }
    @GetMapping("/search") public PageDto<VinylCardDto> search(
            @RequestParam String q, Pageable pageable) {
        return service.search(q, pageable);
    }
    @GetMapping("/insights/catalog") public List<VinylCatalogDto> catalog() {
        return service.findCatalogView();
    }
    @GetMapping("/insights/count") public long countByGenre(@RequestParam String genre) {
        return service.countByGenre(genre);
    }
    @GetMapping("/{id}") public VinylDetailDto getOne(@PathVariable Long id) { return service.findById(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public VinylDetailDto create(@Valid @RequestBody VinylRecordRequest request) { return service.create(request); }
    @PutMapping("/{id}")
    public VinylDetailDto update(@PathVariable Long id, @Valid @RequestBody VinylRecordRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
