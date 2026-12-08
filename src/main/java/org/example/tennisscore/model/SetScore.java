package org.example.tennisscore.model;


import lombok.Getter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


public class SetScore implements Score {

    // Сейчас в классе есть Map со счётом для каждой стороны, флаг для тай-брейка и отдельные поля для обычного гейма и тай-брейка.
        // Вместо этого можно иметь коллекцию геймов/тай-брейков (по общему интерфейсу) и наполнять её по ходу игры.
        // Это больше соответствовало бы реальному теннисному матчу.
        // А также позволило бы не хранить счёт в отдельных переменных, а вычислять его на лету
        // и соответствовало бы принципу Единого источника истины (см. файл "ssot-principle.md" в этом же пакете).

    // Все магические числа лучше вынести в `private static final` константы с понятными именами.
        // Даже если при разработке их значения кажутся очевидными.
        // Именованная константа делает код более семантически понятным,
        // а также позволяет при необходимости менять значение в одном месте.

    // В сете всего две стороны — создавать Map для сопоставления их со счётом избыточно.
        // Можно просто хранить два поля для счёта каждой стороны.
    private final Map<Side, Integer> games = new HashMap<>();

    // Помимо отдельного поля для тай-брейка, существует ещё и флаг для него.
    @Getter
    private boolean tieBreak = false;

    // Класс содержит поле для тай-брейка даже если в матче не будет сыграно ни одного тай-брейка.
    private final TieBreakScore tieBreakScore = new TieBreakScore();
    private GameScore currentGame = new GameScore();

    public SetScore() {
        games.put(Side.FIRST, 0);
        games.put(Side.SECOND, 0);
    }

    // Можно назвать getRegularGamePoints
    public Point getPoint(Side side) {
        if (tieBreak){
            return null;
        }
        return currentGame.getPoint(side);

    }

    // Можно назвать getTieBreakPoints
    public Integer getTieBreakPoint(Side side){
            if (!tieBreak){
                return null;
            }

            // TieBreakScore в конструкторе сразу заполняет Map двумя нулями,
                // поэтому .isEmpty() никогда не вернёт true — эта проверка бессмысленна.
            if (tieBreakScore.getTieBreakPoints().isEmpty()) {
                return null;
            }
            return tieBreakScore.getTieBreakPoint(side);
        }


    // Для получения счёта в сете лучше сделать метод в духе int getPoints(side),
        // а не возвращать копию внутреннего хранилища счёта.
        // Это сделает контракт класса модели более интуитивным и единообразным с другими классами,
        // а инкапсуляцию более строгой.
    public Map<Side, Integer> getGames() {
        return Collections.unmodifiableMap(games);
    }

    // Логика этого метода излишне усложнена.
        // Метод должен делегировать начисление очка текущему гейму/тай-брейку
        // (которые хранятся в одной коллекции по общему интерфейсу)
        // и если гейм/тай-брейк завершён, увеличивать счёт в сете.
    @Override
    public void addPoint(Side side) {

        if (isFinished()) {

            // Сообщения в исключениях принято писать на английском языке.
            // Для слоя доменных моделей лучше использовать специально созданные исключения,
                // чтобы была возможность обрабатывать их отдельно от стандартных IllegalStateException.
                // В этом проекте это не критично.
            // Метод isFinished выполняет проверку winner().isPresent(), поэтому .orElseThrow() здесь избыточно.
                // А также если в аргументе есть сомнения, то стоит проверить его отдельно и
                // выбросить подходящее исключение с осмысленным сообщением ДО передачи в другой метод или конструктор.
            throw new IllegalStateException("Сет закончен, победитель: " + winner().orElseThrow());
        }

        if (tieBreak) {
            addTieBreakPoints(side);
            return;
        }

        currentGame.addPoint(side);
        if (!currentGame.isFinished()) {
            return;
        }

        Side gameWinner = currentGame.winner().orElseThrow();
        games.merge(gameWinner, 1, Integer::sum);

        // Локальная переменная int currentGame перекрывает поле класса GameScore currentGame,
            // из-за чего ниже приходится писать this.currentGame.
            // Это ухудшает читаемость, лучше назвать переменную winnerGames.
        int currentGame = games.get(gameWinner);
        int oppositeGame = games.get(gameWinner.opposite());

        // Сложные и составные условия в if ухудшают читаемость кода. Лучше выносить такие условия
            // в отдельный private-метод с понятным названием, которое описывает бизнес-правило.
        if (currentGame == 6 && oppositeGame == 6) {
            tieBreak = true;

            // Из-за return старый завершённый GameScore со счётом 40:x остаётся висеть в поле currentGame, хотя уже начался тай-брейк.
            return;
        }
        if (!isFinished()) {
            this.currentGame = new GameScore();

        }
    }

    // Точнее назвать addTieBreakPoint.
    // TODO: Метод не только добавляет очко в тай-брейке, но и увеличивает счёт в сете, а также сбрасывает флаг tieBreak.
        // Это создаёт неочевидные побочные эффекты и нарушает принцип единой ответственности (SRP) на уровне метода.
    private void addTieBreakPoints(Side side) {
        tieBreakScore.addPoint(side);

        if (tieBreakScore.isFinished()) {
            Side winner = tieBreakScore.winner().orElseThrow(() -> new IllegalStateException("Тай-брейк не закончен"));
            games.merge(winner, 1, Integer::sum);

            // Когда тай-брейк заканчивается, метод делает tieBreak = false.
                // После этого метод isTieBreak() начинает возвращать false, хотя сет завершился именно тай-брейком.
                // Если внешний код (например, рендер табло или маппер) проверит setScore.isTieBreak(),
                // чтобы показать счёт тай-брейка после завершения сета, он получит false и getTieBreakPoint() вернёт null.
            tieBreak = false;


        }

    }

    @Override
    public boolean isFinished() {
        return winner().isPresent();
    }

    @Override
    public Optional<Side> winner() {
        Optional<Side> tieBreakWinner = tieBreakScore.winner();
        if (tieBreakWinner.isPresent()) {
            return tieBreakWinner;
        }
        for (Side side : Side.values()) {
            int currentGame = games.get(side);
            int oppositeGame = games.get(side.opposite());

            // Сложные и составные условия в if ухудшают читаемость кода. Лучше выносить такие условия
                // в отдельный private-метод с понятным названием, которое описывает бизнес-правило.
            if (currentGame >= 6 && currentGame - oppositeGame >= 2) {
                return Optional.of(side);
            }


        }
        return Optional.empty();
    }
}
