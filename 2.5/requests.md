# CRUD платівок і повнотекстовий пошук

Запустити застосунок командою `.\mvnw.cmd spring-boot:run` (Windows) або `./mvnw spring-boot:run`. API: `http://localhost:8080/api/vinyl-records`. Liquibase додає 20 стартових платівок.

## Список і фільтр за жанром

```bash
curl http://localhost:8080/api/vinyl-records
curl "http://localhost:8080/api/vinyl-records?genre=Jazz"
```

## Пагінація, сортування і фільтр

Нумерація сторінок починається з нуля. У базі є 20 стартових платівок.

```bash
curl "http://localhost:8080/api/vinyl-records/page?page=0&size=5&sort=albumTitle,asc"
curl "http://localhost:8080/api/vinyl-records/page?page=1&size=5&sort=albumTitle,asc"
curl "http://localhost:8080/api/vinyl-records/page?page=0&size=10&sort=price,desc&genre=Rock"
```

Відповідь сторінки має `content`, `page`, `size`, `totalElements` і `totalPages`.

## Повнотекстовий пошук

`plainto_tsquery` поєднує слова запиту через AND; результати впорядковані за `ts_rank`. Пошук охоплює назву альбому, виконавця, жанр і лейбл.

```bash
curl "http://localhost:8080/api/vinyl-records/search?q=miles%20davis&page=0&size=10"
curl "http://localhost:8080/api/vinyl-records/search?q=blue%20note&page=0&size=10"
```

Пошук за одним словом:

```bash
curl "http://localhost:8080/api/vinyl-records/search?q=jazz&page=0&size=10"
```

Порожній запит повертає порожню сторінку без звернення до БД.

## SQL view і функція PostgreSQL

```bash
curl http://localhost:8080/api/vinyl-records/insights/catalog
curl "http://localhost:8080/api/vinyl-records/insights/count?genre=Jazz"
```

## Одна платівка та 404

```bash
curl -i http://localhost:8080/api/vinyl-records/1
curl -i http://localhost:8080/api/vinyl-records/999
```

## Створити (201 Created)

```bash
curl -i -X POST http://localhost:8080/api/vinyl-records \
  -H "Content-Type: application/json" \
  -d '{"albumTitle":"Thriller","artist":"Michael Jackson","label":"Epic Records","price":1990.00,"releaseYear":1982,"genre":"Pop","durationMinutes":42,"coverUrl":"/covers/thriller.jpg","description":"Найпродаваніший альбом в історії музики."}'
```

## Оновити (200 OK; для відсутнього id — 404)

```bash
curl -i -X PUT http://localhost:8080/api/vinyl-records/1 \
  -H "Content-Type: application/json" \
  -d '{"albumTitle":"Abbey Road (Remastered)","artist":"The Beatles","label":"Apple Records","price":1999.00,"releaseYear":1969,"genre":"Rock","durationMinutes":47,"coverUrl":"/covers/abbey-road.jpg","description":"Оновлене перевидання класичного альбому."}'
```

## Видалити (204 No Content; для відсутнього id — 404)

```bash
curl -i -X DELETE http://localhost:8080/api/vinyl-records/2
```

## Перевірити валідацію

```bash
curl -i -X POST http://localhost:8080/api/vinyl-records \
  -H "Content-Type: application/json" \
  -d '{"albumTitle":" ","artist":"","label":"","price":0,"releaseYear":0,"genre":"","durationMinutes":0}'
```

Назва альбому, виконавець, лейбл і жанр мають бути непорожніми; ціна, рік випуску й тривалість — додатними.
