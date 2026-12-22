# RailTogether

Finds train connections for two people who start from different
places and want to arrive at the same destination at about the same time.

## Requirements
- Java 25

## Setup
Enable the Git hooks once after cloning:

```bash
git config core.hooksPath .githooks
```

## Getting started
```bash
./mvnw spring-boot:run
```

## Development
```bash
./mvnw test               # run tests
./mvnw spotless:apply     # format code
./mvnw compile pmd:check  # static analysis
```

## Data source
Timetable data provided by [Transitous](https://transitous.org).
Sources and licenses: https://transitous.org/sources/

## License
MIT, see [LICENSE](LICENSE)