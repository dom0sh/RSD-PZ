# Moviestore

Магазин фільмів на Spring Boot + PostgreSQL (Docker) + Liquibase + MongoDB (відгуки).
Приклади запитів — у [requests.md](requests.md).

## Запуск

```bash
docker compose up -d                 # PostgreSQL на порту 5433, MongoDB на 27017
./mvnw spring-boot:run               # застосунок на порту 8081
./mvnw test                          # тести (потрібен Docker для Testcontainers)
```

## Заняття 2/5

- `GET /api/movies/page?page=&size=&sort=&genre=` — пагінація, сортування (за замовчуванням `id`) і фільтр за жанром.
- `GET /api/movies/search?q=` — повнотекстовий пошук по назві й опису (`tsvector` + GIN + тригер,
  міграція `004-fts-search-vector.yaml`), ранжування за `ts_rank`.
- Режисер винесений в окрему таблицю `directors` (`Movie.director` — `@ManyToOne(fetch = LAZY)`,
  міграція `005-directors.yaml`).
- `MovieRepositoryDataJpaTest` — тести репозиторію на `@DataJpaTest` + Testcontainers (`postgres:16-alpine`):
  пагінація, сортування, фільтр, пошук за словом (а не підрядком), кілька слів звужують результат,
  релевантність (`ts_rank`), оновлення `search_vector` тригером, `@EntityGraph`.

## N+1 і як його прибрано

Лог SQL увімкнено (`spring.jpa.show-sql: true`). Маппер кладе в картку `movie.getDirector().getName()`,
а режисер завантажується ліниво (LAZY).

**Було** — `GET /api/movies/page?page=0&size=5` (5 фільмів, у кожного свій режисер):

```
Hibernate: select m1_0.id,m1_0.description,m1_0.director_id,m1_0.genre,m1_0.poster_url,m1_0.price,m1_0.title,m1_0.release_year from movies m1_0 order by m1_0.id offset ? rows fetch first ? rows only
Hibernate: select count(m1_0.id) from movies m1_0
Hibernate: select d1_0.id,d1_0.name from directors d1_0 where d1_0.id=?
Hibernate: select d1_0.id,d1_0.name from directors d1_0 where d1_0.id=?
Hibernate: select d1_0.id,d1_0.name from directors d1_0 where d1_0.id=?
Hibernate: select d1_0.id,d1_0.name from directors d1_0 where d1_0.id=?
Hibernate: select d1_0.id,d1_0.name from directors d1_0 where d1_0.id=?
```

1 запит на список + 5 запитів на режисерів (+ count для `Page`).

**Стало** — на методах `MovieJpaRepository` (`findAll()`, `findAll(Pageable)`, `findByGenreIgnoreCase`)
додано `@EntityGraph(attributePaths = {"director"})`:

```
Hibernate: select m1_0.id,m1_0.description,d1_0.id,d1_0.name,m1_0.genre,m1_0.poster_url,m1_0.price,m1_0.title,m1_0.release_year from movies m1_0 left join directors d1_0 on d1_0.id=m1_0.director_id order by m1_0.id offset ? rows fetch first ? rows only
Hibernate: select count(m1_0.id) from movies m1_0
```

Режисер підвантажується одним запитом із `JOIN` разом зі списком.

Що лишилось: нативні запити (`/search` і view `/discounted`) `@EntityGraph` не підтримують, тож для
них режисер усе ще довантажується окремими запитами.

## Заняття 2/6 — відгуки у MongoDB

Каталог фільмів і режисерів лишається в PostgreSQL, а **відгуки глядачів** (`MovieReview`) —
у MongoDB, колекція `movie_reviews` (polyglot persistence).

| Метод | Шлях | Що робить |
|---|---|---|
| `GET` | `/api/movies/{id}/reviews` | відгуки фільму, найновіші спершу |
| `POST` | `/api/movies/{id}/reviews` | додати відгук (`201`; `404`, якщо фільму немає; `400` на невалідні дані) |
| `DELETE` | `/api/reviews/{reviewId}` | видалити відгук (`204` / `404`) |
| `POST` | `/api/reviews/{reviewId}/replies` | додати відповідь — вкладений документ у масиві `replies` |
| `GET` | `/api/reviews?replyAuthor=` | відгуки, де є відповідь цього автора (запит за вкладеним полем) |

### Чому відгуки в MongoDB, а не в PostgreSQL

- Відгук — самодостатній документ: текст, оцінка, позначка спойлера, а всередині — **масив відповідей**.
  У Mongo вся гілка обговорення зберігається й читається одним документом, без окремої таблиці
  відповідей і `JOIN`.
- Структура відгуків може змінюватися (нові поля, інші типи реакцій) без міграцій схеми — колекція
  не має наперед заданої схеми.
- Відгуки здебільшого лише додаються й читаються списком для одного фільму; транзакції між кількома
  таблицями і складні зв'язки, заради яких потрібна реляційна БД, тут не потрібні.
- Каталог (фільми, ціни, жанри, режисери) — навпаки, структуровані дані зі сталою схемою, зв'язками,
  пагінацією й повнотекстовим пошуком, тому лишається в PostgreSQL.

### Узгодженість двох сховищ

`movieId` у відгуку — звичайне поле, **не зовнішній ключ**: між PostgreSQL і MongoDB FK не буває.
Тому `MovieReviewServiceImpl.add` спершу перевіряє `movies.existsById(movieId)` у PostgreSQL і,
якщо фільму немає, кидає `MovieNotFoundException` → `404`, а відгук не зберігається.
Обмеження: при видаленні фільму його відгуки в Mongo автоматично не видаляються.

### Тести

`MovieReviewApiIntegrationTest` (`@SpringBootTest` + MockMvc) — проти реальних контейнерів
PostgreSQL і MongoDB (`mongo:7`) зі спільного `AbstractIntegrationTest`. `@BeforeEach` чистить
колекцію, кожен тест створює свої дані, порядок методів випадковий (`MethodOrderer.Random`).
Покрито: додавання і перелік, порядок «найновіші спершу», `404` на неіснуючий фільм (і що нічого
не збережено), `400`, видалення (`204`/`404`), відповідь як вкладений документ, пошук за `replies.author`.

