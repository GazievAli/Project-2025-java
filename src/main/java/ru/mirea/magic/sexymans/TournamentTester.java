package ru.mirea.magic.sexymans;

import ru.mirea.magic.card.*;
import ru.mirea.magic.gamelogic.BattleSystem;
import ru.mirea.magic.gamelogic.GameDisplayContext;
import ru.mirea.magic.gamelogic.TournamentComponent;

import java.util.*;

/**
 * Класс для тестирования турнирной системы
 */
public class TournamentTester {

    private final GameDisplayContext displayContext = new ConsoleDisplayContext();

    public static void main(String[] args) {
        TournamentTester tester = new TournamentTester();
        
        System.out.println("=== ТЕСТИРОВАНИЕ ТУРНИРНОЙ СИСТЕМЫ ===\n");
        
        // Тест 1: Турнир на 8 игроков
        tester.testTournament8Players();
        
        System.out.println("\n" + "=".repeat(60) + "\n");
        
        // Тест 2: Турнир на 4 игрока
        tester.testTournament4Players();
        
        System.out.println("\n" + "=".repeat(60) + "\n");
        
        // Тест 3: Турнир на 2 игрока
        tester.testTournament2Players();
    }

    /**
     * Тест турнира с 8 игроками
     */
    public void testTournament8Players() {
        displayContext.displayText("ТЕСТ 1: Турнир на 8 игроков");
        displayContext.displayText("=".repeat(60));
        
        List<Student> players = createTestPlayers8();
        
        displayContext.displayText("\nСписок участников:");
        for (int i = 0; i < players.size(); i++) {
            Student p = players.get(i);
            CreatureCard card = (CreatureCard) p.getCard();
            displayContext.displayText(String.format("%d. %s %s (%s) - %s [%d/%d]",
                i + 1, p.getFirstName(), p.getLastName(), p.getGroup(),
                card.getName(), card.getPower(), card.getToughness()));
        }
        
        BattleSystem battleSystem = new BattleSystemImpl(new BattleContextImpl());
        TournamentComponent tournament = new TournamentComponentImpl(battleSystem);
        
        displayContext.displayText("\n--- НАЧАЛО ТУРНИРА ---\n");
        Student winner = tournament.startTournamentLocal(players);
        
        if (winner != null) {
            displayContext.displayText("\n🏆 ПОБЕДИТЕЛЬ: " + winner.getFirstName() + " " + 
                winner.getLastName() + " с картой " + winner.getCard().getName());
        } else {
            displayContext.displayText("\n❌ Турнир завершился без победителя");
        }
    }

    /**
     * Тест турнира с 4 игроками
     */
    public void testTournament4Players() {
        displayContext.displayText("ТЕСТ 2: Турнир на 4 игрока");
        displayContext.displayText("=".repeat(60));
        
        List<Student> players = createTestPlayers4();
        
        displayContext.displayText("\nСписок участников:");
        for (int i = 0; i < players.size(); i++) {
            Student p = players.get(i);
            CreatureCard card = (CreatureCard) p.getCard();
            displayContext.displayText(String.format("%d. %s %s - %s [%d/%d]",
                i + 1, p.getFirstName(), p.getLastName(),
                card.getName(), card.getPower(), card.getToughness()));
        }
        
        BattleSystem battleSystem = new BattleSystemImpl(new BattleContextImpl());
        TournamentComponent tournament = new TournamentComponentImpl(battleSystem);
        
        displayContext.displayText("\n--- НАЧАЛО ТУРНИРА ---\n");
        Student winner = tournament.startTournamentLocal(players);
        
        if (winner != null) {
            displayContext.displayText("\n🏆 ПОБЕДИТЕЛЬ: " + winner.getFirstName() + " " + 
                winner.getLastName());
        }
    }

    /**
     * Тест турнира с 2 игроками (минимальный турнир)
     */
    public void testTournament2Players() {
        displayContext.displayText("ТЕСТ 3: Турнир на 2 игрока");
        displayContext.displayText("=".repeat(60));
        
        List<Student> players = createTestPlayers2();
        
        displayContext.displayText("\nСписок участников:");
        for (int i = 0; i < players.size(); i++) {
            Student p = players.get(i);
            CreatureCard card = (CreatureCard) p.getCard();
            displayContext.displayText(String.format("%d. %s %s - %s [%d/%d]",
                i + 1, p.getFirstName(), p.getLastName(),
                card.getName(), card.getPower(), card.getToughness()));
        }
        
        BattleSystem battleSystem = new BattleSystemImpl(new BattleContextImpl());
        TournamentComponent tournament = new TournamentComponentImpl(battleSystem);
        
        displayContext.displayText("\n--- НАЧАЛО ТУРНИРА ---\n");
        Student winner = tournament.startTournamentLocal(players);
        
        if (winner != null) {
            displayContext.displayText("\n🏆 ПОБЕДИТЕЛЬ: " + winner.getFirstName() + " " + 
                winner.getLastName());
        }
    }

