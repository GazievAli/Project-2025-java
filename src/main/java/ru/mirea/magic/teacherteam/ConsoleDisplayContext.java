package ru.mirea.magic.teacherteam;

import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.GameDisplayContext;

public class ConsoleDisplayContext implements GameDisplayContext {
    @Override
    public void showDamageTarget(CreatureCard attacker, CreatureCard target) {
        displayText("");
    }

    @Override
    public void showPlayerWinner(Student winner) {
        displayText("");
    }

    @Override
    public void showCurrentPhase(String phase) {
        displayText("");
    }

    @Override
    public void displayText(String text) {
        System.out.println(text);
    }
}
