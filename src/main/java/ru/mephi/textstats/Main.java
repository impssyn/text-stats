package ru.mephi.textstats;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Main {

    private static final int TOP_WORDS = 5;

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Использование: java -jar text-stats.jar <файл>");
            System.exit(1);
        }

        TextStats stats = null;
        try {
            stats = new TextStats(Files.readAllLines(Path.of(args[0])));
        } catch (IOException exception) {
            System.out.println("Не удалось прочитать файл " + args[0]);
            System.exit(1);
        }

        System.out.println("Строк: " + stats.getLineCount());
        System.out.println("Слов: " + stats.getWordCount());
        System.out.println("Уникальных слов: " + stats.getUniqueWordCount());
        System.out.println("Частые слова:");
        for (Map.Entry<String, Integer> entry : stats.getTopWords(TOP_WORDS)) {
            System.out.println("  " + entry.getKey() + " - " + entry.getValue());
        }
    }
}
