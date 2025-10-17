package ru.mirea.hidden.tests;

import org.junit.jupiter.api.*;
import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.card.ManaType;
import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.*;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Tag("game-logic-tests")
@DisplayName("Тестирование игрового функционала")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class GameLogicTest {
    private static String userSubfolder;

    private final Map<String, Class<?>[]> requiredImplements =
            Map.of(
                    "GameEngineImpl", new Class[]{GameIO.class, BattleSystem.class, GameDisplayContext.class},
                    "BattleSystemImpl", new Class[]{BattleContext.class},
                    "BattleContextImpl", new Class[]{},
                    "ConsoleDisplayContext", new Class[]{},
                    "GameIOImpl", new Class[]{}
            );

    @BeforeAll
    @DisplayName("Получаем пользовательский пакет внутри ru.mirea.magic")
    static void getUserPackageSubfolder() {
        System.out.println(">>Получение пользовательского пакета внутри ru.mirea.magic<<");

        File packageDir = FilePathUtils.getPackageDir();

        Assertions.assertNotEquals(0, packageDir.listFiles().length, "❌ Директория пуста");

        File userSubfolderDir = FilePathUtils.extractUserSubfolderDir(packageDir.listFiles());

        Assertions.assertNotNull(userSubfolderDir, "❌ Директория студента не найдена");

        userSubfolder = userSubfolderDir.getName();

        System.out.printf("✅ Пакет найден: %s%n", userSubfolder);
    }

    @Test
    @Order(1)
    void implementationsExists() {
        System.out.println(">>Проверка наличия реализаций классов<<");

        for (String className : requiredImplements.keySet()) {
            System.out.printf("Проверка: %s%n", className);
            Assertions.assertDoesNotThrow(() -> {
                Class<?>[] parameters = requiredImplements.get(className);

                Object[] params = new Object[parameters.length];

                ReflectionTestUtils.getClass("magic." + userSubfolder, className).getDeclaredConstructor(parameters).newInstance(params);
                System.out.printf("✅Реализация %s найдена%n", className);
            }, "❌ Реализация %s отсутствует".formatted(className));
        }
    }

    @Test
    @Order(2)
    @DisplayName("Проверка создания карты из тестового файла")
    void createCardTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, IOException {
        System.out.println(">>Проверка создания карты из тестового файла<<");

        GameIO gameIO = (GameIO) ReflectionTestUtils.getClass("magic." + userSubfolder, "GameIOImpl").getDeclaredConstructor().newInstance();

        InputStream resourceAsStream = getClass().getResourceAsStream("/test-card.txt");

        if (Objects.isNull(resourceAsStream)) {
            Assertions.fail("Не найден файл test-card.txt");
        }

        CreatureCard creatureCard = gameIO.cardLoad("src/test/resources/test-card.txt");

        Assertions.assertNotNull(creatureCard, "❌ Загрузка карты возвращает null");

        Assertions.assertEquals("D'Avenant Healer", creatureCard.getName(), "❌ Некорректная загрузка карты");

        System.out.println("✅ Карта загружена корректно");
    }

    @Test
    @Order(3)
    @DisplayName("Тестирование контекста битвы")
    void battleContextTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, IOException {
        System.out.println(">>Тестирование контекста битвы<<");

        BattleContext battleContext = (BattleContext) ReflectionTestUtils.getClass("magic." + userSubfolder, "BattleContextImpl").getDeclaredConstructor().newInstance();

        GameIO gameIO = (GameIO) ReflectionTestUtils.getClass("magic." + userSubfolder, "GameIOImpl").getDeclaredConstructor().newInstance();

        CreatureCard keenCard = gameIO.cardLoad("src/test/resources/keen.txt");

        CreatureCard davenantCard = gameIO.cardLoad("src/test/resources/test-card.txt");

        System.out.println(">>Проверка фазы нанесения урона<<");

        System.out.printf("""
                        Карты до нанесения урона
                        %s: %d/%d
                        %s: %d/%d
                        %n""", keenCard.getName(), keenCard.getPower(), keenCard.getToughness(),
                davenantCard.getName(), davenantCard.getPower(), davenantCard.getToughness());

        battleContext.dealDamagePhase(keenCard, davenantCard);

        System.out.printf("""
                        Карты после нанесения урона
                        %s: %d/%d
                        %s: %d/%d
                        %n""", keenCard.getName(), keenCard.getPower(), keenCard.getToughness(),
                davenantCard.getName(), davenantCard.getPower(), davenantCard.getToughness());

        Assertions.assertTrue(davenantCard.getToughness() <= 0);

        System.out.println("✅ Тест фазы пройден");

        System.out.println(">>Проверка фазы блокирования<<");

        System.out.printf("""
                        Карты до блокирования
                        %s: %d/%d
                        %s: %d/%d
                        %n""", keenCard.getName(), keenCard.getPower(), keenCard.getToughness(),
                davenantCard.getName(), davenantCard.getPower(), davenantCard.getToughness());

        battleContext.blockDamagePhase(davenantCard, keenCard);

        System.out.printf("""
                        Карты после блокирования
                        %s: %d/%d
                        %s: %d/%d
                        %n""", keenCard.getName(), keenCard.getPower(), keenCard.getToughness(),
                davenantCard.getName(), davenantCard.getPower(), davenantCard.getToughness());

        Assertions.assertTrue(keenCard.getToughness() <= 0);

        System.out.println("✅ Тест фазы пройден");

        System.out.println(">>Проверка фазы оценки здоровья<<");

        System.out.printf("""
                        Состояние карт
                        %s: %d/%d
                        %s: %d/%d
                        %n""", keenCard.getName(), keenCard.getPower(), keenCard.getToughness(),
                davenantCard.getName(), davenantCard.getPower(), davenantCard.getToughness());

        CreatureCard winnerCard = battleContext.checkToughnessPhase(List.of(keenCard, davenantCard));

        Assertions.assertNull(winnerCard, "❌ Должна быть ничья");

        System.out.println("✅ Тест фазы пройден");
    }

    @Test
    @Order(4)
    @DisplayName("Тестирование боевой системы")
    void battleSystemTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, IOException {

        System.out.println(">>Тестирование боевой системы<<");

        BattleContext battleContext = (BattleContext) ReflectionTestUtils.getClass("magic." + userSubfolder, "BattleContextImpl").getDeclaredConstructor().newInstance();

        BattleSystem battleSystem = (BattleSystem) ReflectionTestUtils.getClass("magic." + userSubfolder, "BattleSystemImpl").getDeclaredConstructor(BattleContext.class).newInstance(battleContext);

        GameIO gameIO = (GameIO) ReflectionTestUtils.getClass("magic." + userSubfolder, "GameIOImpl").getDeclaredConstructor().newInstance();

        Student playerOne = gameIO.playerLoad("src/test/resources/testPlayerOne.txt");

        Student playerTwo = gameIO.playerLoad("src/test/resources/testPlayerTwo.txt");

        Assertions.assertNotNull(playerOne, "❌ Загрузка игрока 1 возвращает null");

        Assertions.assertNotNull(playerTwo, "❌ Загрузка игрока 2 возвращает null");

        Assertions.assertNotNull(playerOne.getCard(), "❌ Карта игрока 1 не загружена");

        Assertions.assertNotNull(playerTwo.getCard(), "❌ Карта игрока 2 не загружена");

        System.out.println(">>Подготовка к матчу<<");

        battleSystem.prepareMatch(playerOne, playerTwo);

        System.out.println(">>Старт битвы<<");

        Student winner = battleSystem.startBattle();

        if (Objects.nonNull(winner)) {
            System.out.printf("Победитель %s с картой %s%n", winner.getFirstName(), winner.getCard().getName());
        } else {
            System.out.println("Ничья!");
        }

        System.out.println("✅ Тест боевой системы пройден");
    }

    @Test
    @Order(5)
    @DisplayName("Тестирование игрового цикла")
    void gameEngineLoopTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {

        System.out.println(">>Тестирование игрового цикла<<");

        BattleContext battleContext = (BattleContext) ReflectionTestUtils.getClass("magic." + userSubfolder, "BattleContextImpl").getDeclaredConstructor().newInstance();

        BattleSystem battleSystem = (BattleSystem) ReflectionTestUtils.getClass("magic." + userSubfolder, "BattleSystemImpl").getDeclaredConstructor(BattleContext.class).newInstance(battleContext);

        GameIO gameIO = (GameIO) ReflectionTestUtils.getClass("magic." + userSubfolder, "GameIOImpl").getDeclaredConstructor().newInstance();

        GameDisplayContext gameDisplayContext = (GameDisplayContext) ReflectionTestUtils.getClass("magic." + userSubfolder, "ConsoleDisplayContext").getDeclaredConstructor().newInstance();

        GameEngine gameEngine = (GameEngine) ReflectionTestUtils.getClass("magic." + userSubfolder, "GameEngineImpl").getDeclaredConstructor(GameIO.class, BattleSystem.class, GameDisplayContext.class).newInstance(gameIO, battleSystem, gameDisplayContext);

        System.out.println(">>Запуск игрового цикла<<");

        Assertions.assertDoesNotThrow(gameEngine::startGameLoop, "❌ произошла ошибка во время выполнения игрового цикла");
    }

    @Test
    @Order(6)
    @DisplayName("Тестирование методов InputCard, ExportCard из GameIO")
    void gameIOTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, IOException {
        System.out.println(">>Тестирование методов InputCard, ExportCard GameIO<<");

        GameIO gameIO = (GameIO) ReflectionTestUtils.getClass("magic." + userSubfolder, "GameIOImpl").getDeclaredConstructor().newInstance();

        CreatureCard creatureCard = gameIO.cardLoad("src/test/resources/test-card.txt");

        gameIO.cardExport(creatureCard);

        File serializedCard = new File(creatureCard.getName() + ".crd");
        Assertions.assertTrue(serializedCard.exists(), "❌ Ошибка, файл карты %s не найден".formatted(creatureCard.getName()));

        System.out.println("✅ Файл карты создан");

        try {
            CreatureCard card = gameIO.cardImport(creatureCard.getName() + ".crd");
            System.out.println("✅ Файл карты загружен, проверка полей");
            Assertions.assertTrue(allFieldsAreCorrect(card), "❌ Поля карты %s загружены некорректно %s".formatted(creatureCard.getName(), creatureCard.toString()));
        } catch (IOException e) {
            System.out.printf("Параметр названия карты %s с расширением .crd не сработал - пробуем другой вариант%n", creatureCard.getName());

            Assertions.assertDoesNotThrow(() -> {
                CreatureCard card = gameIO.cardImport(creatureCard.getName());
                System.out.println("✅ Файл карты загружен, проверка полей");
                Assertions.assertTrue(allFieldsAreCorrect(card), "❌ Поля карты %s загружены некорректно %s".formatted(creatureCard.getName(), creatureCard.toString()));
            }, "❌ произошла ошибка во время загрузки карты %s".formatted(creatureCard.getName()));
        }

        System.out.println("✅ Тест сериализации и десериализации пройден");
    }

    private boolean allFieldsAreCorrect(CreatureCard deserializedCard) {
        return deserializedCard.getName().equals("D'Avenant Healer") &&
                deserializedCard.getPower() == 1 &&
                deserializedCard.getToughness() == 2 &&
                deserializedCard.getManaCost().getGenericMana() == 1 &&
                deserializedCard.getManaCost().getColoredMana().containsKey(ManaType.WHITE) &&
                deserializedCard.getManaCost().getColoredMana().get(ManaType.WHITE) == 2 &&
                deserializedCard.getAbilities().isEmpty() &&
                deserializedCard.getOracleText().isEmpty();
    }

    @Test
    @DisplayName("Тестирование турнирной системы")
    @Order(7)
    void tournamentLocalTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, IOException {
        System.out.println(">>Тестирование турнирной системы<<");

        TournamentComponent tournamentComponent = (TournamentComponent) ReflectionTestUtils.getClass("magic." + userSubfolder, "TournamentComponentImpl").getDeclaredConstructor().newInstance();

        GameIO gameIO = (GameIO) ReflectionTestUtils.getClass("magic." + userSubfolder, "GameIOImpl").getDeclaredConstructor().newInstance();

        List<Student> players = new ArrayList<>();

        for (int i = 1; i < 9; i++) {
            Student player = gameIO.playerLoad("src/test/resources/player%d.txt".formatted(i));
            players.add(player);
        }

        Assertions.assertDoesNotThrow(() -> {
            Student winner = tournamentComponent.startTournamentLocal(players);

        }, "❌ произошла ошибка во время проведения турнира");
    }

    @Test
    @DisplayName("Тестирование создания и подключения к серверу")
    @Order(8)
    void createServerTest() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, IOException {
        System.out.println(">>Тестирование создания и подключения к серверу<<");

        GameIO gameIO = (GameIO) ReflectionTestUtils.getClass("magic." + userSubfolder, "GameIOImpl").getDeclaredConstructor().newInstance();

        GameServer gameServer = (GameServer) ReflectionTestUtils.getClass("magic." + userSubfolder, "SocketServerComponent").getDeclaredConstructor().newInstance();

        try (ExecutorService service = Executors.newSingleThreadExecutor()) {
            service.submit(() -> {
                try {
                    gameServer.startServer();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            service.shutdown();

            NetClient netClient = (NetClient) ReflectionTestUtils.getClass("magic." + userSubfolder, "NetClientComponent").getDeclaredConstructor().newInstance();

            Student student = gameIO.playerLoad("player1.txt");

            Assertions.assertDoesNotThrow(() -> {
                netClient.connectToServer("0.0.0.0:27015", student);
            }, "❌ Ошибка при подключении к серверу");
        }
    }

    @Test
    @DisplayName("Тестирование базы данных")
    @Order(9)
    void databaseService() throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, IOException, SQLException {
        DatabaseService databaseService = (DatabaseService) ReflectionTestUtils.getClass("magic." + userSubfolder, "JDBCService").getDeclaredConstructor().newInstance();

        Assertions.assertDoesNotThrow(() -> {
            Student kseno = databaseService.findStudentByUsername("kseno");

            Assertions.assertNotNull(kseno, "❌ Объект игрока kseno не должен вернуть null");

        }, "❌ Ошибка при подключении к базе данных");

    }
}
