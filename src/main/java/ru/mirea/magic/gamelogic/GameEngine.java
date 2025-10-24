package ru.mirea.magic.gamelogic;

import ru.mirea.magic.card.Card;
import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.card.Student;

import java.io.IOException;

public interface GameEngine {

    Student playerLoad(String pathToPlayerFile);

    /**
     * Метод для запуска игровой последовательности
     */
    void startGameLoop() throws IOException;
}
