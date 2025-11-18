package ru.mirea.magic.sexymans;

import ru.mirea.magic.abilities.*;
import ru.mirea.magic.card.*;
import ru.mirea.magic.gamelogic.DatabaseService;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class DatabaseServiceImpl implements DatabaseService {

    private final Properties databaseProperties;

    public DatabaseServiceImpl(Properties databaseProperties) {
        this.databaseProperties = databaseProperties;
    }

    private Connection createConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(
                databaseProperties.getProperty("magic.database-url"),
                databaseProperties.getProperty("magic.database-username"),
                databaseProperties.getProperty("magic.database-password")
        );

        if (connection.isValid(1)) {
            return connection;
        }
        throw new SQLTimeoutException("Connection is not valid");
    }

    // ДОБАВЛЯЕМ МЕТОДЫ ПАРСИНГА:

    private ManaCost parseManaCost(String manaCostString) {
        if (manaCostString == null || manaCostString.trim().isEmpty()) {
            return new ManaCost(0);
        }

        ManaCost manaCost = new ManaCost(0);

        try {
            // Пример: "{2}{W}{B}" -> парсим стоимость
            String[] parts = manaCostString.split("\\{");
            for (String part : parts) {
                if (part.isEmpty()) continue;

                String cleanPart = part.replace("}", "").trim();

                if (cleanPart.matches("\\d+")) {
                    // Числовая мана
                    manaCost.setGenericMana(Integer.parseInt(cleanPart));
                } else {
                    // Цветная мана
                    ManaType manaType = parseManaType(cleanPart);
                    if (manaType != null) {
                        manaCost.addColoredMana(manaType, 1);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка парсинга мана-стоимости: " + manaCostString);
        }

        return manaCost;
    }

    private ManaType parseManaType(String manaSymbol) {
        return switch (manaSymbol.toUpperCase()) {
            case "W" -> ManaType.WHITE;
            case "U" -> ManaType.BLUE;
            case "B" -> ManaType.BLACK;
            case "R" -> ManaType.RED;
            case "G" -> ManaType.GREEN;
            case "C" -> ManaType.COLORLESS;
            default -> null;
        };
    }

    private CardType parseCardType(String cardTypeString) {
        if (cardTypeString == null || cardTypeString.trim().isEmpty()) {
            return new CardType(SuperType.NONE, "Creature", "");
        }

        SuperType superType = SuperType.NONE;
        String type = "Creature";
        String subType = "";

        try {
            // Пример: "Legendary Creature - Vampire Elf"
            String[] mainParts = cardTypeString.split(" - ");

            if (mainParts.length > 0) {
                String typePart = mainParts[0].trim();

                // Определяем супертип
                if (typePart.contains("Legendary")) {
                    superType = SuperType.LEGENDARY;
                    typePart = typePart.replace("Legendary", "").trim();
                } else if (typePart.contains("Basic")) {
                    superType = SuperType.BASIC;
                    typePart = typePart.replace("Basic", "").trim();
                } else if (typePart.contains("Snow")) {
                    superType = SuperType.SNOW;
                    typePart = typePart.replace("Snow", "").trim();
                }

                // Основной тип
                type = typePart.isEmpty() ? "Creature" : typePart;
            }

            // Подтип
            if (mainParts.length > 1) {
                subType = mainParts[1].trim();
            }

        } catch (Exception e) {
            System.err.println("Ошибка парсинга типа карты: " + cardTypeString);
        }

        return new CardType(superType, type, subType);
    }

    // ОСТАЛЬНЫЕ МЕТОДЫ БЕЗ ИЗМЕНЕНИЙ:

    @Override
    public Student findStudentByID(UUID id) throws SQLException {
        String sql = """
            SELECT s.*, a.username, c.* 
            FROM student s 
            JOIN account a ON s.account_id = a.id 
            JOIN card c ON s.card_id = c.id 
            WHERE s.id = ?
            """;

        try (Connection conn = createConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setObject(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToStudent(rs);
            }
            return null;
        }
    }

    @Override
    public Student findStudentByUsername(String username) throws SQLException {
        String sql = """
            SELECT s.*, a.username, c.* 
            FROM student s 
            JOIN account a ON s.account_id = a.id 
            JOIN card c ON s.card_id = c.id 
            WHERE a.username = ?
            """;

        try (Connection conn = createConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToStudent(rs);
            }
            return null;
        }
    }

    @Override
    public UUID saveStudent(Student student) throws SQLException {
        // Сначала сохраняем карту
        UUID cardId = saveCard((CreatureCard) student.getCard());

        String sql = """
            INSERT INTO student (account_id, username, first_name, last_name, group_id, card_id) 
            VALUES (?, ?, ?, ?, ?, ?) 
            RETURNING id
            """;

        try (Connection conn = createConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Здесь нужно получить account_id из таблицы account
            // Пока используем заглушку
            stmt.setObject(1, UUID.randomUUID()); // account_id
            stmt.setString(2, student.getFirstName()); // username как firstName
            stmt.setString(3, student.getFirstName());
            stmt.setString(4, student.getLastName());
            stmt.setInt(5, 1); // group_id заглушка
            stmt.setObject(6, cardId);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getObject(1, UUID.class);
            }
            throw new SQLException("Failed to save student");
        }
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        // Основные данные студента
        String firstName = rs.getString("first_name");
        String lastName = rs.getString("last_name");
        String group = "Group " + rs.getInt("group_id"); // Преобразуем group_id в строку

        // Создаем карту из данных
        CreatureCard card = mapResultSetToCard(rs);

        return new Student(firstName, lastName, group, card);
    }

    private CreatureCard mapResultSetToCard(ResultSet rs) throws SQLException {
        String name = rs.getString("name");
        ManaCost manaCost = parseManaCost(rs.getString("mana_cost"));
        CardType cardType = parseCardType(rs.getString("card_type"));
        String setTitle = rs.getString("set_title");
        String oracleText = rs.getString("oracle_text");
        int power = rs.getInt("power");
        int toughness = rs.getInt("toughness");

        // Парсим способности из JSON
        String abilitiesJson = rs.getString("abilities");
        Map<Class<? extends Ability>, Ability> abilities = parseAbilitiesFromJson(abilitiesJson);

        return new CreatureCard(name, manaCost, cardType, setTitle, oracleText,
                power, toughness, abilities);
    }

    private Map<Class<? extends Ability>, Ability> parseAbilitiesFromJson(String abilitiesJson) {
        Map<Class<? extends Ability>, Ability> abilities = new HashMap<>();

        if (abilitiesJson != null && !abilitiesJson.trim().isEmpty()) {
            // Простой парсинг JSON (для продакшена лучше использовать Jackson/Gson)
            String[] abilityArray = abilitiesJson.split("\\},\\s*\\{");
            for (String abilityStr : abilityArray) {
                if (abilityStr.contains("\"ability\"")) {
                    String abilityName = abilityStr.split(":")[1]
                            .replace("\"", "")
                            .replace("}", "")
                            .replace("{", "")
                            .trim();

                    Ability ability = createAbilityFromName(abilityName);
                    if (ability != null) {
                        abilities.put(ability.getClass(), ability);
                    }
                }
            }
        }
        return abilities;
    }

    private Ability createAbilityFromName(String abilityName) {
        return switch (abilityName.toLowerCase()) {
            case "deathtouch" -> new DeathtouchAbility("deathtouch");
            case "firststrike" -> new FirstStrikeAbility("firststrike");
            case "flying" -> new FlyingAbility("flying");
            case "haste" -> new HasteAbility("haste");
            case "lifelink" -> new LifelinkAbility("lifelink");
            case "trample" -> new TrampleAbility("trample");
            case "vigilance" -> new VigilanceAbility("vigilance");
            default -> null;
        };
    }

    private UUID saveCard(CreatureCard card) throws SQLException {
        String sql = """
            INSERT INTO card (name, mana_cost, card_type, set_title, oracle_text, power, toughness, abilities) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?::jsonb) 
            RETURNING id
            """;

        try (Connection conn = createConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, card.getName());
            stmt.setString(2, card.getManaCost().toString());
            stmt.setString(3, card.getCardType().toString());
            stmt.setString(4, card.getSetTitle());
            stmt.setString(5, card.getOracleText());
            stmt.setInt(6, card.getPower());
            stmt.setInt(7, card.getToughness());
            stmt.setString(8, convertAbilitiesToJson(card.getAbilities()));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getObject(1, UUID.class);
            }
            throw new SQLException("Failed to save card");
        }
    }

    private String convertAbilitiesToJson(List<Ability> abilities) {
        if (abilities.isEmpty()) {
            return "[]";
        }

        String json = abilities.stream()
                .map(ability -> "{\"ability\":\"" + ability.getAbilityName() + "\"}")
                .collect(Collectors.joining(", "));

        return "[" + json + "]";
    }
}