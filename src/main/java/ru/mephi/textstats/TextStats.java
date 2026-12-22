package ru.mephi.textstats;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TextStats {

    private final int lineCount;
    private int wordCount;
    private final Map<String, Integer> frequencies = new HashMap<>();

    public TextStats(List<String> lines) {
        lineCount = lines.size();
        for (String line : lines) {
            for (String word : line.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
                if (!word.isEmpty()) {
                    wordCount++;
                    frequencies.merge(word, 1, Integer::sum);
                }
            }
        }
    }

    public int getLineCount() {
        return lineCount;
    }

    public int getWordCount() {
        return wordCount;
    }

    public int getUniqueWordCount() {
        return frequencies.size();
    }

    public List<Map.Entry<String, Integer>> getTopWords(int limit) {
        return frequencies.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .toList();
    }
}
