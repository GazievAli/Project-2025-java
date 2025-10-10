package ru.mirea.magic.sexymans;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.BattleContext;
import ru.mirea.magic.gamelogic.BattleSystem;

public class BattleSystemImpl implements BattleSystem {

    private Map<Student, CreatureCard> players = new HashMap<Student,CreatureCard>() {};
    private BattleContext battleContext = new BattleContextImpl();

    @Override
    public void prepareMatch(Student playerOne, Student playerTwo) {
        players.put(playerOne, (CreatureCard) playerOne.getCard());
        players.put(playerTwo, (CreatureCard) playerTwo.getCard());
    }

    @Override
    public Student startBattle() {
        List<CreatureCard> cards = new ArrayList<CreatureCard>(players.values());

        while (battleContext.checkToughnessPhase(cards) != null) {
            battleContext.dealDamagePhase(cards.get(0), cards.get(1));
            battleContext.blockDamagePhase(cards.get(0), cards.get(1));
        }

        for (Student student : (Student[]) players.keySet().toArray()) {
            if (student.getCard() == battleContext.checkToughnessPhase(cards)) { 
                return student; 
            }
        }

        return null;
    }


}