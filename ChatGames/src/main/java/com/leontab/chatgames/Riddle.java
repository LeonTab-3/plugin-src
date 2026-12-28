package com.leontab.chatgames;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

record Riddle(String question, String answer) {

    static Riddle math(Random random) {
        int a = 2 + random.nextInt(11);
        int b = 2 + random.nextInt(11);
        int c = 1 + random.nextInt(50);
        return new Riddle("What is " + a + " x " + b + " + " + c + "?", String.valueOf(a * b + c));
    }

    static Riddle scrambled(String word, Random random) {
        List<Character> letters = new ArrayList<>();
        for (char letter : word.toCharArray()) {
            letters.add(letter);
        }
        String mixed = word;
        // Try again when the word came out unchanged. A word like "aaa" never changes, so not forever.
        for (int i = 0; i < 10 && mixed.equals(word); i++) {
            Collections.shuffle(letters, random);
            StringBuilder builder = new StringBuilder();
            letters.forEach(builder::append);
            mixed = builder.toString();
        }
        return new Riddle("Which word is this: " + mixed + "?", word);
    }

    boolean isSolvedBy(String message) {
        return message.trim().equalsIgnoreCase(answer);
    }
}
