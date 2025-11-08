package ru.mirea.magic.sexymans;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.mirea.magic.card.*;
import ru.mirea.magic.gamelogic.DatabaseService;
import ru.mirea.magic.gamelogic.GameIO;

import java.io.IOException;
import java.sql.*;
import java.util.*;

public class JDBCService implements DatabaseService {

    private final GameIO gameIO;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private Connection connection;

    public JDBCService(GameIO gameIO) {
        this.gameIO = gameIO;
        initializeConnection();
    }

    private void initializeConnection() {
        try {
            ResourceBundle dbConfig = gameIO.resourceLoad("database");
            if (dbConfig == null) {
                System.err.println("Не удалось загрузить database.properties");
                return;
            }

            String url = dbConfig.getString("magic.database-url");
            String username = dbConfig.getString("magic.database-username");
            String password = dbConfig.getString("magic.database-password");

            this.connection = DriverManager.getConnection(url, username, password);

            if (!this.connection.isValid(1)) {
                throw new SQLTimeoutException("Соединение с базой данных не действительно");
            }

            System.out.println("Подключение к базе данных установлено");
        } catch (SQLException e) {
            System.err.println("Ошибка подключения к БД: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public UUID sendStudent(Student student, String email, String password) {
        try {
            // 1. Создаем аккаунт
            UUID accountId = createAccount(email, password);
            if (accountId == null) {
                System.err.println("Не удалось создать аккаунт");
                return null;
            }

            // 2. Создаем карту
            UUID cardId = createCard((CreatureCard) student.getCard());
            if (cardId == null) {
                System.err.println("Не удалось создать карту");
                return null;
            }

            // 3. Создаем студента
            String sql = "INSERT INTO student (account_id, username, firstname, lastname, group_id, card_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setObject(1, accountId);
                stmt.setString(2, student.getUsername());
                stmt.setString(3, student.getFirstName());
                stmt.setString(4, student.getLastName());
                stmt.setInt(5, getOrCreateGroupId(student.getGroup()));
                stmt.setObject(6, cardId);

                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    UUID studentId = (UUID) rs.getObject("id");
                    System.out.println("Студент создан с ID: " + studentId);
                    return studentId;
                }
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при создании студента: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    private UUID createAccount(String email, String password) {
        String sql = "INSERT INTO account (email, password) VALUES (?, ?) RETURNING id";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, password); // Пароль уже должен быть захэширован

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return (UUID) rs.getObject("id");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка создания аккаунта: " + e.getMessage());
        }
        return null;
    }

    private UUID createCard(CreatureCard card) {
        String sql = "INSERT INTO card (name, mana_cost, card_type, set_title, oracle_text, power, toughness, abilities) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?::json) RETURNING id";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, card.getName());
            stmt.setString(2, card.getManaCost().toString());
            stmt.setString(3, card.getCardType().toString());
            stmt.setString(4, card.getSetTitle());
            stmt.setString(5, card.getOracleText());
            stmt.setInt(6, card.getPower());
            stmt.setInt(7, card.getToughness());
            // Здесь передаем список способностей, а не Map
            stmt.setString(8, convertAbilitiesToJson(card.getAbilities()));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return (UUID) rs.getObject("id");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка создания карты: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    private int getOrCreateGroupId(String groupName) {
        // Сначала пытаемся найти группу
        String selectSql = "SELECT id FROM \"group\" WHERE name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(selectSql)) {
            stmt.setString(1, groupName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска группы: " + e.getMessage());
        }

        // Если не нашли, создаем новую
        String insertSql = "INSERT INTO \"group\" (name) VALUES (?) RETURNING id";
        try (PreparedStatement stmt = connection.prepareStatement(insertSql)) {
            stmt.setString(1, groupName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка создания группы: " + e.getMessage());
        }
        return 1; // Возвращаем ID по умолчанию
    }

    // Исправленный метод конвертации списка способностей в JSON
    private String convertAbilitiesToJson(List<Ability> abilities) {
        List<Map<String, String>> abilitiesList = new ArrayList<>();
        for (Ability ability : abilities) {
            Map<String, String> abilityMap = new HashMap<>();
            abilityMap.put("ability", ability.getClass().getSimpleName());
            abilitiesList.add(abilityMap);
        }

        try {
            return objectMapper.writeValueAsString(abilitiesList);
        } catch (IOException e) {
            System.err.println("Ошибка конвертации способностей в JSON: " + e.getMessage());
            return "[]";
        }
    }


    @Override
    public Student findStudentByUsername(String username) {
        String sql = "SELECT * FROM student WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return buildStudentFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения студента по username: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Student findStudentByID(UUID uuid) {
        String sql = "SELECT * FROM student WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, uuid);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return buildStudentFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения студента по UUID: " + e.getMessage());
        }
        return null;
    }

