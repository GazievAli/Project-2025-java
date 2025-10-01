package ru.mirea.magic.teacherteam;

import ru.mirea.magic.card.*;
import ru.mirea.magic.gamelogic.GameIO;
import ru.mirea.magic.teacherteam.utils.AbilityClassResolver;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.*;

public class GameIOImpl implements GameIO {

    public GameIOImpl() {
        initGameResources();
    }

    private void initGameResources(){
        /*URL resources = ClassLoader.getSystemClassLoader().getResource("game-resources");

        if(resources == null){
            throw new RuntimeException("Game resources is empty!");
        }

        String file = resources.getFile();
        File resourcesDir = new File(file);

        for (File resource : resourcesDir.listFiles()) {
            String resourceName = resource.getName().replace(".properties", "");
            //ResourcesPool.addResourceInPool(resourceName, this.resourceLoad(resourceName));
        }*/
    }

    @Override
    public ResourceBundle resourceLoad(String resourceName){
        return PropertyResourceBundle.getBundle("game-resources/"+resourceName);
    }

    @Override
    public Student playerLoad(String playerName) throws FileNotFoundException {
        List<String> linesFromFile = getLinesFromFile(playerName);

        String lastName = linesFromFile.getFirst();
        String firstName = linesFromFile.get(1);
        String group = linesFromFile.get(2);
        String cardName = linesFromFile.get(3);

        CreatureCard creatureCard = cardLoad(cardName+".txt");

        return new Student(lastName, firstName, group, creatureCard);
    }

    @Override
    public CreatureCard cardLoad(String pathToCardFile) throws FileNotFoundException {
        List<String> lines = getLinesFromFile(pathToCardFile);

        String name = lines.getFirst();

        String manaCostLine = lines.get(1).replace("{","").replace("}", "");

        ManaCost manaCost = new ManaCost(0);

        for (char c : manaCostLine.toCharArray()) {

            if (Character.isDigit(c)) {
                manaCost.setGenericMana(Character.digit(c, Character.MAX_RADIX));
                continue;
            }

            for (ManaType mana : ManaType.values()) {
                if (mana.getSymbol().equals(String.valueOf(c))) {

                    if (manaCost.getColoredMana().containsKey(mana)) {
                        Integer count = manaCost.getColoredMana().get(mana);
                        count++;
                        manaCost.getColoredMana().put(mana, count);
                        continue;
                    }
                    manaCost.addColoredMana(mana, 1);
                }
            }
        }

        String[] cardTypeParts = lines.get(2).split("—");

        String[] cardSuperTypeAndType = cardTypeParts[0].split(" ");

        SuperType superType = SuperType.NONE;

        CardType cardType;

        if(cardSuperTypeAndType.length > 1){
            superType = SuperType.valueOf(cardSuperTypeAndType[0].toUpperCase());
            String type = cardSuperTypeAndType[1];
            cardType = new CardType(superType, type, cardTypeParts[1]);
        } else {
            cardType = new CardType(superType, cardSuperTypeAndType[0], cardTypeParts[1]);
        }

        Map<Class<? extends Ability>, Ability> abilityMap = Map.of();

        String[] abilities = lines.get(3).split(",");

        if(!abilities[0].equals("-")){
            abilityMap = new HashMap<>();
            for (String ability : abilities) {
                Class<? extends Ability> abilityClass = (Class<? extends Ability>) AbilityClassResolver.resolveAbilityFromName(ability.trim());
                try {
                    Ability abilityObject = abilityClass.getDeclaredConstructor(String.class).newInstance(ability.trim());

                    abilityMap.put(abilityClass, abilityObject);
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                         NoSuchMethodException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        String setTitle = lines.get(4);

        String[] powerToughness = lines.get(5).split("/");

        int power = Integer.parseInt(powerToughness[0]);

        int toughness = Integer.parseInt(powerToughness[1]);

        return new CreatureCard(name, manaCost, cardType, setTitle, "", power, toughness, abilityMap);
    }

    private List<String> getLinesFromFile(String pathToCardFile) throws FileNotFoundException {
        FileReader fileReader = new FileReader(pathToCardFile);

        BufferedReader bufferedReader = new BufferedReader(fileReader);

        return bufferedReader.lines().toList();
    }
}
