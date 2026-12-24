package ru.mediaportal.cms.service;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import ru.mediaportal.cms.dto.ContentResponse;
import ru.mediaportal.cms.model.Content;
import ru.mediaportal.cms.model.ContentType;

import java.util.List;
import java.util.function.Supplier;

@Transactional(readOnly = true)
@CacheConfig(cacheResolver = "contentCaches")
public abstract class ContentService<E extends Content, I, O extends ContentResponse> {
    private final JpaRepository<E, Long> repository;
    private final Supplier<E> factory;
    private final ContentType type;

    protected ContentService(JpaRepository<E, Long> repository, Supplier<E> factory, ContentType type) {
        this.repository = repository;
        this.factory = factory;
        this.type = type;
    }

    public ContentType getType() {
        return type;
    }

    protected abstract void apply(E entity, I request);

    protected abstract O toResponse(E entity);

    @Transactional
    public O create(I request) {
        E entity = factory.get();
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    public List<O> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(this::toResponse).toList();
    }

    @Cacheable
    public O findById(long id) {
        return toResponse(requireEntity(id));
    }

    @Transactional
    @CacheEvict(key = "#id")
    public O update(long id, I request) {
        E entity = requireEntity(id);
        apply(entity, request);
        return toResponse(entity);
    }

    @Transactional
    @CacheEvict(key = "#id")
    public void delete(long id) {
        repository.delete(requireEntity(id));
    }

    private E requireEntity(long id) {
        return repository.findById(id).orElseThrow(() -> new ContentNotFoundException(id));
    }
}
