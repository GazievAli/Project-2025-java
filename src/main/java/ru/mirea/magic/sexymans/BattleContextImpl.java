package ru.mirea.magic.sexymans;

import java.util.List;

import ru.mirea.magic.card.Attacker;
import ru.mirea.magic.card.Blocker;
import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.gamelogic.BattleContext;

public class BattleContextImpl implements BattleContext {

    @Override
    public void dealDamagePhase(Attacker attacker, CreatureCard target) {
        attacker.attack(target);
    }

    @Override
    public void blockDamagePhase(Blocker blocker, CreatureCard target) {
        blocker.block(target);
    }

    @Override
    public CreatureCard checkToughnessPhase(List<CreatureCard> cardList) {
        for (CreatureCard card : cardList) {
            if (card.getToughness() <= 0) { return card; }
        }

        return null;
    }


    
}