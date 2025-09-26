import ru.mirea.magic.card.CreatureCard;
import ru.mirea.magic.card.ManaCost;
import ru.mirea.magic.gamelogic.GameEngine;

import javax.imageio.IIOException;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;

class GameEngineImpl implements GameEngine {
    CreatureCard cardLoad (String pathToCardFile) {

        try {
            List<String> lines = Files.readAllLines(Paths.get(pathToCardFile), StandardCharsets.UTF_8);
            HashMap<String, String> cardAttributes = new HashMap<>();
            List<String> nameAttr = {
                    "cardName",
                    "cardMana",
                    "cardType",
                    "cardAbilities",
                    "cardText",
                    "cardForce",
                    "cardSet"
            };

            for (int i = 0; i < lines.toArray().length; i++) {
                if (i < 4) {
                    cardAttributes.put(String(nameAttr[i]), String(lines[i]));
                    if (i == 2) {
                        List<String> mana = String(lines[i]).replace("{", "").replace("}", "").toCharArray();
                        for (int i = 0; i <= mana.toArray().length; i++) {
                            if (mana[i].isDigit()) {

                                mana[i].Character.digit(символ, Character.MAX_RADIX);
                            } else {

                            }
                        }
                    }
                }
                if (i == 3) {
                    if (String(lines[i]).split()[0] == "[") {

                    }

                    else {

                    }
                }
                if (i > 3) {

                }
            }

            return lines.toArray(new String[0]);
        } catch (IIOException e) {
            System.err.println(e.getMessage());
            return new String[0];
        }

    }
}