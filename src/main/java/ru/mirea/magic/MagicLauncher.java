package ru.mirea.magic;

import ru.mirea.magic.gamelogic.*;
import ru.mirea.magic.sexymans.*;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

public class MagicLauncher {
    public static void main(String[] args) {
        try {
            // Загрузка конфигурации БД
            Properties dbProps = new Properties();
            dbProps.load(Files.newInputStream(Paths.get("database.properties")));

            // Создание сервиса БД
            DatabaseService databaseService = new DatabaseServiceImpl(dbProps);

            // Создание остальных компонентов
            GameIO gameIO = new GameIOImpl();
            BattleContext battleContext = new BattleContextImpl();
            BattleSystem battleSystem = new BattleSystemImpl(battleContext);
            GameDisplayContext display = new ConsoleDisplayContext();

            // Создание движка с БД
            GameEngine engine = new GameEngineImpl(gameIO, battleSystem, display, databaseService);

            // Запуск игры
            engine.startGameLoop();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}