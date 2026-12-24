package ru.mediaportal.cms.service;

public class ContentNotFoundException extends RuntimeException {
    public ContentNotFoundException(long id) {
        super("Материал с идентификатором " + id + " не найден");
    }
}
