package com.rux.wordle.exceptions;

import org.springframework.stereotype.Component;

@Component
public class ExceptionFactory {

    public static void invalidWordException() {
        throw new RuntimeException("Invalid word!");
    }
}
