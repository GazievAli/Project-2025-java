package ru.mirea.magic.teacherteam;

import ru.mirea.magic.abilities.DeathtouchAbility;
import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.BattleContext;
import ru.mirea.magic.gamelogic.BattleSystem;
import ru.mirea.magic.gamelogic.GameDisplayContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.ResourceBundle;

public class BattleSystemImpl implements BattleSystem {

    private final BattleContext battleContext;

    private List<Student> players = new ArrayList<>();

    private ResourceBundle battlePhasesTextBundle;

    private GameDisplayContext gameDisplayContext;

    public BattleSystemImpl(BattleContext battleContext) {
        this.battleContext = battleContext;
        gameDisplayContext = new ConsoleDisplayContext();
        //this.battlePhasesTextBundle = ResourcesPool.getResource("text-resources");
    }

    @Override
    public void prepareMatch(Student playerOne, Student playerTwo) {
        players.add(playerOne);
        players.add(playerTwo);
    }

    @Override
    public Student startBattle() {

        Random rnd = new Random();

        int firstPlayerMoveIndex = rnd.nextInt(2);

        int secondPlayerMoveIndex = firstPlayerMoveIndex == 0 ? 1 : 0;

        Student firstPlayerMove = players.get(firstPlayerMoveIndex);

        CreatureCard atkCard = (CreatureCard) firstPlayerMove.getCard();

        CreatureCard blkCard = (CreatureCard) players.get(secondPlayerMoveIndex).getCard();

        CreatureCard winner = null;

        while (winner == null) {

            List<CreatureCard> cards = new ArrayList<>();
            cards.add(atkCard);
            cards.add(blkCard);

            gameDisplayContext.showCurrentPhase("");
            //battleContext.resolveFirstStrikeAbilityPhase(cards);

            gameDisplayContext.showCurrentPhase("");
            battleContext.dealDamagePhase(atkCard, blkCard);

            gameDisplayContext.showDamageTarget(atkCard, blkCard);

            gameDisplayContext.showCurrentPhase("");
            //battleContext.resolveAfterDealDamageAbilityPhase(atkCard, blkCard);

            if(atkCard.hasAbility(DeathtouchAbility.class) && blkCard.getToughness() <= 0){
                CreatureCard finalAtkCard = atkCard;
                return players.stream()
                        .filter(student -> student.getCard().equals(finalAtkCard))
                        .findFirst()
                        .orElse(null);
            }

            gameDisplayContext.showCurrentPhase("");
            battleContext.blockDamagePhase(blkCard, atkCard);

            gameDisplayContext.showDamageTarget(blkCard, atkCard);

            gameDisplayContext.showCurrentPhase("");
            winner = battleContext.checkToughnessPhase(List.of(atkCard, blkCard));

            if (winner == null && (atkCard.getToughness() <= 0 && blkCard.getToughness() <= 0)) {
                break;
            }

            gameDisplayContext.showCurrentPhase("меняем местами карты");
            CreatureCard swap = blkCard;
            blkCard = atkCard;
            atkCard = swap;
        }

        if (winner == null) {
            return null;
        } else {
            CreatureCard winnerCard = winner;
            return players.stream()
                    .filter(student -> student.getCard().equals(winnerCard))
                    .findFirst().orElse(null);
        }
    }
}
