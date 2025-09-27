package com.rux.wordle.services;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class WordService {
    public static final List<String> WORDS = Arrays.asList(
            "grape", "peach", "berry", "mango", "apple"
    );
    public static final int INDEX = 2;

    public static String checkGuess(String guess) {
        if (!isValidWord(guess)) {
            return "Invalid word";
        }

        if (isWordOfTheDay(guess)) {
            return "Correct! You've guessed the word of the day.";
        }

        return "Incorrect guess. Try again!";
    }

    private static boolean isValidWord(String word) {
        System.out.println("The word is: " + word);
        return WORDS.contains(word);
    }

    private static boolean isWordOfTheDay(String word) {
        return WORDS.get(INDEX).equals(word);
    }

}
