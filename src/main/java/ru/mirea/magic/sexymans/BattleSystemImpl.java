package ru.mirea.magic.sexymans;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import ru.mirea.magic.card.Attacker;
import ru.mirea.magic.card.Blocker;
import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.BattleContext;
import ru.mirea.magic.gamelogic.BattleSystem;

public class BattleSystemImpl implements BattleSystem {

    private final Map<Student, CreatureCard> players = new HashMap<>();
    private final BattleContext battleContext;

    // Конструктор с BattleContext, необходим для прохождения тестов
    public BattleSystemImpl(BattleContext battleContext) {
        this.battleContext = battleContext;
    }

    @Override
    public void prepareMatch(Student playerOne, Student playerTwo) {
        this.players.put(playerOne, (CreatureCard) playerOne.getCard());
        this.players.put(playerTwo, (CreatureCard) playerTwo.getCard());
    }

    @Override
    public Student startBattle() {
        List<CreatureCard> cards = new ArrayList<>(this.players.values());

        int round = 1;

        while(cards.get(0).getToughness() > 0 && cards.get(1).getToughness() > 0) {

            System.out.printf("⚔️ Раунд %d: %s (%d/%d) vs %s (%d/%d)%n",
                round++,
                cards.get(0).getName(), cards.get(0).getPower(), cards.get(0).getToughness(),
                cards.get(1).getName(), cards.get(1).getPower(), cards.get(1).getToughness()
            );

            this.battleContext.resolveFirstStrikeAbilityPhase(cards);
            this.battleContext.dealDamagePhase((Attacker)cards.get(0), cards.get(1));
            this.battleContext.resolveAfterDealDamageAbilityPhase(cards.get(0), cards.get(1));
            this.battleContext.blockDamagePhase((Blocker)cards.get(1), cards.get(0));

            CreatureCard winnerCard = this.battleContext.checkToughnessPhase(cards);
            if (winnerCard != null) {
                for(Map.Entry<Student, CreatureCard> entry : this.players.entrySet()) {
                    if (entry.getValue() == winnerCard) {
                        return entry.getKey();
                    }
                }
            }
        }
        return null;
    }
}
