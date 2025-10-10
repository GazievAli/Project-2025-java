public class GameEngineImpl {

    
    public GameEngineImpl(GameIO gameIO, BattleSystem battleSystem, GameDisplayContext gameDisplayContext) {
        this.gameIO = gameIO;
        this.battleSystem = battleSystem;
        this.displayContext = displayContext;
    }
}

