package ru.mirea.magic.gamelogic;

public interface GameEngine {

    /**
     * Метод для запуска игровой последовательности
     */
    void gameStart();

    /**
     * Метод загрузки игрока из файла с именем 'имя_игрока.txt'. При загрузке игрока загружается его карта.
     *
     * @param playerName имя игрока
     * @return объект Student
     */
    Object playerLoad(String playerName);

    /**
     * Метод для загрузки карты из файла 'имя_карты.txt', согласно формату описания карты.
     * Последовательно создаёт объект карты из составных частей.
     *
     * @param pathToCardFile путь к файлу карты
     * @return объект Card
     */
    String[] cardLoad(String pathToCardFile);
}
