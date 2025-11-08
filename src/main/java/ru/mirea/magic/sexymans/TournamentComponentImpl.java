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
            return players.getFirst();
        }

        Map<Student, Student> opponents = pairPlayers(players);
        ExecutorService executorService = Executors.newCachedThreadPool();
        List<Future<Map.Entry<Student, Student>>> matches = new ArrayList<>();

        Iterator<Map.Entry<Student, Student>> iterator = opponents.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Student, Student> pair = iterator.next();
            Student p1 = pair.getKey();
            Student p2 = pair.getValue();
            
            Future<Map.Entry<Student, Student>> match = executorService.submit(() -> {
                battleSystem.prepareMatch(p1, p2);
                Student winner = battleSystem.startBattle();
                
                // Если ничья (null) - случайно выбираем победителя или берём первого
                Student actualWinner = winner != null ? winner : p1;
                return Map.entry(pair.getKey(), actualWinner);
            });
            matches.add(match);
        }

        executorService.shutdown();

        LinkedList<Student> roundWinners = new LinkedList<>();
        for (Future<Map.Entry<Student, Student>> f : matches) {
            try {
                Map.Entry<Student, Student> result = f.get();
                roundWinners.add(result.getValue());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (ExecutionException e) {
                e.printStackTrace();
            }
        }

        // Рекурсивно проводим следующий раунд
        return nextRound(roundWinners, roundNumber + 1);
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
