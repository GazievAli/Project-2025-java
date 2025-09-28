package ru.mirea.magic.teacherteam;

import ru.mirea.magic.card.Attacker;
import ru.mirea.magic.card.Blocker;
import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.gamelogic.BattleContext;

import java.util.List;

public class BattleContextImpl implements BattleContext {
    @Override
    public void dealDamagePhase(Attacker attacker, CreatureCard target) {

    }

    @Override
    public void blockDamagePhase(Blocker blocker, CreatureCard target) {

    }

    @Override
    public CreatureCard checkToughnessPhase(List<CreatureCard> cardList) {
        return null;
    }
}
