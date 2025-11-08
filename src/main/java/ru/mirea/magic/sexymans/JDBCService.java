package ru.mirea.magic.sexymans;

import ru.mirea.magic.card.Card;
import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.DatabaseService;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.ResourceBundle;
import java.util.UUID;

public class JDBCService implements DatabaseService {

    private final ResourceBundle dbProps;

    public JDBCService() {
        this.dbProps = ResourceBundle.getBundle("database");
    }

    private Connection createConnection() throws SQLException {
        String url = dbProps.getString("magic.database-url");
        String user = dbProps.getString("magic.database-username");
        String pass = dbProps.getString("magic.database-password");
        Connection connection = DriverManager.getConnection(url, user, pass);
        if (connection.isValid(2)) return connection;
        throw new SQLTimeoutException("Connection invalid");
    }

    @Override
    public Student findStudentByID(UUID id) throws SQLException {
        try (Connection conn = createConnection()) {
            try (PreparedStatement st = conn.prepareStatement("SELECT * FROM student WHERE id = ?")) {
                st.setObject(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) return null;
                    return mapStudentFromResultSet(rs, conn);
                }
            }
        }
    }

    @Override
    public Student findStudentByUsername(String username) throws SQLException {
        try (Connection conn = createConnection()) {
            try (PreparedStatement st = conn.prepareStatement("SELECT * FROM student WHERE username = ?")) {
                st.setString(1, username);
                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) return null;
                    return mapStudentFromResultSet(rs, conn);
                }
            }
        }
    }

    @Override
    public UUID saveStudent(Student student) throws SQLException {
        try (Connection conn = createConnection()) {
            UUID accountId = null; // omitted account creation for brevity
            UUID cardId = null;
            if (student.getCard() != null) {
                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO card (name, mana_cost, card_type, set_title, oracle_text) VALUES (?,?,?,?,?) RETURNING id")) {
                    CreatureCard card = (CreatureCard) student.getCard();
                    st.setString(1, card.getName());
                    st.setString(2, card.getManaCost() != null ? card.getManaCost().toString() : null);
                    st.setString(3, card.getCardType() != null ? card.getCardType().toString() : null);
                    st.setString(4, card.getSetTitle());
                    st.setString(5, card.getOracleText());
                    try (ResultSet rs = st.executeQuery()) {
                        if (rs.next()) cardId = rs.getObject(1, UUID.class);
                    }
                }
            }

            try (PreparedStatement st = conn.prepareStatement(
                    "INSERT INTO student (username, firstname, lastname, group_id, card_id) VALUES (?, ?, ?, ?, ?) RETURNING id")) {
                st.setString(1, student.getUsername());
                st.setString(2, student.getFirstName());
                st.setString(3, student.getLastName());
                st.setString(4, student.getGroup());
                if (cardId != null) st.setObject(5, cardId); else st.setObject(5, null);
                try (ResultSet rs = st.executeQuery()) {
                    if (rs.next()) return rs.getObject(1, UUID.class);
                }
            }
        }
        throw new SQLException("Не удалось сохранить студента");
    }

    private Student mapStudentFromResultSet(ResultSet rs, Connection conn) throws SQLException {
        UUID id = rs.getObject("id", UUID.class);
        String username = rs.getString("username");
        String firstname = rs.getString("firstname");
        String lastname = rs.getString("lastname");
        String group = rs.getString("group_id");
        UUID cardId = rs.getObject("card_id", UUID.class);

        ru.mirea.magic.card.Card card = null;
        if (cardId != null) {
            try (PreparedStatement st = conn.prepareStatement("SELECT * FROM card WHERE id = ?")) {
                st.setObject(1, cardId);
                try (ResultSet crs = st.executeQuery()) {
                    if (crs.next()) {
                        card = new ru.mirea.magic.card.CreatureCard(
                                crs.getString("name"),
                                null,
                                null,
                                crs.getString("oracle_text"),
                                crs.getString("oracle_text"),
                                crs.getInt("power"),
                                crs.getInt("toughness"),
                                null
                        );
                    }
                }
            }
        }

        Student student = new Student(lastname, firstname, group, (ru.mirea.magic.card.CreatureCard) card);
        student.setCard((ru.mirea.magic.card.CreatureCard) card);

        try {
            Field usernameField = Student.class.getDeclaredField("username");
            usernameField.setAccessible(true);
            usernameField.set(student, username);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // ignore if not present
        }

        return student;
    }
}

