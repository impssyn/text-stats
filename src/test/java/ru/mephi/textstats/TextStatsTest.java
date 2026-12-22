package ru.mephi.textstats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class TextStatsTest {

    @Test
    void countsLinesAndWords() {
        TextStats stats = new TextStats(List.of("Мама мыла раму.", "", "Рама, мама!"));

        assertEquals(3, stats.getLineCount());
        assertEquals(5, stats.getWordCount());
        assertEquals(4, stats.getUniqueWordCount());
    }

    @Test
    void sortsTopWordsByFrequency() {
        TextStats stats = new TextStats(List.of("b a c b", "B a"));

        assertEquals("b", stats.getTopWords(2).get(0).getKey());
        assertEquals(3, stats.getTopWords(2).get(0).getValue());
        assertEquals("a", stats.getTopWords(2).get(1).getKey());
    }

    @Test
    void emptyFileHasNoWords() {
        TextStats stats = new TextStats(List.of());

        assertEquals(0, stats.getWordCount());
        assertEquals(0, stats.getTopWords(5).size());
    }
}
