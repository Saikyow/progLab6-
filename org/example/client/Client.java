package org.example.client;

import org.example.client.commands.Exit;
import org.example.client.managers.*;
import org.example.client.modules.ReadModule;
import org.example.client.modules.WriteModule;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;
import java.util.NoSuchElementException;

public class Client {
    public static ManagerInputOutput managerInputOutput = ManagerInputOutput.getInstance();
    public static ManagerParserClient managerParserClient = new ManagerParserClient();
    public static SocketChannel server = null;
    public static ReadModule readModule = new ReadModule();
    public static WriteModule writeModule = new WriteModule();

    public static void main(String[] args) {
        try {
            managerInputOutput.setCommands(managerParserClient.getCommandNames());

            boolean connected = false;

            int port;
            try {
                port = Integer.parseInt(args[0]);
            } catch (Exception e) {
                port = 6666;
                managerInputOutput.writeLineIO("Порт по умолчанию\n");
            }

            while (!connected) {
                try {
                    managerInputOutput.writeLineIO("Подключение к серверу...\n");
                    server = SocketChannel.open();
                    server.configureBlocking(true);

                    server.connect(new InetSocketAddress("localhost", port));
                    connected = true;
                    managerInputOutput.writeLineIO("Вы подключились к серверу\n");
                } catch (IOException e) {
                    managerInputOutput.writeLineIO("Сервер не доступен. Нажмите Enter для повторной попытки...\n");
                    if (managerInputOutput.readLineIO().trim().replaceAll("\\s+", " ").equalsIgnoreCase("exit")) {
                        new Exit(managerInputOutput).executeCommand(new String[]{}, server);
                        return;
                    }
                }
            }

            while (true) {
//                System.out.println("Y ");
//                try {
//                    server.socket().sendUrgentData(0);
//                } catch (RuntimeException e) {
//                    managerInputOutput.writeLineIO("Ошибка " + e.getMessage() + "\n");
//                } catch (IOException e) {
//                    managerInputOutput.writeLineIO("Сервер умер\n");
//                    connected = false;
//                    while (!connected) {
//                        try {
//                            managerInputOutput.writeLineIO("Подключение к серверу...\n");
//                            server = SocketChannel.open();
//                            server.configureBlocking(false);
//
//                            server.connect(new InetSocketAddress("localhost", port));
//                            connected = true;
//                            managerInputOutput.writeLineIO("Вы подключились к серверу\n");
//                        } catch (IOException er) {
//                            managerInputOutput.writeLineIO("Сервер не доступен. Нажмите Enter для повторной попытки...\n");
//                            if (managerInputOutput.readLineIO().trim().replaceAll("\\s+", " ").equalsIgnoreCase("exit")) {
//                                new Exit(managerInputOutput).executeCommand(new String[]{}, server);
//                                return;
//                            }
//                        }
//                    }
//                }

                String input = managerInputOutput.readLineIO("Введите команду : ");
                managerParserClient.parserCommand(input);
            }

        } catch (NoSuchElementException e) {
            managerInputOutput.writeLineIO("Завершение работы\n");
            managerInputOutput.closeIO();
            try {
                server.close();
                managerInputOutput.writeLineIO("Соединение с сервером закрыто\n");
            } catch (IOException er) {
                managerInputOutput.writeLineIO("Проблема, разрыв соединения\n");
            }
        } catch (RuntimeException e) {
            managerInputOutput.writeLineIO("Ошибка во время работы программы\n");
            e.printStackTrace();
        } finally {
            try {
                server.close();
            } catch (IOException e) {
                managerInputOutput.writeLineIO("Проблема, разрыв соединения\n");
            }
        }
    }
}
