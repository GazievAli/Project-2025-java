package ru.mirea.magic.sexymans;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import ru.mirea.magic.abilities.*;
import ru.mirea.magic.card.Ability;
import ru.mirea.magic.card.CardType;
import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.card.ManaCost;
import ru.mirea.magic.card.Student;
import ru.mirea.magic.card.SuperType;
import ru.mirea.magic.gamelogic.GameIO;

public class GameIOImpl implements GameIO {

    @Override
    public void cardExport(CreatureCard creatureCard) throws IOException {
        // sanitize name
        String safeName = creatureCard.getName();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(safeName + ".crd"))) {
            oos.writeObject(creatureCard);
        }
    }

    @Override
    public CreatureCard cardImport(String cardFileName) throws IOException {
        InputStream is = getClass().getClassLoader().getResourceAsStream(cardFileName + ".txt");
        if (is == null) throw new FileNotFoundException(cardFileName + ".txt not found in resources");
        try (ObjectInputStream ois = new ObjectInputStream(is)) {
            Object obj = ois.readObject();
            if (!(obj instanceof CreatureCard)) throw new IOException("File does not contain CreatureCard");
            return (CreatureCard) obj;
        } catch (ClassNotFoundException e) {
            throw new IOException("CreatureCard class not found", e);
        }
    }


    @Override
    public ResourceBundle resourceLoad(String resourceName) {
        return null;
    }
    @Override
    public CreatureCard cardLoad(String pathToCardFile) {
        String fullPath = pathToCardFile;
        // Если путь не заканчивается на ".txt", добавляем
        if (!fullPath.endsWith(".txt")) {
            fullPath += ".txt";
        }
        try {
            List<String> lines = Files.readAllLines(Paths.get(fullPath), StandardCharsets.UTF_8);

            if (lines.size() < 7) {
                throw new IllegalArgumentException("Файл карты должен содержать минимум 7 строк");
            }

            String cardName = lines.get(0);
            String manaCostLine = lines.get(1);
            String cardTypeLine = lines.get(2);
            String abilitiesLine = lines.get(3);
            String cardText = lines.get(4);
            String forceToughnessLine = lines.get(5);
            String cardSet = lines.get(6);

            List<Ability> abilitiesList = parseAbilities(abilitiesLine);
            Map<Class<? extends Ability>, Ability> abilities = abilitiesList.stream()
                    .collect(Collectors.toMap(Ability::getClass, a -> a));

            ManaCost manaCost = parseManaCost(manaCostLine);
            CardType cardType = parseCardType(cardTypeLine);

            int cardForce = 0;
            int cardToughness = 0;
            String[] ft = forceToughnessLine.split("/");
            if (ft.length == 2) {
                cardForce = Integer.parseInt(ft[0].trim());
                cardToughness = Integer.parseInt(ft[1].trim());
            }

            return new CreatureCard(cardName, manaCost, cardType, cardText, cardText, cardForce, cardToughness, abilities);

        } catch (Exception e) {
            System.err.println("Ошибка загрузки карты: " + e.getMessage());
            return null;
        }
    }

    private CardType parseCardType(String cardTypeLine) {
        // Минимальная реализация для примера
        if (cardTypeLine == null || cardTypeLine.isEmpty()) {
            return new CardType(SuperType.NONE, "", "");
        }
        SuperType superType = SuperType.NONE;
        if (cardTypeLine.contains("Legendary")) superType = SuperType.LEGENDARY;
        else if (cardTypeLine.contains("Basic")) superType = SuperType.BASIC;
        // Можно добавить парсинг типа и подтипа
        String type = cardTypeLine.split(" ")[0];
        String subType = "";
        if (cardTypeLine.contains("—")) {
            String[] parts = cardTypeLine.split("—");
            if (parts.length > 1) {
                subType = parts[1].trim();
            }
        }
        return new CardType(superType, type.trim(), subType);
    }

    private ManaCost parseManaCost(String manaCostLine) {
        // Простая заглушка
        return new ManaCost(0);
    }

    private List<Ability> parseAbilities(String abilitiesLine) {
        List<Ability> abilities = new java.util.ArrayList<>();
        if (abilitiesLine != null && !abilitiesLine.trim().isEmpty() && !abilitiesLine.equalsIgnoreCase("Нет") && !abilitiesLine.equalsIgnoreCase("None")) {
            String[] abilityArray = abilitiesLine.split("\\]\\[");
            for(String abilityStr : abilityArray) {
                String cleanAbility = abilityStr.replace("[", "").replace("]", "").trim();
                if (!cleanAbility.isEmpty()) {
                    Ability ability = stringToConstructor(cleanAbility);
                    if (ability != null) {
                        abilities.add(ability);
                    }
                }
            }
        }
        return abilities;
    }

    private Ability stringToConstructor(String value) {
        return switch (value.toLowerCase()) {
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

    @Override
    public Student playerLoad(String pathToPlayerFile) {
        try {
            List<String> lines = Files.readAllLines(Paths.get(pathToPlayerFile), StandardCharsets.UTF_8);
            if (lines.size() < 4) {
                throw new IllegalArgumentException("Файл игрока должен содержать 4 строки");
            }
            String firstName = lines.get(0);
            String lastName = lines.get(1);
            String group = lines.get(2);
            String cardFilePath = lines.get(3); // путь к карте берём целиком из файла

            CreatureCard cardInfo = cardLoad(cardFilePath); // загружаем карту по полному пути
            return new Student(firstName, lastName, group, cardInfo);
        } catch (Exception e) {
            System.err.println("Ошибка загрузки игрока: " + e.getMessage());
            return null;
        }
    }
}