    /**
     * Создаёт 8 тестовых игроков из разных команд
     */
    private List<Student> createTestPlayers8() {
        List<Student> players = new ArrayList<>();
        
        // Игрок 1 - Семён (команда 1)
        players.add(createPlayer("Семён", "Анищенко", "БСБО-50-24", 
            createCard("Atraxa, Grand Unifier", 7, 7, List.of("FlyingAbility", "VigilanceAbility", "DeathtouchAbility", "LifeLinkAbility"))));
        
        // Игрок 2 - Александр (команда 1)
        players.add(createPlayer("Александр", "Иванов", "БСБО-50-24",
            createCard("Sheoldred, the Apocalypse", 4, 5, List.of("DeathtouchAbility"))));
        
        // Игрок 3 - Никита (команда 2)
        players.add(createPlayer("Никита", "Петров", "БСБО-51-24",
            createCard("Elesh Norn, Grand Cenobite", 4, 7, List.of("VigilanceAbility"))));
        
        // Игрок 4 - Мария (команда 2)
        players.add(createPlayer("Мария", "Сидорова", "БСБО-51-24",
            createCard("Vorinclex, Monstrous Raider", 6, 6, List.of("TrampleAbility", "HasteAbility"))));
        
        // Игрок 5 - Дмитрий (команда 3)
        players.add(createPlayer("Дмитрий", "Козлов", "БСБО-52-24",
            createCard("Jin-Gitaxias, Progress Tyrant", 5, 5, List.of())));
        
        // Игрок 6 - Анна (команда 3)
        players.add(createPlayer("Анна", "Морозова", "БСБО-52-24",
            createCard("Urabrask, Heretic Praetor", 4, 4, List.of("HasteAbility"))));
        
        // Игрок 7 - Максим (команда 4)
        players.add(createPlayer("Максим", "Волков", "БСБО-53-24",
            createCard("Griselbrand", 7, 7, List.of("FlyingAbility", "LifeLinkAbility"))));
        
        // Игрок 8 - Елена (команда 4)
        players.add(createPlayer("Елена", "Новикова", "БСБО-53-24",
            createCard("Emrakul, the Aeons Torn", 15, 15, List.of("FlyingAbility", "TrampleAbility"))));
        
        return players;
    }

    /**
     * Создаёт 4 тестовых игроков
     */
    private List<Student> createTestPlayers4() {
        List<Student> players = new ArrayList<>();
        
        players.add(createPlayer("Иван", "Смирнов", "БСБО-54-24",
            createCard("Blightsteel Colossus", 11, 11, List.of("TrampleAbility"))));
        
        players.add(createPlayer("Ольга", "Кузнецова", "БСБО-54-24",
            createCard("Ulamog, the Infinite Gyre", 10, 10, List.of())));
        
        players.add(createPlayer("Сергей", "Попов", "БСБО-55-24",
            createCard("Kozilek, Butcher of Truth", 12, 12, List.of())));
        
        players.add(createPlayer("Татьяна", "Лебедева", "БСБО-55-24",
            createCard("Avacyn, Angel of Hope", 8, 8, List.of("FlyingAbility", "VigilanceAbility"))));
        
        return players;
    }

    /**
     * Создаёт 2 тестовых игроков
     */
    private List<Student> createTestPlayers2() {
        List<Student> players = new ArrayList<>();
        
        players.add(createPlayer("Андрей", "Соколов", "БСБО-30-24",
            createCard("Nicol Bolas, Dragon-God", 4, 4, List.of("FlyingAbility"))));
        
        players.add(createPlayer("Виктория", "Павлова", "БСБО-31-24",
            createCard("Liliana of the Veil", 3, 3, List.of("DeathtouchAbility"))));
        
        return players;
    }

    /**
     * Создаёт игрока с заданными параметрами
     */
    private Student createPlayer(String firstName, String lastName, String group, CreatureCard card) {
        Student student = new Student(lastName, firstName, group, card);
        student.setUsername(firstName.toLowerCase() + lastName.toLowerCase());
        return student;
    }

    /**
     * Создаёт карту существа с заданными параметрами
     */
    private CreatureCard createCard(String name, int power, int toughness, List<String> abilityNames) {
        ManaCost manaCost = new ManaCost(power);
        CardType cardType = new CardType(SuperType.LEGENDARY, "Creature", "Legendary");
        
        Map<Class<? extends Ability>, Ability> abilities = new HashMap<>();
        for (String abilityName : abilityNames) {
            Ability ability = createAbility(abilityName);
            if (ability != null) {
                abilities.put(ability.getClass(), ability);
            }
        }
        
        return new CreatureCard(name, manaCost, cardType, "TEST", 
            "Test card for tournament", power, toughness, abilities);
    }

    /**
     * Создаёт способность по имени
     */
    private Ability createAbility(String abilityName) {
        try {
            // abilityName уже содержит суффикс "Ability", поэтому не добавляем его снова
            String className = "ru.mirea.magic.abilities." + abilityName;
            Class<?> abilityClass = Class.forName(className);
            // Конструктор требует параметр String (имя способности)
            return (Ability) abilityClass.getDeclaredConstructor(String.class).newInstance(abilityName);
        } catch (Exception e) {
            System.err.println("Не удалось создать способность: " + abilityName);
            e.printStackTrace(); // Добавляем stack trace для отладки
            return null;
        }
    }
}
