package client;

import java.io.*;
import java.net.*;

public class UserSender {

    public static String sendCommand(String command) {
        try (Socket socket = new Socket("localhost", 8080);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            System.out.println(" Отправка команды: " + command);
            out.println(command);

            String response = in.readLine();
            System.out.println(" Ответ сервера: " + response);
            return response;

        } catch (IOException e) {
            System.out.println(" Ошибка соединения: " + e.getMessage());
            return "Ошибка соединения";
        }
    }



    public static void main(String[] args) {
        System.out.println("=== ТЕСТИРОВАНИЕ GET_FILMS ===\n");


        String films = sendCommand("GET_FILMS");
        System.out.println("Фильмы: " + films);
    }
}