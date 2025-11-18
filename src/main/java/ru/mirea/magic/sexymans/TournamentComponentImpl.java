package ru.mirea.magic.sexymans;

import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.BattleSystem;
import ru.mirea.magic.gamelogic.TournamentComponent;

import java.util.*;
import java.util.concurrent.*;

public class TournamentComponentImpl implements TournamentComponent {

    private final BattleSystem battleSystem;

    public TournamentComponentImpl(BattleSystem battleSystem) {
        this.battleSystem = battleSystem;
    }

    @Override
    public Student startTournamentLocal(List<Student> players) {
        if (players == null || players.isEmpty() || players.size() % 8 != 0) {
            throw new IllegalArgumentException("Players list must be non-empty and size multiple of 8");
        }
        return nextRound(new ArrayList<>(players), 1);
    }

    private Student nextRound(List<Student> players, int roundNumber) {
        System.out.println("Старт раунда " + roundNumber + ", игроков: " + players.size());

        if (players.size() == 1) {
            Student winner = players.getFirst();
            System.out.println("Турнир завершен! Победитель: " + winner);
            return winner;
        }

        List<Map.Entry<Student, Student>> pairs = pairPlayers(players);
        ExecutorService executorService = Executors.newCachedThreadPool();
        List<Future<Student>> matches = new ArrayList<>();

        // Запускаем все матчи параллельно
        for (Map.Entry<Student, Student> pair : pairs) {
            Future<Student> match = executorService.submit(() -> {
                Student p1 = pair.getKey();
                Student p2 = pair.getValue();

                battleSystem.prepareMatch(p1, p2);
                Student winner = battleSystem.startBattle();

                // Если ничья (null) - случайно выбираем победителя
                Student actualWinner = winner != null ? winner :
                        (ThreadLocalRandom.current().nextBoolean() ? p1 : p2);

                System.out.println("Матч: " + p1 + " vs " + p2 + " -> Победитель: " + actualWinner);
                return actualWinner;
            });
            matches.add(match);
        }

        executorService.shutdown();

        // Ждем завершения всех матчей
        try {
            if (!executorService.awaitTermination(1, TimeUnit.MINUTES)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }

        // Собираем победителей
        List<Student> roundWinners = new ArrayList<>();
        for (Future<Student> future : matches) {
            try {
                Student winner = future.get();
                roundWinners.add(winner);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Tournament interrupted", e);
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException) {
                    throw (RuntimeException) cause;
                }
                throw new RuntimeException("Match execution failed", cause);
            }
        }

        System.out.println("Раунд " + roundNumber + " завершен. Победителей: " + roundWinners.size());

        // Рекурсивно проводим следующий раунд
        return nextRound(roundWinners, roundNumber + 1);
    }

    private List<Map.Entry<Student, Student>> pairPlayers(List<Student> players) {
        List<Map.Entry<Student, Student>> pairs = new ArrayList<>();
        Collections.shuffle(players); // Перемешиваем для случайности

        for (int i = 0; i < players.size(); i += 2) {
            if (i + 1 < players.size()) {
                Student p1 = players.get(i);
                Student p2 = players.get(i + 1);
                pairs.add(Map.entry(p1, p2));
            }
        }

        System.out.println("Создано пар: " + pairs.size());
        return pairs;
    }
}