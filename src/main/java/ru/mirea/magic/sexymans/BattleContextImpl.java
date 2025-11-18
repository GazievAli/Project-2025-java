package ru.mirea.magic.sexymans;

import java.util.List;
import ru.mirea.magic.abilities.FirstStrikeAbility;
import ru.mirea.magic.card.Ability;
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
        if (cardList == null || cardList.isEmpty()) return null;

        int aliveCount = 0;
        CreatureCard lastAlive = null;

        for (CreatureCard card : cardList) {
            if (card.getToughness() > 0) {
                aliveCount++;
                lastAlive = card;
            }
        }

        return (aliveCount == 1) ? lastAlive : null;
    }


    @Override
    public void resolveFirstStrikeAbilityPhase(List<CreatureCard> creatures) {
        long count = creatures.stream().filter(c -> c.hasAbility(FirstStrikeAbility.class)).count();
        if (count != 0L && count != creatures.size()) {
            creatures.stream()
                    .filter(c -> c.hasAbility(FirstStrikeAbility.class))
                    .forEach(firstStrikeCreature -> {
                        for(CreatureCard target : creatures) {
                            if (!target.equals(firstStrikeCreature)) {
                                firstStrikeCreature.attack(target);
                            }
                        }
                    });
        }
    }

    @Override
    public void resolveAfterDealDamageAbilityPhase(CreatureCard damager, CreatureCard target) {
        for(Ability ability : damager.getAbilities()) {
            // вызов метода resolve с двумя параметрами
            ability.resolve(damager, target);
        }
    }
}
