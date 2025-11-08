package ru.mirea.magic;

import ru.mirea.magic.card.Student;
import ru.mirea.magic.sexymans.*;
import ru.mirea.magic.gamelogic.*;

import java.io.FileInputStream;
import java.util.Properties;

public class MagicLauncher {
    public static void main(String[] args) {
        try {
            System.out.println("🚀 Запуск Magic The Gathering...");

            // Загрузка конфигурации БД
            Properties dbProps = new Properties();
            dbProps.load(new FileInputStream("database.properties"));

            System.out.println("📡 Подключение к базе данных...");

            // Создание сервиса БД
            DatabaseService databaseService = new DatabaseServiceImpl(dbProps);

            // Создание остальных компонентов
            GameIO gameIO = new GameIOImpl();
            BattleContext battleContext = new BattleContextImpl();
            BattleSystem battleSystem = new BattleSystemImpl(battleContext);
            GameDisplayContext display = new ConsoleDisplayContext();

            // Создание движка с БД
            GameEngine engine = new GameEngineImpl(gameIO, battleSystem, display, databaseService);

            System.out.println("🎮 Игра готова к запуску!");

            // Тестовый запуск - загрузка студента из БД
            Student player = databaseService.findStudentByUsername("ivanov");
            if (player != null) {
                System.out.println("✅ Игрок загружен: " + player.getFirstName() + " " + player.getLastName());
                System.out.println("🎴 Карта: " + player.getCard().getName());
            } else {
                System.out.println("❌ Игрок не найден в базе данных");
            }

            // Запуск игры
            // engine.startGameLoop();

        } catch (Exception e) {
            System.err.println("❌ Ошибка запуска: " + e.getMessage());
            e.printStackTrace();
        }
    }
}