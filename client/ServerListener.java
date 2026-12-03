package client;

import common.ChatMessage;
import common.ServerMessage;

import java.io.IOException;
import java.io.ObjectInputStream;

public class ServerListener implements Runnable{

    private final ObjectInputStream in;

    public ServerListener(ObjectInputStream in) {
        this.in = in;
    }

    @Override
    public void run() {
        while (true){
            try {
                Object o = in.readObject();
                if (o instanceof ServerMessage message){
                    System.out.println(message.getText());
                }else if (o instanceof ChatMessage chatMessage){
                    System.out.println("[" + chatMessage.getPlayer() +"]" + " " + chatMessage.getText());
                }
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Conexión con el servidor cerrada");
                return;
            }

        }
    }
}
