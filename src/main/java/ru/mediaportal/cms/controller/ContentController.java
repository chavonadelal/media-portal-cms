package ru.mediaportal.cms.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ru.mediaportal.cms.dto.ApiError;
import ru.mediaportal.cms.dto.ContentResponse;
import ru.mediaportal.cms.service.ContentService;
import ru.mediaportal.cms.service.PopularityService;

import java.net.URI;
import java.util.List;

public abstract class ContentController<I, O extends ContentResponse> {
    private final ContentService<?, I, O> service;
    private final PopularityService popularity;

    protected ContentController(ContentService<?, I, O> service, PopularityService popularity) {
        this.service = service;
        this.popularity = popularity;
    }

    @PostMapping
    @Operation(summary = "Создать материал")
    @ApiResponse(responseCode = "201", description = "Создан", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректные данные",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<O> create(@Valid @RequestBody I request) {
        O response = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Получить список по возрастанию идентификатора")
    public List<O> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить материал и засчитать просмотр")
    @ApiResponse(responseCode = "200", description = "Найден", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректный идентификатор",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Материал не найден",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public O findById(@PathVariable @Positive long id) {
        O response = service.findById(id);
        popularity.recordView(service.getType(), id);
        return response;
    }

    @PutMapping("/{id}")
    @Operation(summary = "Заменить материал целиком")
    @ApiResponse(responseCode = "200", description = "Обновлён", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Некорректные данные",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Материал не найден",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public O update(@PathVariable @Positive long id, @Valid @RequestBody I request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить материал")
    @ApiResponse(responseCode = "204", description = "Удалён")
    @ApiResponse(responseCode = "400", description = "Некорректный идентификатор",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Материал не найден",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<Void> delete(@PathVariable @Positive long id) {
        service.delete(id);
        popularity.remove(service.getType(), id);
        return ResponseEntity.noContent().build();
    }
}
