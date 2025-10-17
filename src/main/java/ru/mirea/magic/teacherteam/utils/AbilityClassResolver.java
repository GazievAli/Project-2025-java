package ru.mirea.magic.teacherteam.utils;

public abstract class AbilityClassResolver {

    public static Class<?> resolveAbilityFromName(String abilityName){
        try {
            String className = "ru.mirea.magic.abilities.%sAbility";
            return Class.forName(className.formatted(abilityName));
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
