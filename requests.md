# Приклади запитів — Заняття 1/3 (CRUD фільмів)

Запуск: `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`
(порт 8080 зайнятий, тому 8081). Дані в пам'яті, сидер додає 5 фільмів при старті.

## 1. Список фільмів (картки)

```bash
curl http://localhost:8081/api/movies
```

```json
[
  { "id": 1, "title": "Тіні забутих предків", "director": "Сергій Параджанов", "price": 150.00, "rating": 8.0, "posterUrl": "/posters/tini-zabutykh-predkiv.jpg" },
  { "id": 2, "title": "Земля", "director": "Олександр Довженко", "price": 120.00, "rating": 7.5, "posterUrl": "/posters/zemlia.jpg" },
  { "id": 3, "title": "Інтерстеллар", "director": "Крістофер Нолан", "price": 199.00, "rating": 8.7, "posterUrl": "/posters/interstellar.jpg" },
  { "id": 4, "title": "Матриця", "director": "Лана і Лілі Вачовські", "price": 179.00, "rating": 8.7, "posterUrl": "/posters/matrix.jpg" },
  { "id": 5, "title": "Хоробре серце", "director": "Мел Гібсон", "price": 169.00, "rating": 8.3, "posterUrl": "/posters/braveheart.jpg" }
]
```

## 2. Фільтр за рейтингом (не нижче за minRating)

```bash
curl "http://localhost:8081/api/movies?minRating=8.5"
```

```json
[
  { "id": 3, "title": "Інтерстеллар", "director": "Крістофер Нолан", "price": 199.00, "rating": 8.7, "posterUrl": "/posters/interstellar.jpg" },
  { "id": 4, "title": "Матриця", "director": "Лана і Лілі Вачовські", "price": 179.00, "rating": 8.7, "posterUrl": "/posters/matrix.jpg" }
]
```

## 3. Один фільм з деталями

```bash
curl http://localhost:8081/api/movies/1
```

```json
{
  "id": 1,
  "title": "Тіні забутих предків",
  "director": "Сергій Параджанов",
  "price": 150.00,
  "year": 1965,
  "posterUrl": "/posters/tini-zabutykh-predkiv.jpg",
  "description": "Історія кохання Івана та Марічки на тлі гуцульських традицій.",
  "genre": "Драма",
  "rating": 8.0
}
```

## 4. Неіснуючий фільм → 404

```bash
curl -i http://localhost:8081/api/movies/999
```

Очікувано: `HTTP/1.1 404`.

## 5. Створити фільм → 201

```bash
curl -i -X POST http://localhost:8081/api/movies \
  -H "Content-Type: application/json" \
  -d '{ "title": "Inception", "director": "Nolan", "price": 189.00, "year": 2010, "genre": "Sci-Fi", "rating": 8.8 }'
```

```json
{ "id": 6, "title": "Inception", "director": "Nolan", "price": 189.00, "year": 2010, "posterUrl": null, "description": null, "genre": "Sci-Fi", "rating": 8.8 }
```

## 6. Оновити фільм → 200 / 404

```bash
curl -i -X PUT http://localhost:8081/api/movies/1 \
  -H "Content-Type: application/json" \
  -d '{ "title": "Тіні забутих предків (реставрація)", "director": "Сергій Параджанов", "price": 160.00, "year": 1965, "genre": "Драма", "rating": 8.0 }'
```

```json
{ "id": 1, "title": "Тіні забутих предків (реставрація)", "director": "Сергій Параджанов", "price": 160.00, "year": 1965, "posterUrl": null, "description": null, "genre": "Драма", "rating": 8.0 }
```

```bash
curl -i -X PUT http://localhost:8081/api/movies/999 \
  -H "Content-Type: application/json" \
  -d '{ "title": "X", "price": 1 }'
```

Очікувано: `HTTP/1.1 404`.

## 7. Видалити фільм → 204 / 404

```bash
curl -i -X DELETE http://localhost:8081/api/movies/2
```

Очікувано: `HTTP/1.1 204`. Повторний запит → `HTTP/1.1 404`.

## 8. Порушення валідації → 400

```bash
curl -i -X POST http://localhost:8081/api/movies \
  -H "Content-Type: application/json" \
  -d '{ "title": "", "price": -5 }'
```

```json
{ "timestamp": "2026-12-02T10:33:50.539+00:00", "status": 400, "error": "Bad Request", "path": "/api/movies" }
```
