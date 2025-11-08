package ru.mirea.magic.sexymans;

import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.*;

import java.io.IOException;
import java.sql.SQLException;

public class GameEngineImpl implements GameEngine {
    private final GameIO gameIO;
    private final BattleSystem battleSystem;
    private final GameDisplayContext displayContext;
    private final DatabaseService databaseService;

    public GameEngineImpl(GameIO gameIO, BattleSystem battleSystem,
                          GameDisplayContext displayContext, DatabaseService databaseService) {
        this.gameIO = gameIO;
        this.battleSystem = battleSystem;
        this.displayContext = displayContext;
        this.databaseService = databaseService;
    }

    @Override
    public Student playerLoad(String username) {
        try {
            return databaseService.findStudentByUsername(username);
        } catch (SQLException e) {
            displayContext.displayText("Ошибка загрузки игрока: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void startGameLoop() throws IOException {
        // Реализация игрового цикла
        return;
    }
}