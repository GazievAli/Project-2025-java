package ru.mirea.magic.sexymans;

import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class GameEngineImpl implements GameEngine {

    private final GameIO gameIO;
    private final BattleSystem battleSystem;
    private final GameDisplayContext displayContext;
    private final Scanner scanner;

    public GameEngineImpl(GameIO gameIO, BattleSystem battleSystem, GameDisplayContext displayContext) {
        this.gameIO = gameIO;
        this.battleSystem = battleSystem;
        this.displayContext = displayContext;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void startGameLoop() throws IOException {
        boolean running = true;

        while (running) {
            displayMainMenu();
            int choice = 6;//getUserChoice();

            switch (choice) {
                case 1 -> startLocalTournament();
                case 2 -> startServerMode();
                case 3 -> connectToServer();
                case 4 -> sendDataToDatabase();
                case 5 -> runTournamentTests();
                case 6 -> {
                    displayContext.displayText("Выход из программы...");
                    running = false;
                }
                default -> displayContext.displayText("Неверный выбор! Попробуйте снова.");
            }

            if (running) {
                displayContext.displayText("\nНажмите Enter для продолжения...");
                scanner.nextLine();
            }
        }

        scanner.close();
    }

    private void displayMainMenu() {
        displayContext.displayText("\n" + "=".repeat(50));
        displayContext.displayText("           ГЛАВНОЕ МЕНЮ MAGIC TOURNAMENT");
        displayContext.displayText("=".repeat(50));
        displayContext.displayText("1. Запуск локального турнира");
        displayContext.displayText("2. Запуск режима сервера");
        displayContext.displayText("3. Подключение к серверу");
        displayContext.displayText("4. Отправка данных в БД");
        displayContext.displayText("5. Тестирование турнирной системы");
        displayContext.displayText("6. Выход");
        displayContext.displayText("=".repeat(50));
        displayContext.displayText("Выберите действие (1-6): ");
    }

    private int getUserChoice() {
        try {
            String input = scanner.nextLine().trim();
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void startLocalTournament() {
        displayContext.displayText("\n=== ЗАПУСК ЛОКАЛЬНОГО ТУРНИРА ===");

        try {
            // Загружаем игроков из локальных файлов
            List<Student> players = loadLocalPlayers();

            if (players.isEmpty()) {
                displayContext.displayText("Не удалось загрузить игроков!");
                return;
            }

            if (players.size() < 2 || (players.size() & (players.size() - 1)) != 0) {
                displayContext.displayText("Количество игроков должно быть степенью двойки (2, 4, 8, 16...)");
                displayContext.displayText("Загружено игроков: " + players.size());
                return;
            }

            displayContext.displayText("Загружено игроков: " + players.size());
            for (int i = 0; i < players.size(); i++) {
                Student p = players.get(i);
                displayContext.displayText((i + 1) + ". " + p.getFirstName() + " " + p.getLastName() + 
                    " - " + p.getCard().getName());
            }

            // Создаём турнирный компонент и запускаем турнир
            TournamentComponent tournament = new TournamentComponentImpl(battleSystem);
            Student winner = tournament.startTournamentLocal(players);

            if (winner != null) {
                displayContext.displayText("\n🏆 ПОБЕДИТЕЛЬ ТУРНИРА: " + 
                    winner.getFirstName() + " " + winner.getLastName());
            } else {
                displayContext.displayText("\nТурнир завершился без победителя");
            }

        } catch (IOException e) {
            displayContext.displayText("Ошибка при загрузке игроков: " + e.getMessage());
        }
    }

    private List<Student> loadLocalPlayers() throws IOException {
        List<Student> players = new ArrayList<>();

        // Пытаемся загрузить игроков из файлов в корне проекта
        String[] playerFiles = {
            "Daniil.txt",
        };

        for (String filename : playerFiles) {
            try {
                Student player = gameIO.playerLoad(filename);
                if (player != null) {
                    players.add(player);
                }
            } catch (IOException e) {
                // Файл не найден, пропускаем
            }
        }

        return players;
    }

    private void startServerMode() {
        displayContext.displayText("\n=== ЗАПУСК РЕЖИМА СЕРВЕРА ===");

        try {
            TournamentComponent tournament = new TournamentComponentImpl(battleSystem);
            GameServer server = new SocketServerComponent();

            displayContext.displayText("Запуск сервера...");
            server.startServer();

            displayContext.displayText("Сервер работает. Ожидание подключения игроков...");
            displayContext.displayText("Для остановки нажмите Enter");
            scanner.nextLine();

        } catch (IOException e) {
            displayContext.displayText("Ошибка при запуске сервера: " + e.getMessage());
        }
    }

    private void connectToServer() {
        displayContext.displayText("\n=== ПОДКЛЮЧЕНИЕ К СЕРВЕРУ ===");

        try {
            displayContext.displayText("Введите адрес сервера (например, localhost:27015): ");
            String address = scanner.nextLine().trim();

            if (address.isEmpty()) {
                address = "localhost:27015";
                displayContext.displayText("Используется адрес по умолчанию: " + address);
            }

            // Создаём игрока для отправки
            displayContext.displayText("\nВведите данные игрока:");
            displayContext.displayText("Имя: ");
            String firstName = scanner.nextLine().trim();

            displayContext.displayText("Фамилия: ");
            String lastName = scanner.nextLine().trim();

            displayContext.displayText("Группа: ");
            String group = scanner.nextLine().trim();

            displayContext.displayText("Username: ");
            String username = scanner.nextLine().trim();

            // Загружаем карту из файла или создаём тестовую
            displayContext.displayText("Имя файла с картой (или Enter для пропуска): ");
            String cardFile = scanner.nextLine().trim();

            Student player;
            if (!cardFile.isEmpty()) {
                player = gameIO.playerLoad(cardFile);
                if (player == null) {
                    displayContext.displayText("Не удалось загрузить карту из файла");
                    return;
                }
            } else {
                // Создаём игрока без карты (нужно будет загрузить карту отдельно)
                displayContext.displayText("Загрузка карты из базового файла...");
                player = gameIO.playerLoad("Daniil.txt");
                if (player == null) {
                    displayContext.displayText("Не удалось загрузить базовую карту");
                    return;
                }
            }

            // Обновляем данные игрока
            Student finalPlayer = new Student(lastName, firstName, group, player.getCard());
            finalPlayer.setUsername(username);

            // Подключаемся к серверу
            NetClient client = new NetClientComponent();
            displayContext.displayText("\nПодключение к серверу " + address + "...");
            client.connectToServer(address, finalPlayer);

        } catch (IOException e) {
            displayContext.displayText("Ошибка при подключении к серверу: " + e.getMessage());
        }
    }

    private void sendDataToDatabase() {
        displayContext.displayText("\n=== ОТПРАВКА ДАННЫХ В БД ===");

        try {
            JDBCService dbService = new JDBCService(gameIO);

            displayContext.displayText("Выберите действие:");
            displayContext.displayText("1. Сохранить нового игрока");
            displayContext.displayText("2. Найти игрока по username");
            displayContext.displayText("3. Найти игрока по UUID");
            displayContext.displayText("Ваш выбор: ");

            int choice = 1; //getUserChoice();

            switch (choice) {
                case 1 -> savePlayerToDatabase(dbService);
                case 2 -> findPlayerByUsername(dbService);
                case 3 -> findPlayerByUUID(dbService);
                default -> displayContext.displayText("Неверный выбор");
            }

            dbService.close();

        } catch (Exception e) {
            displayContext.displayText("Ошибка при работе с БД: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void savePlayerToDatabase(JDBCService dbService) throws IOException {
        displayContext.displayText("\n--- Сохранение игрока в БД ---");

        displayContext.displayText("Имя файла игрока для загрузки: ");
        String filename = "Daniil.txt"; //scanner.nextLine().trim();

        Student player = gameIO.playerLoad(filename);
        if (player == null) {
            displayContext.displayText("Не удалось загрузить игрока из файла");
            return;
        }

        displayContext.displayText("Username для игрока: ");
        String username = "Daniil"; //scanner.nextLine().trim();
        player.setUsername(username);

        displayContext.displayText("Email для аккаунта: ");
        String email = "ilyushin.d.d@edu.mirea.ru"; //scanner.nextLine().trim();

        displayContext.displayText("Хэшированный пароль (используйте https://bcrypt-generator.com с rounds=12): ");
        String password = "$2a$12$bYwYu0xM3cHIqJjITuez2u75UZybHtuDNL1NHQKk6CtsAoxjv.LWy"; //scanner.nextLine().trim();

        UUID playerId = dbService.sendStudent(player, email, password);
        if (playerId != null) {
            displayContext.displayText("✓ Игрок сохранён в БД с ID: " + playerId);
            displayContext.displayText("Данные: " + player.getFirstName() + " " + player.getLastName() + 
                " (" + player.getGroup() + ")");
            displayContext.displayText("\nДобавьте эту строку в uuids.txt:");
            displayContext.displayText(username + "=" + playerId);
        } else {
            displayContext.displayText("✗ Ошибка при сохранении игрока");
        }
    }

    private void findPlayerByUsername(JDBCService dbService) {
        displayContext.displayText("\n--- Поиск игрока по username ---");

        displayContext.displayText("Введите username: ");
        String username = scanner.nextLine().trim();

        Student player = dbService.findStudentByUsername(username);

        if (player != null) {
            displayContext.displayText("✓ Игрок найден:");
            displayContext.displayText("Имя: " + player.getFirstName() + " " + player.getLastName());
            displayContext.displayText("Группа: " + player.getGroup());
            displayContext.displayText("Username: " + player.getUsername());
            if (player.getCard() != null && player.getCard() instanceof CreatureCard) {
                CreatureCard card = (CreatureCard) player.getCard();
                displayContext.displayText("Карта: " + card.getName() + 
                    " [" + card.getPower() + "/" + card.getToughness() + "]");
            }
        } else {
            displayContext.displayText("✗ Игрок с username '" + username + "' не найден");
        }
    }

    private void findPlayerByUUID(JDBCService dbService) {
        displayContext.displayText("\n--- Поиск игрока по UUID ---");

        displayContext.displayText("Введите UUID игрока: ");
        String uuidStr = scanner.nextLine().trim();

        try {
            UUID playerId = UUID.fromString(uuidStr);
            Student player = dbService.findStudentByID(playerId);

            if (player != null) {
                displayContext.displayText("✓ Игрок найден:");
                displayContext.displayText("Имя: " + player.getFirstName() + " " + player.getLastName());
                displayContext.displayText("Группа: " + player.getGroup());
                displayContext.displayText("Username: " + player.getUsername());
                if (player.getCard() != null) {
                    displayContext.displayText("Карта: " + player.getCard().getName());
                }
            } else {
                displayContext.displayText("✗ Игрок с ID '" + playerId + "' не найден");
            }
        } catch (IllegalArgumentException e) {
            displayContext.displayText("✗ Неверный формат UUID");
        }
    }

    private void runTournamentTests() {
        displayContext.displayText("\n=== ТЕСТИРОВАНИЕ ТУРНИРНОЙ СИСТЕМЫ ===");
        displayContext.displayText("Выберите тест:");
        displayContext.displayText("1. Турнир на 8 игроков");
        displayContext.displayText("2. Турнир на 4 игрока");
        displayContext.displayText("3. Турнир на 2 игрока");
        displayContext.displayText("4. Запустить все тесты");
        displayContext.displayText("Ваш выбор: ");

        int choice = getUserChoice();
        TournamentTester tester = new TournamentTester();

        switch (choice) {
            case 1 -> tester.testTournament8Players();
            case 2 -> tester.testTournament4Players();
            case 3 -> tester.testTournament2Players();
            case 4 -> {
                tester.testTournament8Players();
                displayContext.displayText("\n" + "=".repeat(60) + "\n");
                tester.testTournament4Players();
                displayContext.displayText("\n" + "=".repeat(60) + "\n");
                tester.testTournament2Players();
            }
            default -> displayContext.displayText("Неверный выбор");
        }
    }

    @Override
    public Student playerLoad(String pathToPlayerFile) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'playerLoad'");
    }
}
