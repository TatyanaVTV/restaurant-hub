package ru.vtvhw.spring.restauranthub.exception;

import java.math.BigDecimal;

public class InvalidRatingException extends RuntimeException {
    public InvalidRatingException(String message) {
        super(message);
    }

    public static InvalidRatingException ratingOutOfRange(BigDecimal rating) {
        return new InvalidRatingException("Значение рейтинга должно быть между 0.0 и 5.0, получено: " + rating);
    }
}
