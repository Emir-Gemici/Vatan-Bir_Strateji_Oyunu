package com.vatan.quiz;

import java.util.List;

public record QuizQuestion(
        String chapterId,
        String eraLabel,
        String question,
        List<String> options,
        int correctIndex,
        String explanation
) {
}
