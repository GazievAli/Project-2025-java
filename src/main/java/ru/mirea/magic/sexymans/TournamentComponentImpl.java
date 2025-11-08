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

        Map<Student, Student> opponents = pairPlayers(players);

        ExecutorService executorService = Executors.newCachedThreadPool();
        List<Future<Student>> matches = new ArrayList<>();

        Iterator<Map.Entry<Student, Student>> iterator = opponents.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Student, Student> pair = iterator.next();
            Student p1 = pair.getKey();
            Student p2 = pair.getValue();
            Future<Student> match = executorService.submit(() -> {
                try {
                    battleSystem.prepareMatch(p1, p2);
                    Student s = battleSystem.startBattle();
                    return s;
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                } finally {
                    // если BattleSystem использует ThreadLocal, он должен очищать внутри startBattle();
                }
            });
            matches.add(match);
        }

        // Запрет на добавление новых тасков
        executorService.shutdown();

        LinkedList<Student> roundWinners = new LinkedList<>();
        for (Future<Student> f : matches) {
            try {
                Student w = f.get();
                if (w != null) roundWinners.add(w);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (ExecutionException e) {
                e.printStackTrace();
            }
        }

        if (roundWinners.size() > 1) {
            return nextRound(roundWinners, roundNumber + 1);
        }

        return roundWinners.isEmpty() ? null : roundWinners.getFirst();
    }

    private Map<Student, Student> pairPlayers(List<Student> players) {
        Map<Student, Student> opponents = new LinkedHashMap<>();
        for (int i = 0; i < players.size(); i += 2) {
            Student p1 = players.get(i);
            Student p2 = players.get(i + 1);
            if (!opponents.containsKey(p1)) {
                opponents.put(p1, p2);
            }
        }
        return opponents;
    }
}
