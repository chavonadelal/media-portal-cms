package ru.mediaportal.cms.service;

public class DuplicateEpisodeException extends RuntimeException {
    public DuplicateEpisodeException(int number) {
        super("Эпизод с номером " + number + " указан несколько раз");
    }
}
