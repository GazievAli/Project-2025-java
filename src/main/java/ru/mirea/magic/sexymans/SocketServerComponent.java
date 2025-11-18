package ru.mirea.magic.sexymans;

import ru.mirea.magic.card.Student;
import ru.mirea.magic.gamelogic.GameServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SocketServerComponent implements GameServer {

    private ServerSocket serverSocket;
    private final List<ClientHandler> handlers = new ArrayList<>();
    private final ExecutorService clientProcessingPool = Executors.newFixedThreadPool(8);

    @Override
    public void startServer() throws IOException {
        serverSocket = new ServerSocket();
        serverSocket.bind(new InetSocketAddress(27015));
        System.out.println("Server started on: " + serverSocket.getLocalPort());

        CompletableFuture.runAsync(() -> {
            while (!serverSocket.isClosed()) {
                try {
                    Socket client = serverSocket.accept();
                    System.out.println("New connection from: " + client.getRemoteSocketAddress());
                    try {
                        ClientHandler handler = new ClientHandler(client);
                        synchronized (handlers) { handlers.add(handler); }
                        handler.sendTextData("Welcome to Magic server");
                    } catch (IOException e) {
                        client.close();
                    }
                } catch (IOException e) {
                    if (serverSocket.isClosed()) break;
                    e.printStackTrace();
                }
            }
        }, clientProcessingPool);
    }

    public void stopServer() throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) serverSocket.close();
        synchronized (handlers) {
            for (ClientHandler h : handlers) h.closeConnect();
            handlers.clear();
        }
        clientProcessingPool.shutdownNow();
    }

    public List<ClientHandler> getHandlers() { return handlers; }

}
