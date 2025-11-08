package ru.mirea.magic.card;

import java.io.Serializable;

public class Student implements Serializable {
    private final String lastName;

    private final String firstName;

    private final String group;

    private String username;

    private Card card;

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getGroup() {
        return group;
    }

    public Card getCard() {
        return card;
    }

    public void setCard(Card card) {
        this.card = card;
    }

    public Student(String lastName, String firstName, String group, Card card) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.group = group;
        this.card = card;
    }

    @Override
    public String toString() {
        return "Student{" +
                "lastName='" + lastName + '\'' +
                ", firstName='" + firstName + '\'' +
                ", group='" + group + '\'' +
                ", card=" + card +
                '}';
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // --! add Serialize

}
