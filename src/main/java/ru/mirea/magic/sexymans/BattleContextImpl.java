class BattleContextImpl {

    void resolveFirstStrikeAbilityPhase(List<CreatureCard> creatures) {

    }

    void resolveAfterDealDamageAbilityPhase(CreatureCard damager, CreatureCard target) {

    }
    
package ru.mirea.magic.sexymans;

import java.util.List;

import ru.mirea.magic.card.Attacker;
import ru.mirea.magic.card.Blocker;
import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.gamelogic.BattleContext;

public class BattleContextImpl implements BattleContext {
    public BattleContextImpl() {}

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
        CreatureCard aliveCard = null;
        boolean isDead = false;

        // theres prob a way smarter way to do this, but im a braindead so

        for (CreatureCard card : cardList) {
            if (card.getToughness() <= 0) { isDead = true; }
            else {
                aliveCard = card;
            }
        }

        if (isDead) { return aliveCard; }


        return null;
    }

}