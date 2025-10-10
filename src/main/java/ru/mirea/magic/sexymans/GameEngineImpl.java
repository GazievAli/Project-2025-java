public class GameEngineImpl {

    
    public GameEngineImpl(GameIO gameIO, BattleSystem battleSystem, GameDisplayContext gameDisplayContext) {
        this.gameIO = gameIO;
        this.battleSystem = battleSystem;
        this.displayContext = displayContext;
    }
}

package ru.mirea.magic.sexymans;

import ru.mirea.magic.abilities.*;
import ru.mirea.magic.card.*;
import ru.mirea.magic.gamelogic.GameEngine;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class GameEngineImpl implements GameEngine {

    @Override
    public CreatureCard cardLoad(String pathToCardFile) {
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
                    cardText,
                    cardText,
                    cardForce,
                    cardToughness,
                    abilities
            );

            return creatureCard;

        } catch (Exception e) {
            System.err.println("Ошибка загрузки карты: " + e.getMessage());
            return null;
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

        return new ManaCost(genericMana);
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

    private Ability stringToConstructor(String value) {
        switch (value.toLowerCase()) {
            case "deathtouch": return new DeathtouchAbility();
            case "firststrike": return new FirstStrikeAbility();
            case "flying": return new FlyingAbility();
            case "haste": return new HasteAbility();
            case "lifetink": return new LifeLinkAbility();
            case "trample": return new TrampleAbility();
            case "vigilance": return new VigilanceAbility();
            default: return new DeathtouchAbility();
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
            if (cleanAbility.isEmpty()) { continue; }

            abilities.add(stringToConstructor(cleanAbility));
        }

        return abilities;
    }

    // Парсим тип карты
    private CardType parseCardType(String typeLine) {
        SuperType superType = SuperType.NONE;
        String type = "";
        String subType = "";

        if (typeLine != null) {
            // Проверяем супертипы
            if (typeLine.contains("Legendary")) {
                superType = SuperType.LEGENDARY;
            } else if (typeLine.contains("Elite")) {
                superType = SuperType.ELITE;
            } else if (typeLine.contains("Basic")) {
                superType = SuperType.BASIC;
            }

            // Извлекаем подтип (после тире)
            if (typeLine.contains("—")) {
                String[] parts = typeLine.split("—", 2);
                if (parts.length > 1) {
                    type = parts[0].trim();
                    subType = parts[1].trim();
                }
                else {
                    type = parts[0].trim();
                }
            }
        }

        return new CardType(superType, type, subType);
    }

    @Override
    public void gameStart() {

        

    }

    // Загрузка игрока
    @Override
    public Student playerLoad(String pathToPlayerFile) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(pathToPlayerFile), StandardCharsets.UTF_8);

            if (lines.size() < 4) {
                throw new IllegalArgumentException("Файл игрока должен содержать 4 строки");
            }

            // данные игрока
            String firstName = lines.get(0);
            String lastName = lines.get(1);
            String group = lines.get(2);
            String cardName = lines.get(3);

            //  карта игрока
            String cardFilePath = "data/cards/" + cardName + ".txt"; // путь к файлу карты
            CreatureCard cardInfo = (CreatureCard) cardLoad(cardFilePath);

            // Создаем объект игрока
            Student player = new Student(firstName, lastName, group, cardInfo);

            return player;

        } catch (Exception e) {
            System.err.println("Ошибка загрузки игрока: " + e.getMessage());
            return null;
        }
    }
}
