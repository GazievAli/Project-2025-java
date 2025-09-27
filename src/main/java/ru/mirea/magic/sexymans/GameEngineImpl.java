package ru.mirea.magic.sexymans;

import ru.mirea.magic.card.*;
import ru.mirea.magic.gamelogic.GameEngine;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

class GameEngineImpl implements GameEngine, SuperType {

    @Override
    public String[] cardLoad(String pathToCardFile) {
        try {
            // Читаем все строки из файла карты
            List<String> lines = Files.readAllLines(Paths.get(pathToCardFile), StandardCharsets.UTF_8);

            // переменные с информацией о карте
            String cardName = "";
            String cardSet = "";
            int cardForce = 0;
            int cardToughness = 0;
            String cardText = "";

            if (lines.size() < 7) {
                throw new IllegalArgumentException("Файл карты должен содержать как минимум 7 строк");
            }

            // данные из строк
            cardName = lines.get(0);                    // Название карты
            String manaCostLine = lines.get(1);         // Мана-стоимость
            String cardTypeLine = lines.get(2);         // Тип карты
            String abilitiesLine = lines.get(3);        // Способности
            cardText = lines.get(4);                    // Текст карты
            String forceToughnessLine = lines.get(5);   // Сила/Выносливость
            cardSet = lines.get(6);                     // Набор карты

            // объект способностей (может быть пустым)
            List<Ability> abilities = parseAbilities(abilitiesLine);

            // объекты ManaCost и CardType
            ManaCost manaCost = parseManaCost(manaCostLine);
            CardType cardType = parseCardType(cardTypeLine);

            // Парсим силу и выносливость
            String[] parts = forceToughnessLine.split("/");
            if (parts.length == 2) {
                cardForce = Integer.parseInt(parts[0].trim());
                cardToughness = Integer.parseInt(parts[1].trim());
            }

            // карта существа
            CreatureCard creatureCard = new CreatureCard(
                    cardName,
                    manaCost,
                    cardType,
                    abilities,
                    cardText,
                    cardForce,
                    cardToughness,
                    cardSet
            );

            return new String[]{
                    "Карта загружена: " + cardName,
                    "Мана-стоимость: " + manaCostLine,
                    "Тип: " + cardTypeLine,
                    "Сила/Выносливость: " + cardForce + "/" + cardToughness,
                    "Набор: " + cardSet,
                    "Способности: " + abilities.size()
            };

        } catch (Exception e) {
            System.err.println("Ошибка загрузки карты: " + e.getMessage());
            return new String[]{"Ошибка: " + e.getMessage()};
        }
    }

    // Парсим мана-стоимость
    private ManaCost parseManaCost(String manaLine) {
        // Убираем фигурные скобки
        String cleanMana = manaLine.replace("{", "").replace("}", "");

        int genericMana = 0;
        List<ManaType> coloredMana = new ArrayList<>();

        // Превращаем в массив символов
        char[] symbols = cleanMana.toCharArray();

        for (char symbol : symbols) {
            // Проверяем цифру ли это
            if (Character.isDigit(symbol)) {
                genericMana += Character.digit(symbol, Character.MAX_RADIX);
            } else {
                // Определяем тип маны по символу
                ManaType manaType = symbolToManaType(symbol);
                if (manaType != null) {
                    coloredMana.add(manaType);
                }
            }
        }

        return new ManaCost(genericMana, coloredMana);
    }

    // Преобразуем символ в тип маны
    private ManaType symbolToManaType(char symbol) {
        switch (Character.toUpperCase(symbol)) {
            case 'W': return ManaType.WHITE;
            case 'U': return ManaType.BLUE;
            case 'B': return ManaType.BLACK;
            case 'R': return ManaType.RED;
            case 'G': return ManaType.GREEN;
            default: return ManaType.COLORLESS;
        }
    }

    // Парсим способности
    private List<Ability> parseAbilities(String abilitiesLine) {
        List<Ability> abilities = new ArrayList<>();

        if (abilitiesLine == null || abilitiesLine.trim().isEmpty() ||
                abilitiesLine.equals("Нет") || abilitiesLine.equals("None")) {
            return abilities; // Возвращаем пустой список
        }

        // Разбиваем по квадратным скобкам
        String[] abilityArray = abilitiesLine.split("\\]\\[");

        for (String abilityStr : abilityArray) {
            // Убираем оставшиеся скобки и пробелы
            String cleanAbility = abilityStr.replace("[", "").replace("]", "").trim();
            if (!cleanAbility.isEmpty()) {
                abilities.add(new Ability(cleanAbility));
            }
        }

        return abilities;
    }

    // Парсим тип карты
    private CardType parseCardType(String typeLine) {
        SuperType superType = SuperType.NONE;
        String subType = "";

        if (typeLine != null) {
            // Проверяем супертипы
            if (typeLine.contains("Legendary")) {
                superType = SuperType.LEGENDARY;
            } else if (typeLine.contains("Artifact")) {
                superType = SuperType.ARTIFACT;
            } else if (typeLine.contains("Basic")) {
                superType = SuperType.BASIC;
            }

            // Извлекаем подтип (после тире)
            if (typeLine.contains("—")) {
                String[] parts = typeLine.split("—", 2);
                if (parts.length > 1) {
                    subType = parts[1].trim();
                }
            }
        }

        return new CardType(superType, subType);
    }

    @Override
    public void gameStart() {

    }

    // Загрузка игрока
    @Override
    public String[] playerLoad(String pathToPlayerFile) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(pathToPlayerFile), StandardCharsets.UTF_8);

            if (lines.size() < 4) {
                throw new IllegalArgumentException("Файл игрока должен содержать 4 строки");
            }

            // данные игрока
            String firstName = lines.get(0);
            String lastName = lines.get(1);
            String group = lines.get(2);
            Card cardName = String(lines.get(3));

            //  карта игрока
            String cardFilePath = "data/cards/" + cardName + ".txt"; // путь к файлу карты
            String[] cardInfo = cardLoad(cardFilePath);

            // Создаем объект игрока
            Student player = new Student(firstName, lastName, group, cardName);

            return new Student({});

        } catch (Exception e) {
            System.err.println("Ошибка загрузки игрока: " + e.getMessage());
            return new String[]{"Ошибка: " + e.getMessage()};
        }
    }
}