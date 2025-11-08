package ru.mirea.magic;

import ru.mirea.magic.sexymans.*;
import ru.mirea.magic.card.Student;

import java.util.Properties;

public class TestGame {
    public static void main(String[] args) {
        try {
            Properties dbProps = new Properties();
            dbProps.setProperty("magic.database-url", "jdbc:postgresql://localhost:5432/magic_db");
            dbProps.setProperty("magic.database-username", "magic_user");
            dbProps.setProperty("magic.database-password", "magic_password");

            DatabaseServiceImpl dbService = new DatabaseServiceImpl(dbProps);

            // Тест загрузки студента
            Student student = dbService.findStudentByUsername("ivanov");
            if (student != null) {
                System.out.println("🎯 Найден студент: " + student);
                System.out.println("🃏 Карта: " + student.getCard().getName());
                System.out.println("⚡ Сила: " + ((ru.mirea.magic.card.CreatureCard) student.getCard()).getPower());
                System.out.println("❤️ Здоровье: " + ((ru.mirea.magic.card.CreatureCard) student.getCard()).getToughness());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}