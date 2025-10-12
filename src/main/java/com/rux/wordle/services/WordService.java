package com.rux.wordle.services;

import com.rux.wordle.exceptions.ExceptionFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class WordService {

    public static List<String> guesses = new ArrayList<>();

    public static final List<String> POSSIBLE_ANSWERS = Arrays.asList(
            "grape", "peach", "berry", "mango", "apple"
    );

    public static final List<String> VALID_WORDS = Arrays.asList(
            "grape", "peach", "berry", "mango", "apple", "plumb", "lemon", "cherry", "melon", "cider", "bread", "crane", "slate", "flame", "blush", "pride", "stone", "table", "chair", "plant"
    );

    public static int INDEX = 1;

    public static String checkGuess(String guess) {
        if (!isValidWord(guess)) {
            ExceptionFactory.invalidWordException();
        }

        guesses.add(guess);

        if (isWordOfTheDay(guess)) {
            moveIndex();
            return "Correct! You've guessed the word of the day.";
        }

        if (guesses.size() >= 6) {
            String wordOfDay = POSSIBLE_ANSWERS.get(INDEX);
            moveIndex();
            return "Game over! You've used all your attempts. The word of the day was: " + wordOfDay;
        }

        return checkWrongGuess(guess);
    }

    private static boolean isValidWord(String word) {
        if (word == null || word.length() != 5) {
            return false;
        }
        return VALID_WORDS.contains(word);
    }

    private static String checkWrongGuess(String guess) {
        guess = guess.toLowerCase();
        String wordOfDay = POSSIBLE_ANSWERS.get(INDEX).toLowerCase();

        Map<Integer, String> indexStatus = new LinkedHashMap<>();
        // idea: create two maps for the two words -> letter, nrOfOccurrences
        // first compare to check what letters appear in both

        Map<Character, Integer> guessMap = new HashMap<>();
        for (char letter : guess.toCharArray()) {
            guessMap.put(letter, guessMap.getOrDefault(letter, 0) + 1);
        }
        Map<Character, Integer> wordOfDayMap = new HashMap<>();
        for (char letter : wordOfDay.toCharArray()) {
            wordOfDayMap.put(letter, wordOfDayMap.getOrDefault(letter, 0) + 1);
        }

        for (char letter : guessMap.keySet()) {
            if (wordOfDayMap.containsKey(letter)) {

                int occurrencesInGuess = guessMap.get(letter);
                int occurrencesInWordOfDay = wordOfDayMap.get(letter);
                int correctOccurrences = Math.min(occurrencesInGuess, occurrencesInWordOfDay);

                List<Integer> guessLetterIndeces = getIndeces(guess, letter);
                List<Integer> wordOfDayLetterIndeces = getIndeces(wordOfDay, letter);

                List<Integer> toRemove = new ArrayList<>();
                for (int i = 0; i < occurrencesInGuess; i++) {
                    Integer index = guessLetterIndeces.get(i);
                    if (wordOfDayLetterIndeces.contains(index)) {
                        indexStatus.put(index, "G"); // G for Green
                        toRemove.add(index);
                    }
                }

                // We remove the indeces we already marked as green
                int inCorrectPositions = toRemove.size();
                guessLetterIndeces.removeAll(toRemove);

                // Mark the remaining correct but not in place occurrences as present but misplaced (yellow)
                for (int i = inCorrectPositions; i < correctOccurrences; i++) {
                    Integer index = guessLetterIndeces.getFirst();
                    if (index != -1 && !indexStatus.containsKey(index)) {
                        indexStatus.put(index, "Y"); // Y for Yellow
                        toRemove.add(index);
                    }
                }

                guessLetterIndeces.removeAll(toRemove);
                // If there's any occurrence left, mark them as incorrect (gray)
                for (int remainingOccurence : guessLetterIndeces) {
                    if (remainingOccurence != -1 && !indexStatus.containsKey(remainingOccurence)) {
                        indexStatus.put(remainingOccurence, "X"); // X for Gray
                    }
                }

            }
            else {
                // Mark all occurrences as incorrect (gray)
                int occurrencesInGuess = guessMap.get(letter);
                for (int i = 0; i < occurrencesInGuess; i++) {
                    int index = guess.indexOf(letter, i == 0 ? 0 : guess.indexOf(letter, i - 1) + 1);
                    if (index != -1 && !indexStatus.containsKey(index)) {
                        indexStatus.put(index, "X"); // X for Gray
                    }
                }
            }
        }

        return indexStatus.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> entry.getKey() + ":" + entry.getValue())
                .collect(Collectors.joining(", "));
    }

    private static boolean isWordOfTheDay(String word) {
        return POSSIBLE_ANSWERS.get(INDEX).equals(word);
    }

    private static List<Integer> getIndeces(String guess, char letter) {
        String guessAux = guess;
        int lastindex = 0;
        List<Integer> guessIndices = new ArrayList<>();

        while(true) {
            int index = guessAux.indexOf(letter, lastindex);
            if(index!=-1) {
                guessIndices.add(index);
                lastindex = index + 1;
            }
            else {
                break;
            }
        }

        return guessIndices;
    }

    public static void moveIndex() {
        if (INDEX >= POSSIBLE_ANSWERS.size() - 1) {
            INDEX = 0;
        } else {
            INDEX++;
        }
        guesses.clear();
    }
}
