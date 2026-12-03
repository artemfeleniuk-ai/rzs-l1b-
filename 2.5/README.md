# Практичне заняття 2.5 — повнотекстовий пошук платівок

Окрема версія проєкту 2.3 на PostgreSQL. Для вінілових платівок збережені CRUD, фільтр за жанром, пагінація й сортування, SQL view і збережена функція. Додано PostgreSQL full-text search, який шукає цілі слова й повертає результати за релевантністю.

## Повнотекстовий пошук

Новий Liquibase changeSet додає `tsvector`-колонку, заповнює її для наявних рядків, створює GIN-індекс і тригер, що оновлює вектор під час insert/update. Вектор формується з назви альбому, виконавця, жанру й лейбла; колонка лишається на рівні БД і не мапиться в Entity.

`GET /api/vinyl-records/search?q=...` застосовує PostgreSQL `plainto_tsquery('simple', ...)`, оператор `@@` і `ts_rank`. Кілька слів у запиті звужують результати через AND. Ендпоінт повертає `PageDto` з метаданими.

У цьому проєкті `VinylRecord` не має зв’язків JPA, тому N+1 для переліку платівок не виникає. Усі потрібні для картки поля належать самій сутності.

## Запуск

Потрібні Java 21 і Docker.

```powershell
docker compose up -d
.\mvnw.cmd spring-boot:run
```

Liquibase створює схему, додає 20 стартових платівок, SQL view, функцію та індекс пошуку. Hibernate працює з `ddl-auto: validate`.

Приклади CRUD, двох сторінок, сортування, фільтра, пошуку за одним і кількома словами, SQL view та функції є у [requests.md](requests.md).

## Тести

- `VinylRecordServiceImplTest` — модульні тести сервісу з Mockito.
- `VinylRecordControllerTest` — MVC-тести списку, пошуку, CRUD і структурованих помилок.
- `VinylRecordJpaRepositoryDataJpaTest` — зріз `@DataJpaTest` із `@AutoConfigureTestDatabase(replace = NONE)` та PostgreSQL 16 Testcontainers. Перевіряє пошук за цілими словами, ранжування, багатослівний запит, фільтр за жанром і пагінацію.
- `VinylRecordIntegrationTest` — наскрізні тести CRUD, пагінації, фільтра, SQL view і збереженої функції через MockMvc і PostgreSQL 16 Testcontainers.

```powershell
.\mvnw.cmd test
```

Якщо Docker відсутній, Testcontainers-тести автоматично пропускаються; для повної перевірки запустіть Docker перед тестами. На Rancher Desktop, якщо Ryuk не може під'єднатися до Docker socket, задайте `TESTCONTAINERS_RYUK_DISABLED=true` для Maven-процесу.
