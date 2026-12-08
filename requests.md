# Приклади запитів — Заняття 2/3 і 2/5

БД: `docker compose up -d` (PostgreSQL на порту 5433).
Бек: `./mvnw spring-boot:run` (порт 8081). Схему і 25 стартових фільмів створює Liquibase.

## 1. Пагінація — сторінка 0

```bash
curl "http://localhost:8081/api/movies/page?page=0&size=5"
```

```json
{
  "content": [
    { "id": 1, "title": "Тіні забутих предків", "director": "Сергій Параджанов", "price": 150.00, "posterUrl": "/posters/tini-zabutykh-predkiv.jpg" },
    { "id": 2, "title": "Земля", "director": "Олександр Довженко", "price": 120.00, "posterUrl": "/posters/zemlia.jpg" },
    { "id": 3, "title": "Інтерстеллар", "director": "Крістофер Нолан", "price": 199.00, "posterUrl": "/posters/interstellar.jpg" },
    { "id": 4, "title": "Матриця", "director": "Лана і Лілі Вачовські", "price": 179.00, "posterUrl": "/posters/matrix.jpg" },
    { "id": 5, "title": "Хоробре серце", "director": "Мел Гібсон", "price": 169.00, "posterUrl": "/posters/braveheart.jpg" }
  ],
  "page": 0,
  "size": 5,
  "totalElements": 25,
  "totalPages": 5
}
```

## 2. Пагінація — сторінка 1

```bash
curl "http://localhost:8081/api/movies/page?page=1&size=5"
```

```json
{
  "content": [
    { "id": 6, "title": "Фільм 1", "director": null, "price": 120.00, "posterUrl": null },
    { "id": 7, "title": "Фільм 2", "director": null, "price": 140.00, "posterUrl": null },
    { "id": 8, "title": "Фільм 3", "director": null, "price": 160.00, "posterUrl": null },
    { "id": 9, "title": "Фільм 4", "director": null, "price": 180.00, "posterUrl": null },
    { "id": 10, "title": "Фільм 5", "director": null, "price": 200.00, "posterUrl": null }
  ],
  "page": 1,
  "size": 5,
  "totalElements": 25,
  "totalPages": 5
}
```

## 3. Сортування за ціною (спадання)

```bash
curl "http://localhost:8081/api/movies/page?page=0&size=3&sort=price,desc"
```

```json
{
  "content": [
    { "id": 25, "title": "Фільм 20", "director": null, "price": 500.00, "posterUrl": null },
    { "id": 24, "title": "Фільм 19", "director": null, "price": 480.00, "posterUrl": null },
    { "id": 23, "title": "Фільм 18", "director": null, "price": 460.00, "posterUrl": null }
  ],
  "page": 0,
  "size": 3,
  "totalElements": 25,
  "totalPages": 9
}
```

## 4. Фільтр за жанром + пагінація

```bash
curl -G "http://localhost:8081/api/movies/page" --data-urlencode "genre=Історичний" -d size=3
```

```json
{
  "content": [
    { "id": 5, "title": "Хоробре серце", "director": "Мел Гібсон", "price": 169.00, "posterUrl": "/posters/braveheart.jpg" },
    { "id": 8, "title": "Фільм 3", "director": null, "price": 160.00, "posterUrl": null },
    { "id": 11, "title": "Фільм 6", "director": null, "price": 220.00, "posterUrl": null }
  ],
  "page": 0,
  "size": 3,
  "totalElements": 7,
  "totalPages": 3
}
```

## 5. Повнотекстовий пошук (`/search?q=`)

Пошук іде по `search_vector` (назва + опис), результат упорядковано за `ts_rank`.

Одне слово — знаходить «Земля» (в описі «Німий фільм…») і всі «Фільм N»:

```bash
curl -G "http://localhost:8081/api/movies/search" --data-urlencode "q=фільм"
```

```json
[
  { "id": 2, "title": "Земля", "director": "Олександр Довженко", "price": 120.00, "posterUrl": "/posters/zemlia.jpg" },
  { "id": 6, "title": "Фільм 1", "director": null, "price": 120.00, "posterUrl": null },
  { "id": 7, "title": "Фільм 2", "director": null, "price": 140.00, "posterUrl": null },
  "... ще 18 записів «Фільм 3» … «Фільм 20»"
]
```

Кілька слів звужують результат (логічне «І»):

```bash
curl -G "http://localhost:8081/api/movies/search" --data-urlencode "q=фільм село"
```

```json
[
  { "id": 2, "title": "Земля", "director": "Олександр Довженко", "price": 120.00, "posterUrl": "/posters/zemlia.jpg" }
]
```

Пошук за словом, а не підрядком — частина слова нічого не знаходить:

```bash
curl -G "http://localhost:8081/api/movies/search" --data-urlencode "q=філ"
```

Відповідь: `[]`

Регістр не важливий:

```bash
curl -G "http://localhost:8081/api/movies/search" --data-urlencode "q=Кохання"
```

```json
[
  { "id": 1, "title": "Тіні забутих предків", "director": "Сергій Параджанов", "price": 150.00, "posterUrl": "/posters/tini-zabutykh-predkiv.jpg" }
]
```

## 6. VIEW `movies_discounted` (фільми дешевші за 150)

```bash
curl http://localhost:8081/api/movies/discounted
```

```json
[
  { "id": 2, "title": "Земля", "director": "Олександр Довженко", "price": 120.00, "posterUrl": "/posters/zemlia.jpg" },
  { "id": 6, "title": "Фільм 1", "director": null, "price": 120.00, "posterUrl": null },
  { "id": 7, "title": "Фільм 2", "director": null, "price": 140.00, "posterUrl": null }
]
```

## 7. Збережена функція `count_movies_by_genre`

```bash
curl -G "http://localhost:8081/api/movies/count" --data-urlencode "genre=Драма"
```

Відповідь: `9`

## 8. Один фільм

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
  "genre": "Драма"
}
```

## 9. Створити фільм → 201

```bash
curl -X POST http://localhost:8081/api/movies -H "Content-Type: application/json" \
  -d '{"title":"Новий фільм","director":"Режисер","price":210.00,"year":2024,"genre":"Драма"}'
```

```json
{ "id": 26, "title": "Новий фільм", "director": "Режисер", "price": 210.00, "year": 2024, "posterUrl": null, "description": null, "genre": "Драма" }
```

## 10. Оновити фільм → 200

```bash
curl -X PUT http://localhost:8081/api/movies/26 -H "Content-Type: application/json" \
  -d '{"title":"Оновлений фільм","director":"Режисер","price":230.00,"year":2024,"genre":"Фантастика"}'
```

```json
{ "id": 26, "title": "Оновлений фільм", "director": "Режисер", "price": 230.00, "year": 2024, "posterUrl": null, "description": null, "genre": "Фантастика" }
```

## 11. Видалити фільм → 204

```bash
curl -i -X DELETE http://localhost:8081/api/movies/26
```

Очікувано: `HTTP/1.1 204`.

## 12. Помилки

```bash
curl -i http://localhost:8081/api/movies/999
curl -i -X POST http://localhost:8081/api/movies -H "Content-Type: application/json" -d '{"title":"","price":-1}'
```

Очікувано: `HTTP/1.1 404` і `HTTP/1.1 400`.
