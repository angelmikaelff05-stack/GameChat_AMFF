package server;

import common.GameConstants;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerStart {
    static void main() {
        try (ServerSocket tcp = new ServerSocket(0)){
            int port = tcp.getLocalPort();

            System.out.println("Servicio UDP escuchando en el puerto " + GameConstants.UDP_PORT);
            System.out.println("TCP escuchando desde " + port);
            Thread udpThread = new Thread(() -> connectUdt(port));
            udpThread.setDaemon(true);
            udpThread.start();

            PlayerRegistry registry = new PlayerRegistry();
            try (ExecutorService pool = Executors.newCachedThreadPool()){
                while(true){
                    Socket socket = tcp.accept();
                    pool.execute(new ClientHandler(socket, registry));
                    System.out.println("Cliente aceptado");
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    static void connectUdt(int tcpPort){
        try (DatagramSocket udp = new DatagramSocket(GameConstants.UDP_PORT)){
            while (true){
                try {
                    byte[] buf = new byte[GameConstants.UDP_BUFFER_SIZE];
                    DatagramPacket req = new DatagramPacket(buf, buf.length);
                    udp.receive(req);
                    String msg = new String(req.getData(), 0, req.getLength(), StandardCharsets.UTF_8);
                    if (msg.equals(GameConstants.DISCOVER)){
                        System.out.println(msg + " recibido: Respondemos con -> " + GameConstants.ROOM);
                        String room = GameConstants.ROOM + " " +tcpPort;
                        byte[] msgPort = room.getBytes(StandardCharsets.UTF_8);
                        udp.send(new DatagramPacket(msgPort, msgPort.length,
                                req.getAddress(), req.getPort()));
                    }
                }catch (IOException e) {
                    System.out.println("ERROR UDP " + e.getMessage());
                }
            }

        }catch (IOException e) {
            System.err.println("ERROR: No se pudo abrir el puerto UDP " + GameConstants.UDP_PORT);
            System.exit(1);
        }
    }



}
