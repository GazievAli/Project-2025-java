package ru.mirea.magic.abilities;

import ru.mirea.magic.card.Ability;
import ru.mirea.magic.card.AbilityResolving;
import ru.mirea.magic.card.CreatureCard;

public class DeathtouchAbility extends Ability implements AbilityResolving {

    public DeathtouchAbility(String abilityName) {
        super(abilityName);
    }

    @Override
    public void resolve(CreatureCard target, CreatureCard damager) {
        // Способность не действует на существ с полётом (Flying)
        if (target.hasAbility(FlyingAbility.class)) {
            return;
        }
        // Мгновенно убиваем цель, устанавливая её выносливость в 0
        target.changeToughness(-target.getToughness());
    }

    @Override
    public void resolve(CreatureCard target) {

    }
}
