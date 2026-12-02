package client;

import common.GameConstants;
import common.RegisterNick;
import common.RegisterResponse;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClientStart {

    static void main() {
        Scanner sc = new Scanner(System.in);
        int tcpPort = discoverTcp(GameConstants.HOST, GameConstants.UDP_PORT);
        System.out.println("PORT TCP " + tcpPort);
        if (tcpPort == -1){
            System.out.println("No se pudo conectar a la sala ");
            return;
        }
        try (Socket socket = new Socket(GameConstants.HOST, tcpPort)){

            System.out.println("Conectado al puerto " + tcpPort);
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

            while (true){
                System.out.print("Ingresa un nickname: ");
                String nick = sc.nextLine();
                out.writeObject(new RegisterNick(nick));
                out.flush();

                Object o = in.readObject();
                if (o instanceof RegisterResponse response){
                    if (response.isAccept()){
                        System.out.println("Registrado como " + nick);
                        break;
                    }else {
                        System.out.println(response.getReason());
                    }
                }

            }
            sc.nextLine();
        }catch (IOException | ClassNotFoundException e){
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
