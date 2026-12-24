package ru.mediaportal.cms.dto;

import ru.mediaportal.cms.model.ContentType;

public record PopularContent(ContentType type, long id, long views) {
}
