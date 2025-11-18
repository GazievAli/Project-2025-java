package ru.mirea.magic.sexymans;

import ru.mirea.magic.abilities.*;
import ru.mirea.magic.card.*;
import ru.mirea.magic.gamelogic.GameDisplayContext;
import ru.mirea.magic.gamelogic.GameIO;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class GameIOImpl implements GameIO {
    private final GameDisplayContext displayContext = new ConsoleDisplayContext();
    // Хэш-таблица со способностями
    static Map<String, Ability> abilitiesMap = new HashMap<>();

    static {
        abilitiesMap.put("deathtouch", new DeathtouchAbility("deathtouch"));
        abilitiesMap.put("first strike", new FirstStrikeAbility("first strike"));
        abilitiesMap.put("flying", new FlyingAbility("flying"));
        abilitiesMap.put("haste", new HasteAbility("haste"));
        abilitiesMap.put("lifelink", new LifelinkAbility("lifelink"));
        abilitiesMap.put("trample", new TrampleAbility("trample"));
        abilitiesMap.put("vigilance", new VigilanceAbility("vigilance"));
    }

    private ManaCost parseManaCost(String manaCostStr) {
        String cleanMana = manaCostStr.replace("{", "").replace("}", "");
        int genericMana = 0;
        Map<ManaType, Integer> coloredMana = new HashMap<>();

        for (int i = 0; i < cleanMana.length(); i++) {
            char symbol = cleanMana.charAt(i);
            if (Character.isDigit(symbol)) {
                genericMana = Character.getNumericValue(symbol);
            } else {
                ManaType manaType = symbolToManaType(symbol);
                coloredMana.put(manaType, coloredMana.getOrDefault(manaType, 0) + 1);
            }
        }

        ManaCost manaCost = new ManaCost(genericMana);
        for (Map.Entry<ManaType, Integer> entry : coloredMana.entrySet()) {
            manaCost.addColoredMana(entry.getKey(), entry.getValue());
        }
        return manaCost;
    }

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

    private CardType parseCardType(String typeLine) {
        SuperType superType = SuperType.NONE;
        String typeLineLower = typeLine.toLowerCase();

        // Проверяем супертипы
        for (SuperType st : SuperType.values()) {
            if (typeLineLower.contains(st.name().toLowerCase())) {
                superType = st;
                break;
            }
        }

        // Разбираем основной тип и подтип
        String[] parts = typeLine.split("—");
        String mainType = parts[0].trim();
        String subType = parts.length > 1 ? parts[1].trim() : "";

        return new CardType(superType, mainType, subType);
    }

    // Временно добавьте этот метод для тестирования
    public void debugCardLoad() {
        CreatureCard card = cardLoad("d-avenant.txt");
        if (card != null) {
            System.out.println("DEBUG SUCCESS: " + card);
            System.out.println("Power: " + card.getPower() + ", Toughness: " + card.getToughness());
            System.out.println("Abilities: " + card.getAbilities());
        } else {
            System.out.println("DEBUG FAILED: card is null");
        }
    }

    private Map<Class<? extends Ability>, Ability> parseAbilities(String abilitiesLine) {
        if (abilitiesLine.isEmpty() || abilitiesLine.equals("-") || abilitiesLine.equalsIgnoreCase("none")) {
            return new HashMap<>();
        }

        Map<Class<? extends Ability>, Ability> abilities = new HashMap<>();

        // Убираем лишние пробелы и разбиваем по запятым
        String cleanLine = abilitiesLine.trim();
        String[] abilityNames = cleanLine.split("\\s*,\\s*");

        for (String abilityName : abilityNames) {
            String cleanName = abilityName.trim().toLowerCase();
            Ability ability = abilitiesMap.get(cleanName);

            if (ability != null) {
                abilities.put(ability.getClass(), ability);
            } else {
                System.out.println("DEBUG: Ability not found: '" + cleanName + "'");
            }
        }
        return abilities;
    }

    @Override
    public ResourceBundle resourceLoad(String resourceName) {
        try {
            return ResourceBundle.getBundle(resourceName);
        } catch (MissingResourceException e) {
            displayContext.displayText("Ошибка загрузки ресурса: " + resourceName);
            return null;
        }
    }

    @Override
    public Student playerLoad(String playerName) {
        String fileName = playerName;
        File playerFile = new File(fileName);

        if (!playerFile.exists() || !playerFile.canRead()) {
            displayContext.displayText("Файл игрока не найден: " + fileName);
            return null;
        }

        try {
            List<String> playerData = Files.readAllLines(Paths.get(fileName));

            if (playerData.size() < 4) {
                displayContext.displayText("Неверный формат файла игрока: " + fileName);
                return null;
            }

            String firstName = playerData.get(0).trim();
            String lastName = playerData.get(1).trim();
            String group = playerData.get(2).trim();
            String cardName = playerData.get(3).trim();

            CreatureCard card = cardLoad(cardName + ".txt");
            if (card == null) {
                displayContext.displayText("Не удалось загрузить карту: " + cardName);
                return null;
            }

            return new Student(firstName, lastName, group, card);

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public CreatureCard cardLoad(String pathToCardFile) {
        File cardFile = new File(pathToCardFile);

        if (!cardFile.exists() || !cardFile.canRead()) {
            displayContext.displayText("Файл карты не найден: " + pathToCardFile);
            return null;
        }

        try {
            List<String> lines = Files.readAllLines(Paths.get(pathToCardFile));

            if (lines.size() < 6) { // Минимум 6 строк нужно
                displayContext.displayText("Неверный формат файла карты: " + pathToCardFile);
                return null;
            }

            String name = lines.get(0).trim();
            String manaCostStr = lines.get(1).trim();
            String typeLine = lines.get(2).trim();
            String abilitiesStr = lines.get(3).trim();
            String separatorLine = lines.get(4).trim(); // это строка с "-"
            String ptStr = lines.get(5).trim(); // сила/защита на 5-й строке!
            String setCode = lines.size() > 6 ? lines.get(6).trim() : "";
            String oracleText = lines.size() > 7 ? lines.get(7).trim() : "";

            // ДЕБАГ: выведем что парсим
            System.out.println("DEBUG PARSING:");
            System.out.println("Name: " + name);
            System.out.println("ManaCost: " + manaCostStr);
            System.out.println("Type: " + typeLine);
            System.out.println("Abilities: " + abilitiesStr);
            System.out.println("PT: " + ptStr);
            System.out.println("Set: " + setCode);

            ManaCost manaCost = parseManaCost(manaCostStr);
            CardType cardType = parseCardType(typeLine);
            Map<Class<? extends Ability>, Ability> abilities = parseAbilities(abilitiesStr);

            String[] pt = ptStr.split("/");
            if (pt.length != 2) {
                displayContext.displayText("Неверный формат силы/выносливости: " + ptStr);
                return null;
            }

            int power = Integer.parseInt(pt[0].trim());
            int toughness = Integer.parseInt(pt[1].trim());

            CreatureCard card = new CreatureCard(
                    name,
                    manaCost,
                    cardType,
                    setCode,
                    oracleText,
                    power,
                    toughness,
                    abilities
            );

            System.out.println("DEBUG CREATED CARD: " + card);
            return card;

        } catch (IOException e) {
            displayContext.displayText("Ошибка чтения файла карты: " + e.getMessage());
            return null;
        } catch (NumberFormatException e) {
            displayContext.displayText("Неверный числовой формат: " + e.getMessage());
            return null;
        } catch (Exception e) {
            displayContext.displayText("Общая ошибка при создании карты: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public CreatureCard cardImport(String cardName) throws IOException {
        String fileName = cardName + ".crd";
        File file = new File(fileName);

        if (!file.exists() || !file.canRead()) {
            throw new IOException("Файл карты не найден: " + fileName);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            Object obj = ois.readObject();
            if (obj instanceof CreatureCard card) {
                displayContext.displayText("Карта '" + card.getName() + "' успешно импортирована из файла: " + fileName);
                return card;
            } else {
                throw new IOException("Файл не содержит CreatureCard!");
            }
        } catch (ClassNotFoundException e) {
            throw new IOException("Класс CreatureCard не найден: " + e.getMessage());
        }
    }

    @Override
    public void cardExport(CreatureCard creatureCard) throws IOException {
        if (creatureCard == null) {
            throw new IllegalArgumentException("CreatureCard is null");
        }
        // Имя файла: <имя_существа>.crd
        String fileName = creatureCard.getName() + ".crd";
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(creatureCard);
            displayContext.displayText("Карта '" + creatureCard.getName() + "' экспортирована в файл: " + fileName);
        }
    }
}
