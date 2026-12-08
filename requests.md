# Приклади запитів — Заняття 2/3, 2/5 і 2/6

БД: `docker compose up -d` (PostgreSQL на порту 5433).
БД: `docker compose up -d` піднімає також MongoDB (порт 27017).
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

---

# Відгуки до фільмів у MongoDB (заняття 2/6)

## 13. Додати відгук → 201

```bash
curl -X POST http://localhost:8081/api/movies/3/reviews -H "Content-Type: application/json" \
  -d '{"author":"Олена","text":"Неймовірна музика Ганса Ціммера","score":10,"spoiler":false}'
curl -X POST http://localhost:8081/api/movies/3/reviews -H "Content-Type: application/json" \
  -d '{"author":"Іван","text":"Фінал у тесеракті вразив","score":9,"spoiler":true}'
```

```json
{ "id": "6b1859a99907a225bb79b2f8", "movieId": 3, "author": "Іван", "text": "Фінал у тесеракті вразив", "score": 9, "spoiler": true, "createdAt": "2026-12-08T19:25:29.668033047Z", "replies": [] }
```

## 14. Перелік відгуків фільму (найновіші спершу)

```bash
curl http://localhost:8081/api/movies/3/reviews
```

```json
[
  { "id": "6b1859a99907a225bb79b2f8", "movieId": 3, "author": "Іван", "text": "Фінал у тесеракті вразив", "score": 9, "spoiler": true, "createdAt": "2026-12-08T19:25:29.668Z", "replies": [] },
  { "id": "6b1859a89907a225bb79b2f7", "movieId": 3, "author": "Олена", "text": "Неймовірна музика Ганса Ціммера", "score": 10, "spoiler": false, "createdAt": "2026-12-08T19:25:28.551Z", "replies": [] }
]
```

## 15. Відповідь на відгук (вкладений документ) → 201

```bash
curl -X POST http://localhost:8081/api/reviews/6b1859a99907a225bb79b2f8/replies -H "Content-Type: application/json" \
  -d '{"author":"Петро","text":"Так, це найкраща сцена"}'
```

```json
{
  "id": "6b1859a99907a225bb79b2f8", "movieId": 3, "author": "Іван", "text": "Фінал у тесеракті вразив",
  "score": 9, "spoiler": true, "createdAt": "2026-12-08T19:25:29.668Z",
  "replies": [ { "author": "Петро", "text": "Так, це найкраща сцена", "createdAt": "2026-12-08T19:25:29.755793653Z" } ]
}
```

## 16. Пошук за вкладеним полем (відгуки з відповіддю автора)

```bash
curl -G http://localhost:8081/api/reviews --data-urlencode "replyAuthor=Петро"
```

```json
[
  { "id": "6b1859a99907a225bb79b2f8", "movieId": 3, "author": "Іван", "text": "Фінал у тесеракті вразив", "score": 9, "spoiler": true, "createdAt": "2026-12-08T19:25:29.668Z",
    "replies": [ { "author": "Петро", "text": "Так, це найкраща сцена", "createdAt": "2026-12-08T19:25:29.755Z" } ] }
]
```

## 17. Відгук до неіснуючого фільму → 404

```bash
curl -i -X POST http://localhost:8081/api/movies/999/reviews -H "Content-Type: application/json" \
  -d '{"author":"Олена","text":"Текст","score":7}'
```

```json
{ "status": 404, "error": "Not Found", "message": "Фільм з id=999 не знайдено", "details": [] }
```

## 18. Порожній текст / оцінка поза 1–10 → 400

```bash
curl -i -X POST http://localhost:8081/api/movies/3/reviews -H "Content-Type: application/json" \
  -d '{"author":"Олена","text":"","score":11}'
```

```json
{ "status": 400, "error": "Bad Request", "message": "Помилка валідації вхідних даних", "details": ["score: має бути менше або рівне 10", "text: не може бути пустим"] }
```

## 19. Видалити відгук → 204 / 404

```bash
curl -i -X DELETE http://localhost:8081/api/reviews/6b1859a99907a225bb79b2f8
```

Перший раз `HTTP/1.1 204`, повторно:

```json
{ "status": 404, "error": "Not Found", "message": "Відгук з id=6b1859a99907a225bb79b2f8 не знайдено", "details": [] }
```

