# Projekt IO: JSON Tools

## Opis

Aplikacja dla programistów, którzy potrzebują przeformatować lub filtrować struktury danych zapisane w formacie JSON a także porównać ze soba struktury. JSON tools pozwala zarówno na zminifikowanie niezminifikowanej reprezentacji JSON, a także na operację odwrotną (z dodaniem wszelkich odstępów i nowych linii). Aplikacja będzie dostępna poprzez GUI, a także jako zdalne API, dzieki czemu można ją zintegrować z istniejącymi narzędziami.

## Zakres projektu

Termin realizacji Sprintu \#1: 17 listopada do 15 grudnia (4 tygodnie)

Zasady punktowania sprintów (DoD): https://docs.google.com/spreadsheets/d/e/2PACX-1vTn6j3M8pmGEzrsQk8mXse7lVHUdhYWkfxbkQiYI23rBtwM4N3bWw0qtupW-gesfCkcYasnZ-eEXl-F/pubhtml

Product Backlog (Arkusz kalkulacyjny): https://docs.google.com/spreadsheets/d/1hpvnKnty8YBNWNDH17xy5Jii5tH4qlSg1187eYnA8Xc/edit

Product Backlog i Sprint Backlog (GitHub Project): https://github.com/users/Xaron11/projects/6

Daily Scrum: wtorki, piątki i niedziele ok. godz. 11:00 (czas trwania: 15 minut)

## Zespół (4 osoby, gr. LAB 10)

- Scrum Master: Dawid Kaczmarzyk 164084 (*Xaron11*)
- Proxy Product Owner (opcjonalnie): Piotr Czajka 164036 (*Czajson34*)
- Deweloper: Damian Golubski 164002 (*Lokej23*)
- Deweloper: Bartosz Borucki 164023 (*Bartecki5*)

### Capacity zespołu

Pracochłonność: 27h

Przewidywany czas/capacity: 64h

**Capacity tygodniowo:**

- Dawid: 4h
- Piotr: 4h
- Damian: 4h
- Bartosz: 4h

## Diagram klas

![Diagram klas UML](docs/uml/class-diagram.png)

Regeneracja diagramu:

```sh
plantuml -tpng docs/uml/class-diagram.puml
```

## Uruchomienie

### Wymagania

- JDK 11
- Maven 3

Alternatywnie z Nixem: `nix develop` albo `direnv allow` daje gotowe środowisko deweloperskie.

### Budowanie i uruchamianie

```sh
mvn spring-boot:run
```

lub

```sh
mvn package
java -jar target/json-tools-0.1.0-SNAPSHOT.jar
```

Aplikacja startuje na porcie 8080 (inny port: `--server.port=18080`).

### Logowanie

