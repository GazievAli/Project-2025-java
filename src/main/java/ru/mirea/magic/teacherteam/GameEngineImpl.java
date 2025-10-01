package ru.mirea.magic.teacherteam;

import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.BattleSystem;
import ru.mirea.magic.gamelogic.GameDisplayContext;
import ru.mirea.magic.gamelogic.GameEngine;
import ru.mirea.magic.gamelogic.GameIO;

import java.io.FileNotFoundException;
import java.io.IOException;

public class GameEngineImpl implements GameEngine {

    private final GameIO gameIO;

    private final BattleSystem battleSystem;

    private final GameDisplayContext displayContext;

    public GameEngineImpl(GameIO gameIO,
                          BattleSystem battleSystem,
                          GameDisplayContext displayContext) {
        this.gameIO = gameIO;
        this.battleSystem = battleSystem;
        this.displayContext = displayContext;
    }

    @Override
    public void startGameLoop() throws IOException {

        displayContext.displayText("{red}[Switch to %s display context]{clear}".formatted(displayContext.getClass().getSimpleName()));

        displayContext.displayText("Загрузка закончена");

        displayContext.displayText("Запуск игрового цикла");


        //gameMenu.open();

        Student playerOne = gameIO.playerLoad("kseno.txt");

        displayContext.displayText("Игрок %s загружен".formatted(playerOne.getFirstName()));

        Student playerTwo = gameIO.playerLoad("playertwo.txt");

        displayContext.displayText("Игрок %s загружен".formatted(playerTwo.getFirstName()));

        battleSystem.prepareMatch(playerOne, playerTwo);

        Student student = battleSystem.startBattle();

        if(student == null){
            displayContext.displayText("Произошла ничья");
            return;
        }

        displayContext.displayText("Победил %s с картой %s".formatted(student.getFirstName(), student.getCard().getName()));
    }
}
