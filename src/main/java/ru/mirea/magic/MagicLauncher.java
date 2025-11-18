package ru.mirea.magic;

import ru.mirea.magic.gamelogic.BattleSystem;
import ru.mirea.magic.gamelogic.GameDisplayContext;
import ru.mirea.magic.gamelogic.BattleContext;
import ru.mirea.magic.gamelogic.GameEngine;
import ru.mirea.magic.gamelogic.GameIO;
import ru.mirea.magic.sexymans.*;

import java.io.IOException;

public class MagicLauncher {
    public static void main(String[] args) throws IOException {
        GameDisplayContext displayContext = new ConsoleDisplayContext();
        BattleContext battleContext = new BattleContextImpl();
        BattleSystem battleSystem = new BattleSystemImpl(battleContext);
        GameIO gameIO = new GameIOImpl();
        
        GameEngine gameEngine = new GameEngineImpl(gameIO, battleSystem, displayContext);

        gameEngine.startGameLoop();
    }
}
