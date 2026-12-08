package client;

import common.ChatMessage;
import common.CommandMessage;
import common.GameConstants;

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
                String text = sc.nextLine().trim();
                if (text.equalsIgnoreCase(GameConstants.EXIT_COMMAND)){break;}
                if (text.isEmpty()){continue;}
                if (text.startsWith(GameConstants.COMMAND_PREFIX)){
                    out.writeObject(new CommandMessage(text));
                    out.flush();
                }else {
                    out.writeObject(new ChatMessage(nick, text));
                    out.flush();
                    System.out.println("[Tú] " + text);
                }
            }


        } catch (IOException e) {
            System.err.println("Error de envío");
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.err.println("Error al cerrar la conexión");
            }

        }
    }
}
