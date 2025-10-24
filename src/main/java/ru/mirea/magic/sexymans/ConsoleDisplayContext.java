package ru.mirea.magic.sexymans;

import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.GameDisplayContext;

public class ConsoleDisplayContext implements GameDisplayContext {

    @Override
    public void showDamageTarget(CreatureCard attacker, CreatureCard target) {
        displayText(attacker.getName() + " нанёс урон " + target.getName());
    }

    @Override
    public void showPlayerWinner(Student winner) {
        // Добавляем метод getName() в Student с объединением имени и фамилии
        displayText("Победитель: " + winner.getFirstName());
    }

    @Override
    public void showCurrentPhase(String phase) {
        displayText("Текущая фаза боя: " + phase);
    }

    @Override
    public void displayText(String text) {
        System.out.println(text);
    }
}
