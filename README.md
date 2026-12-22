# text-stats

Консольная программа на Java 17. Считает строки, слова и самые частые слова в текстовом файле.
Файл должен быть в кодировке UTF-8.

```
mvn package
java -jar target/text-stats.jar README.md
```

Сборка в GitHub Actions описана в `.github/workflows/ci-cd.yml`. Готовый jar лежит в артефактах запуска.
