package ru.mirea.magic.abilities;

import ru.mirea.magic.card.Ability;
import ru.mirea.magic.card.CreatureCard;

public class LifelinkAbility extends Ability {

    public LifelinkAbility(String abilityName) {
        super(abilityName);
    }

    @Override
    public void resolve(CreatureCard target, CreatureCard damager) {
        if (target.hasAbility(FlyingAbility.class)) {
            return;
        }
        damager.changeToughness(damager.getPower());
    }

    @Override
    public void resolve(CreatureCard target) {
        target.changeToughness(target.getPower() + target.getToughness());
    }
}
