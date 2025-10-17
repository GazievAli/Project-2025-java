package ru.mirea.magic.teacherteam;

import ru.mirea.magic.abilities.FirstStrikeAbility;
import ru.mirea.magic.card.Ability;
import ru.mirea.magic.card.Attacker;
import ru.mirea.magic.card.Blocker;
import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.gamelogic.BattleContext;
import ru.mirea.magic.gamelogic.GameDisplayContext;

import java.util.List;

public class BattleContextImpl implements BattleContext {

    private GameDisplayContext displayContext;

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
        return cardList
                .stream()
                .filter(creatureCard -> creatureCard.getToughness() > 0)
                .count() > 1 ? null
                : cardList
                .stream()
                .filter(creatureCard -> creatureCard.getToughness() > 0)
                .findFirst().orElse(null);
    }

    /*@Override
    public void resolveFirstStrikeAbilityPhase(List<CreatureCard> creatures) {
        List<CreatureCard> cards = creatures.stream().filter(creatureCard -> creatureCard.hasAbility(FirstStrikeAbility.class)).toList();

        if(cards.size() != 1){
            displayContext.displayText("У карт нет первого удара, либо у обеих в наличии");
            return;
        }

        CreatureCard firstStrikeCard = cards.getFirst();

        creatures.remove(firstStrikeCard);

        displayContext.displayText("Первый удар наносит %s".formatted(firstStrikeCard.getName()));

        firstStrikeCard.getAbility(FirstStrikeAbility.class).resolve(firstStrikeCard, creatures.getFirst());

        displayContext.showDamageTarget(firstStrikeCard, creatures.getFirst());
    }

    @Override
    public void resolveAfterDealDamageAbilityPhase(CreatureCard damager, CreatureCard target) {
        List<Ability> abilities = damager.getAbilities();

        if(abilities.isEmpty()){
            return;
        }

        for (Ability ability : abilities) {
            displayContext.displayText("Активация способности %s".formatted(ability.getAbilityName()));
            ability.resolve(damager, target);
        }
    }*/
}