    private Student buildStudentFromResultSet(ResultSet rs) throws SQLException {
        String username = rs.getString("username");
        String firstname = rs.getString("firstname");
        String lastname = rs.getString("lastname");
        int groupId = rs.getInt("group_id");
        UUID cardId = (UUID) rs.getObject("card_id");

        // Получаем группу
        String groupName = getGroupNameById(groupId);

        // Получаем карту
        CreatureCard card = getCardById(cardId);

        Student student = new Student(lastname, firstname, groupName, card);
        student.setUsername(username);
        return student;
    }

    private String getGroupNameById(int groupId) {
        String sql = "SELECT name FROM \"group\" WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, groupId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения группы: " + e.getMessage());
        }
        return "Unknown";
    }

    private CreatureCard getCardById(UUID cardId) {
        String sql = "SELECT * FROM card WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, cardId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String name = rs.getString("name");
                String manaCostStr = rs.getString("mana_cost");
                String cardTypeStr = rs.getString("card_type");
                String setTitle = rs.getString("set_title");
                String oracleText = rs.getString("oracle_text");
                int power = rs.getInt("power");
                int toughness = rs.getInt("toughness");
                String abilitiesJson = rs.getString("abilities");

                // Парсим способности из JSON
                Map<Class<? extends Ability>, Ability> abilities = parseAbilitiesFromJson(abilitiesJson);

                // Создаем ManaCost (упрощенная версия)
                ManaCost manaCost = new ManaCost(0);

                // Создаем CardType (упрощенная версия)
                CardType cardType = new CardType(SuperType.NONE, cardTypeStr, "");

                return new CreatureCard(name, manaCost, cardType, setTitle, oracleText, power, toughness, abilities);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка получения карты: " + e.getMessage());
        }
        return null;
    }

    private Map<Class<? extends Ability>, Ability> parseAbilitiesFromJson(String json) {
        Map<Class<? extends Ability>, Ability> abilities = new HashMap<>();
        try {
            List<Map<String, String>> abilitiesList = objectMapper.readValue(json, new TypeReference<>() {});
            for (Map<String, String> abilityMap : abilitiesList) {
                String abilityName = abilityMap.get("ability");
                Ability ability = createAbilityByName(abilityName);
                if (ability != null) {
                    abilities.put(ability.getClass(), ability);
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка парсинга способностей из JSON: " + e.getMessage());
        }
        return abilities;
    }

    private Ability createAbilityByName(String abilityName) {
        try {
            String className = abilityName.endsWith("Ability")
                    ? "ru.mirea.magic.abilities." + abilityName
                    : "ru.mirea.magic.abilities." + abilityName + "Ability";

            Class<?> abilityClass = Class.forName(className);
            return (Ability) abilityClass.getDeclaredConstructor(String.class).newInstance(abilityName);
        } catch (Exception e) {
            System.err.println("Не удалось создать способность: " + abilityName);
            return null;
        }
    }

    @Override
    public UUID saveStudent(Student student) {
        // Используем email и пароль по умолчанию для совместимости с интерфейсом
        String email = student.getUsername() + "@magic.local";
        String password = "$2a$12$defaultHashedPassword"; // Заглушка
        return sendStudent(student, email, password);
    }

    public void close() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Соединение с БД закрыто");
            } catch (SQLException e) {
                System.err.println("Ошибка закрытия соединения: " + e.getMessage());
            }
        }
    }
}
