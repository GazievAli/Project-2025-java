package ru.mirea.magic.sexymans;

import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.NetClient;

import java.io.*;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class NetClientComponent implements NetClient {

    private volatile boolean alive = true;

    @Override
    public void connectToServer(String address, Student player) throws IOException {
        String[] parts = address.split(":");
        String host = parts[0];
        int port = parts.length > 1 ? Integer.parseInt(parts[1]) : 27015;

        Socket clientSocket = new Socket(host, port);
        System.out.println("[CLIENT] Подключение к серверу: " + host + ":" + port);

        ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream());
        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

        // Отправляем объект игрока
        out.writeObject(player);
        out.flush();

        // Читаем сообщения от сервера в отдельном потоке
        new Thread(() -> {
            try {
                String line;
                while (alive && (line = in.readLine()) != null) {
                    System.out.println("[SERVER] " + line);
                }
            } catch (SocketTimeoutException ste) {
                System.out.println("[CLIENT] Таймаут чтения: " + ste.getMessage());
            } catch (IOException e) {
                if (alive) e.printStackTrace();
            } finally {
                try { clientSocket.close(); } catch (IOException ignored) {}
            }
        }, "client-listener").start();
    }
}
