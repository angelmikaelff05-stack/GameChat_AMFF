package client;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class KeyboardSender implements Runnable{
    private final Scanner sc;
    private final ObjectOutputStream out;
    private final Socket socket;
    private final String nick;

    public KeyboardSender(Scanner sc, ObjectOutputStream out, Socket socket, String nick) {
        this.sc = sc;
        this.out = out;
        this.socket = socket;
        this.nick = nick;
    }


    @Override
    public void run() {
        try {
            while (true){
                if (sc.nextLine().equalsIgnoreCase("/salir")){
                    break;
                }
            }
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Se cerro el socket");
            }

        }
    }
}
