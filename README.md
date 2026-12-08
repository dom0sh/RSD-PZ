# Moviestore

Магазин фільмів на Spring Boot + PostgreSQL (Docker) + Liquibase.
Приклади запитів — у [requests.md](requests.md).

## Запуск

```bash
docker compose up -d                 # PostgreSQL на порту 5433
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
