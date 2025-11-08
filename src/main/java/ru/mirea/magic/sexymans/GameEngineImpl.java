package ru.mirea.magic.sexymans;

import java.io.IOException;
import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.GameEngine;
import ru.mirea.magic.gamelogic.BattleSystem;
import ru.mirea.magic.gamelogic.GameDisplayContext;
import ru.mirea.magic.gamelogic.GameIO;

public class GameEngineImpl implements GameEngine {

    private final GameIO gameIO;
    private final BattleSystem battleSystem;
    private final GameDisplayContext displayContext;

    // Добавляем конструктор с требуемым набором параметров
    public GameEngineImpl(GameIO gameIO, BattleSystem battleSystem, GameDisplayContext displayContext) {
        this.gameIO = gameIO;
        this.battleSystem = battleSystem;
        this.displayContext = displayContext;
    }

    @Override
    public void startGameLoop() throws IOException {
        // Реализация игрового цикла
        return;
    }

    @Override
    public Student playerLoad(String pathToPlayerFile) {
        return null;
    }
}
