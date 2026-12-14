package server;

import db.DatabaseManager;

import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class MainServer {
    private static final int PORT = 8080;
    private static final int MAX_CLIENTS = 10;

    public static void main(String[] args) {
        DatabaseManager dbManager = new DatabaseManager();
        if (!dbManager.testConnection()) {
            System.out.println(" Сервер не может запуститься!");
            return;
        }

        ExecutorService executorService = Executors.newFixedThreadPool(MAX_CLIENTS);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println(" Сервер кинотеатра запущен на порту " + PORT);
            System.out.println("Ожидание подключений...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println(" Клиент подключился: " + clientSocket.getInetAddress());
                executorService.submit(new ClientHandler(clientSocket, dbManager));
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            executorService.shutdown();
        }
    }
}