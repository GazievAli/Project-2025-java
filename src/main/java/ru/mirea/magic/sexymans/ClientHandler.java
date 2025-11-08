package ru.mirea.magic.sexymans;

import ru.mirea.magic.card.Student;

import java.io.*;
import java.net.Socket;
import java.util.List;

public class ClientHandler {

    private final Socket client;
    private Student player;
    private final ConsoleDisplayContext displayContext = new ConsoleDisplayContext();
    private final BufferedWriter out;
    private final ObjectInputStream in;

    public ClientHandler(Socket client) throws IOException {
        this.client = client;
        this.client.setSoTimeout(3500);
        this.out = new BufferedWriter(new OutputStreamWriter(client.getOutputStream()));
        this.in = new ObjectInputStream(client.getInputStream());
        loadData();
    }

    public ClientHandler loadData() {
        try {
            Object obj = in.readObject();
            if (obj instanceof Student) {
                this.player = (Student) obj;
                sendTextData("Подключение успешно");
            } else {
                sendTextData("Ожидался объект Student");
            }
        } catch (Exception e) {
            try { sendTextData("Ошибка при получении данных: " + e.getMessage()); } catch (Exception ignored) {}
        }
        return this;
    }

    public void sendTextData(String text) {
        try {
            out.write(text);
            out.newLine();
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Student getPlayer() {
        return player;
    }

    public Socket getClientSocket() { return client; }

    public void closeConnect() {
        try {
            in.close();
        } catch (Exception ignored) {}
        try { out.close(); } catch (Exception ignored) {}
        try { client.close(); } catch (Exception ignored) {}
    }
}
