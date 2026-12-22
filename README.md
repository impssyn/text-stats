# text-stats

Консольная программа на Java 17. Считает строки, слова и самые частые слова в текстовом файле.
Файл должен быть в кодировке UTF-8.

```
mvn package
java -jar target/text-stats.jar README.md
```

Сборка и публикация образа в GitHub Actions описаны в `.github/workflows/ci-cd.yml`. Готовый jar лежит в артефактах запуска.

## Docker

Образ публикуется в GitHub Container Registry при каждом push в main. Тег `1.0.N`, где N это номер запуска пайплайна. Последняя версия доступна по тегу `latest`.

```
docker pull ghcr.io/impssyn/text-stats:latest
docker run --rm ghcr.io/impssyn/text-stats:latest
```

Без аргументов программа считает статистику по примеру `sample.txt`. Чтобы проверить свой файл, нужно подключить каталог с ним:

```
docker run --rm -v "$PWD:/data" ghcr.io/impssyn/text-stats:latest /data/README.md
```
