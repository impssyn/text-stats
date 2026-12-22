# text-stats

Веб-приложение на Java 17. Считает строки, слова и самые частые слова в тексте.

- `GET /` страница с формой
- `POST /api/stats` статистика по тексту из тела запроса, ответ в JSON
- `GET /health` состояние и версия

## Запуск

```
docker run --rm -p 8080:8080 ghcr.io/impssyn/text-stats:latest
curl --data-binary "Мама мыла раму" http://localhost:8080/api/stats
```

Можно посчитать статистику по файлу в UTF-8 без запуска сервера:

```
docker run --rm -v "$PWD:/data" ghcr.io/impssyn/text-stats:latest /data/README.md
```

Сборка без Docker: `mvn package`, затем `java -jar target/text-stats.jar`.

## Тесты

Unit-тесты запускает `mvn package`. E2E-тесты работают с запущенным приложением:

```
mvn test-compile failsafe:integration-test failsafe:verify -De2e.url=http://localhost:8080
```

## Пайплайн

Описан в `.github/workflows/ci-cd.yml`.

1. Параллельно: unit-тесты, SAST (Semgrep), SCA (Trivy), поиск секретов (Gitleaks).
2. Сборка Docker-образа, E2E-тесты на контейнере, публикация в GHCR с тегом `1.1.N`, где N это номер запуска.
3. Деплой этого тега на сервер через Ansible.

В pull request образ собирается и тестируется, но не публикуется и не разворачивается.

## Деплой

Нужны секреты репозитория `SSH_HOST`, `SSH_USER`, `SSH_PRIVATE_KEY`, `SSH_KNOWN_HOSTS`. На сервере должны быть Docker и Python с библиотекой requests. Ручной запуск:

```
ansible-galaxy collection install -r ansible/requirements.yml
export SSH_HOST=... SSH_USER=...
ansible-playbook -i ansible/inventory.yml ansible/deploy.yml -e app_version=1.1.N
```
