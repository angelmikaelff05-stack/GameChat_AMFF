package client;

import common.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClientStart {

    static void main() {
        Scanner sc = new Scanner(System.in);
        Thread listenerThread;
        int tcpPort = discoverTcp(GameConstants.HOST, GameConstants.UDP_PORT);
        if (tcpPort == -1){
            System.out.println("No se pudo conectar a la sala");
            return;
        }
        try (Socket socket = new Socket(GameConstants.HOST, tcpPort)){
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();

            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            String nick;
            while (true){
                System.out.print("Ingresa un nickname: ");
                nick = sc.nextLine();
                out.writeObject(new RegisterNick(nick));
                out.flush();

                Object o = in.readObject();
                if (o instanceof RegisterResponse response){
                    if (response.isAccept()){
                        System.out.println("Registrado como " + nick.trim());
                        break;
                    }else {
                        System.out.println(response.getReason());
                    }
                }
            }

            //aqui debo de continuar con cloude. seguir el ultimo chat. Descansa
            while (true){
                listenerThread = new Thread(new ServerListener(in));
                listenerThread.start();
                String text = sc.nextLine();
                if (text.isEmpty()){continue;}
                out.writeObject(new ChatMessage(nick, text));
                out.flush();
                System.out.println("[Tú] " + text.trim());
                Thread keyboardThread = new Thread(new KeyboardSender(sc, out, socket, nick));
                keyboardThread.setDaemon(true);
                keyboardThread.start();
                listenerThread.join();
            }
        }catch (IOException | ClassNotFoundException | InterruptedException e){
            System.out.println(e.getMessage());
        }


    }

    static int discoverTcp(String host, int udpPort){
        try (DatagramSocket udp = new DatagramSocket()){
            udp.setSoTimeout(GameConstants.UDP_TIMEOUT_MS);
            byte[] codeAux = GameConstants.DISCOVER.getBytes(StandardCharsets.UTF_8);
            for (int i = 0; i < GameConstants.UDP_MAX_ATTEMPTS; i++) {
                try {
                    System.out.println("Intento " + (i+1));
                    System.out.println("Codigo " + GameConstants.DISCOVER);
                    udp.send(new DatagramPacket(codeAux, codeAux.length,
                            InetAddress.getByName(host), udpPort));

                    byte[] buf = new byte[256];
                    DatagramPacket req = new DatagramPacket(buf, buf.length);
                    udp.receive(req);
                    String msg = new String(req.getData(), 0, req.getLength(), StandardCharsets.UTF_8);
                    if (msg.startsWith(GameConstants.ROOM + " ")){
                        try {
                            msg = msg.replace("ROOM ", "").trim();
                            int port = Integer.parseInt(msg);
                            if (checkPort(port)){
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