Aplikacja loguje przez [SLF4J](http://www.slf4j.org/) (Logback):

- **INFO** – kontrolery REST: przyjęte żądanie i podsumowanie wyniku.
- **DEBUG** – warstwa logiki: treść żądania, kolejne kroki transformacji, serializacja i porównanie tekstów.

Poziomy ustawia `src/main/resources/application.properties`:

```properties
logging.level.root= WARN
logging.level.pl.put.poznan.jsontools= DEBUG
```

Same logi INFO:

```sh
mvn spring-boot:run -Dspring-boot.run.arguments=--logging.level.pl.put.poznan.jsontools=INFO
```

### Testy

```sh
mvn test
```

Raport pokrycia: `target/site/jacoco/index.html` (w CI artifact `coverage-report`, a przy nieudanych testach także `test-reports` z logami testów).

### Formatowanie i lint

Kod formatuje [palantir-java-format](https://github.com/palantir/palantir-java-format) (Spotless), lintuje [Checkstyle](https://checkstyle.org/) (`checkstyle.xml`). Oba działają w `mvn verify`.

```sh
mvn spotless:apply
mvn checkstyle:check
```

Ustawienia edytora są w `.editorconfig`.

### Dokumentacja (Javadoc)

Dokumentacja generuje się automatycznie przy każdym budowaniu (`mvn package`, `mvn verify`):

- `target/apidocs/index.html` - dokumentacja HTML
- `target/json-tools-<wersja>-javadoc.jar` - spakowana dokumentacja

Błędne komentarze Javadoc przerywają build.

### Hooki gita (pre-commit)

Jednorazowo po sklonowaniu repo (`pre-commit` jest w środowisku Nix, bez Nixa: `uv tool install pre-commit`):

```sh
pre-commit install
```

Hooki sprawdzają:

- przy commicie: formatowanie plików, format i lint Javy, workflowy, nazwę brancha i wiadomość commita ([Conventional Commits](https://www.conventionalcommits.org/)),
- przy pushu: wiadomości wszystkich commitów i `mvn verify`.

Nazwa brancha: `<typ>/<opis>`, np. `feat/4-filter-fields`. W PR sprawdza to też CI, razem z tytułem.

### Wydania (releases)

Między wydaniami wersja w `pom.xml` ma sufiks `-SNAPSHOT` (np. `0.1.0-SNAPSHOT`). Wydanie robimy przez PR:

```sh
git switch main && git pull
git switch -c chore/release-0.1.0
mvn versions:set -DnewVersion=0.1.0 -DgenerateBackupPoms=false
git commit -am "chore: release 0.1.0"
mvn versions:set -DnewVersion=0.2.0-SNAPSHOT -DgenerateBackupPoms=false
git commit -am "chore: prepare 0.2.0-SNAPSHOT"
git push -u origin chore/release-0.1.0
gh pr create --fill
```

Scalamy przez **rebase** (nie squash), a potem tagujemy commit z wydaniem:

```sh
git switch main && git pull
git tag -a v0.1.0 -m "Release 0.1.0" "$(git log -1 --format=%H --grep='^chore: release 0.1.0$')"
git push origin v0.1.0
```

Workflow `Release` tworzy GitHub Release z `.jar` i dokumentacją.

### Przykładowe zapytania

Endpoint: `POST /api/json`, body to dokument JSON. Każda transformacja ma własny, opcjonalny parametr zapytania; nieznane parametry są ignorowane.

Bez transformacji JSON wraca w formie zwartej (bez białych znaków):

```sh
curl -X POST 'localhost:8080/api/json' \
     -H 'Content-Type: application/json' \
     -d '{"a": 1, "b": [1, 2]}'
# {"a":1,"b":[1,2]}
```

```sh
curl -X POST 'localhost:8080/api/json?format=pretty' \
     -H 'Content-Type: application/json' \
     -d '{"a": 1, "b": [1, 2]}'
# {
#   "a" : 1,
#   "b" : [ 1, 2 ]
# }
```

HTTPie:

```sh
http POST localhost:8080/api/json a:=1 b:='[1, 2]'
http POST localhost:8080/api/json < data.json
```

Dostępne transformacje:

- `keep=...` – pozostawia tylko podane własności
- `remove=...` – usuwa podane własności
- `format=minify` – zwarty format
- `format=pretty` – format z wcięciami

`keep` i `remove` nie mogą być użyte razem. Minify i pretty wykluczają się same przez to, że `format` przyjmuje jedną wartość.

#### Pozostawienie wybranych własności (`keep`)

Nazwy własności podaje się po przecinku (`keep=id,name`) albo w kilku parametrach (`keep=id&keep=name`). Sam parametr włącza filtr. Filtr działa na każdym poziomie zagnieżdżenia, także w obiektach wewnątrz tablic:

```sh
curl -X POST 'localhost:8080/api/json?keep=users,name' \
     -H 'Content-Type: application/json' \
     -d '{"users": [{"name": "a", "age": 1}, {"name": "b"}], "total": 2}'
# {"users":[{"name":"a"},{"name":"b"}]}
```

- Wielkość liter ma znaczenie: `keep=Name` nie zostawi własności `name`.
- Obiekt nadrzędny też musi być na liście, żeby filtr zszedł do jego środka. Samo `keep=name` dla `{"user": {"name": "a"}}` zwróci `{}`, a `keep=user,name` zwróci `{"user":{"name":"a"}}`.
- Filtr działa też wewnątrz zostawionych obiektów: `keep=user` dla `{"user": {"name": "a"}}` zwróci `{"user":{}}`.
- Kształt danych się nie zmienia: obiekt bez pasujących własności zostaje jako `{}`.

#### Usunięcie wybranych własności (`remove`)

Nazwy własności podaje się tak samo jak w `keep`: po przecinku (`remove=id,age`) albo w kilku parametrach (`remove=id&remove=age`). Sam parametr włącza filtr. Własności są usuwane na każdym poziomie zagnieżdżenia, także z obiektów wewnątrz tablic; pozostałe zostają bez zmian:

```sh
curl -X POST 'localhost:8080/api/json?remove=age' \
     -H 'Content-Type: application/json' \
     -d '{"users": [{"name": "a", "age": 1}, {"name": "b"}], "age": 2}'
# {"users":[{"name":"a"},{"name":"b"}]}
```

- Wielkość liter ma znaczenie: `remove=Name` nie usunie własności `name`.
- Usunięta własność znika razem z całą zawartością: `remove=user` dla `{"user": {"name": "a"}, "id": 1}` zwróci `{"id":1}`.
- Kształt danych się nie zmienia: obiekt, z którego usunięto wszystkie własności, zostaje jako `{}`.

#### Format wyjścia (`format`)

Domyślnie odpowiedź jest zwarta, bez białych znaków. Parametr `format` wybiera format jawnie i przyjmuje jedną wartość – `minify` albo `pretty`:

```sh
curl -X POST 'localhost:8080/api/json?format=minify' \
     -H 'Content-Type: application/json' \
     -d '{"a": 1, "b": [1, 2]}'
# {"a":1,"b":[1,2]}
```

- Wielkość liter ma znaczenie: `format=Minify` zwróci błąd.
- Można łączyć z filtrami: `?keep=id&format=pretty` najpierw filtruje, potem ustawia format wyjścia.
- Kształt danych się nie zmienia: zmieniają się tylko białe znaki między tokenami, te wewnątrz wartości zostają.
- `minify` i `pretty` wykluczają się same: `format` przyjmuje jedną wartość, więc nie da się poprosić o oba naraz.

#### Porównanie tekstów (`/api/diff`)

Endpoint: `POST /api/diff`, body to obiekt z dwoma tekstami `left` i `right` (np. dokumenty JSON). Zwraca numery (od 1) linii, które się różnią:

```sh
curl -X POST 'localhost:8080/api/diff' \
     -H 'Content-Type: application/json' \
     -d '{"left": "{\n  \"a\": 1,\n  \"b\": 2\n}", "right": "{\n  \"a\": 9,\n  \"b\": 2\n}"}'
# {"lines":[2]}
```

- Porównywane są linie o tym samym numerze, z uwzględnieniem białych znaków.
- Nadmiarowe linie dłuższego tekstu są różnicą: pusty tekst różni się od każdej linii drugiego.
- Dwa puste teksty nie mają różnic: `{"lines":[]}`.
- `\r\n` i `\n` są równoważne, końcowy znak nowej linii nie tworzy nowej linii.

#### Błędy

Niepoprawne zapytanie zwraca `400 Bad Request` z opisem błędu:

```sh
curl -X POST 'localhost:8080/api/json?keep=' \
     -H 'Content-Type: application/json' \
     -d '{"a": 1}'
# {"error":"Parameter keep requires at least one property"}
```

- niepoprawny JSON → `{"error": "Invalid JSON: ..."}`
- puste body → `{"error": "Request body is empty"}`
- `keep` bez nazw własności (`keep=`, `keep=,`) → `{"error": "Parameter keep requires at least one property"}`
- `remove` bez nazw własności (`remove=`, `remove=,`) → `{"error": "Parameter remove requires at least one property"}`
- `keep` razem z `remove` → `{"error": "Transforms keep and remove cannot be used together"}`
- nieobsługiwana wartość `format` (`format=`, `format=abc`) → `{"error": "Parameter format must be one of: minify, pretty"}`
- `/api/diff` bez tekstu `left` lub `right` albo z wartością niebędącą tekstem → `{"error": "Fields left and right must be strings"}`
