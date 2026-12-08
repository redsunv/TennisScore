# Роадмап рефакторинга по файлам

Это упорядоченный список файлов, которые следует исправлять в соответствии с замечаниями в комментариях. Рекомендую двигаться последовательно.

Файлы, не указанные в списке, можно исправлять в любом порядке.

### Шаг 1: Entity и слой доступа к данным

- `/entity/Player.java`
- `/entity/Match.java`
- `/dao/PlayerDao.java`
- `/dao/MatchDao.java`

### Шаг 2: Доменные модели

- `/model/Side.java`
- `/model/Point.java`
- `/model/Score.java`
- `/model/GameScore.java`
- `/model/TieBreakScore.java`
- `/model/SetScore.java`
- `/model/TennisMatch.java`
- `/service/ActiveMatch.java`

### Шаг 3: Сервисный слой

- `/service/PlayerService.java`
- `/service/MatchesService.java`

### Шаг 4: Контроллеры и DTO

- `/controller/PlayerController.java`
- `/controller/MatchesController.java`
- `/dto/*`

### Шаг 5: Конфигурация, мапперы, валидаторы, обработка исключений

- `/config/DatabaseConfig.java`
- `/validator/PlayerNameValidator.java`
- `/exception/error/GlobalExceptionHandler.java`
- `/exception/*`

