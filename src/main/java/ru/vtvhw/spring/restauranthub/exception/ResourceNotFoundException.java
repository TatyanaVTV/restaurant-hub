package ru.vtvhw.spring.restauranthub.exception;

import java.util.UUID;

import static java.lang.String.format;

public class ResourceNotFoundException extends RuntimeException {
    private ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException cityNotFound(UUID id) {
        return new ResourceNotFoundException(format("Город с ID = %s не найден", id));
    }

    public static ResourceNotFoundException restaurantNotFound(UUID id) {
        return new ResourceNotFoundException(format("Ресторан с ID = %s не найден", id));
    }

    public static ResourceNotFoundException voteNotFound(UUID id) {
        return new ResourceNotFoundException(format("Отзыв с ID = %s не найден", id));
    }
}
