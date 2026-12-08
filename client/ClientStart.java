package client;

import common.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClientStart {

    static void main(String[] args) {
        String host = GameConstants.HOST;
        int udpPort = GameConstants.UDP_PORT;
        if (args.length >= 1) {
            String hostAux = args[0].trim();
            if (hostAux.isEmpty()) {
                System.err.println("El host no puede estar vacío.");
                return;
            }
            host = hostAux;
        }
        if (args.length >= 2) {
            try {
                int portAux = Integer.parseInt(args[1].trim());
                if (!checkPort(portAux)) {
                    return;
                }
                udpPort = portAux;
            } catch (NumberFormatException e) {
                System.err.println("El puerto UDP debe ser un número.");
                return;
            }
        }
        Scanner sc = new Scanner(System.in);
        int tcpPort = discoverTcp(host, udpPort);
        if (tcpPort == -1){
            System.out.println("No se pudo conectar a la sala");
            return;
        }
        System.out.println("Sala encontrada, conectada por TCP al puerto " + tcpPort);
        try (Socket socket = new Socket(host, tcpPort)){
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            String nick;
            System.out.println("=======================");
            System.out.println("      Game Chat");
            System.out.println("=======================");
            while (true){
                System.out.println();
                System.out.print("Ingresa un nickname: ");
                nick = sc.nextLine();
                out.writeObject(new RegisterNick(nick));
                out.flush();
                Object o = in.readObject();
                if (o instanceof RegisterResponse response){
                    if (response.isAccept()){
                        System.out.println("BIENVENIDO A GAME CHAT " + nick.trim());
                        break;
                    }else {
                        System.out.println(response.getReason());
                    }
                }
            }
            Thread listenerThread = new Thread(new ServerListener(in));
            listenerThread.start();
            Thread keyboardThread = new Thread(new KeyboardSender(sc, out, socket, nick));
            keyboardThread.setDaemon(true);
            keyboardThread.start();
            listenerThread.join();

        }catch (IOException | ClassNotFoundException | InterruptedException e){
            System.err.println("Error de conexión: " + e.getMessage());
        }
    }

    static int discoverTcp(String host, int udpPort){
        try (DatagramSocket udp = new DatagramSocket()){
            udp.setSoTimeout(GameConstants.UDP_TIMEOUT_MS);
            byte[] codeAux = GameConstants.DISCOVER.getBytes(StandardCharsets.UTF_8);
            for (int i = 0; i < GameConstants.UDP_MAX_ATTEMPTS; i++) {
                System.out.println("Intento " + (i+1) + ": Enviando "+ GameConstants.DISCOVER
                + " a " + host);
                try {
                    udp.send(new DatagramPacket(codeAux, codeAux.length,
                            InetAddress.getByName(host), udpPort));

                    byte[] buf = new byte[GameConstants.UDP_BUFFER_SIZE];
                    DatagramPacket req = new DatagramPacket(buf, buf.length);
                    udp.receive(req);
                    String msg = new String(req.getData(), 0, req.getLength(), StandardCharsets.UTF_8);
                    if (msg.startsWith(GameConstants.ROOM + " ")){
                        try {
                            msg = msg.replace(GameConstants.ROOM, "").trim();
                            int port = Integer.parseInt(msg);
                            if (checkPort(port)){
                                System.out.println("Respuesta recibida: " + GameConstants.ROOM + " " + port);
                                return port;
                            }
                        }catch (NumberFormatException e){
                            System.err.println("Respuesta invalida por el servidor...");

                        }
                    }else {
                        System.out.println("Mensaje invalido por parte del servidor");
                    }
                }catch (SocketTimeoutException e){
                    System.err.println("Intento Fallido...");
                }
            }
            return -1;
        }catch (IOException e) {
            System.out.println(e.getMessage());
            return -1;
        }
    }

    public static boolean checkPort(int port){
        if (port >= GameConstants.MIN_PORT && port <= GameConstants.MAX_PORT) {
            return true;
        }
        System.out.println("Puerto fuera de rango: " + port);
        return false;
    }
}
