package server;
import common.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable{
    private String nickClient;
    private final Socket socket;
    private final PlayerRegistry registry;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public ClientHandler(Socket socket, PlayerRegistry registry) {
        this.socket = socket;
        this.registry = registry;
    }

    @Override
    public void run(){
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
            boolean registered = false;
            //bucle de registro
            while (!registered){
                registered = registerPlayer();
            }
            registry.broadcast(new ServerMessage
                            (GameConstants.SERVER_TEXT + " " + nickClient + " ha entrado al chat"),
                    this);
            //leer el chat hasta que el cliente salga
            chatLoop();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Cliente desconectado");
        } finally {
            if (nickClient != null){
                registry.remove(nickClient);
                registry.broadcast(new ServerMessage(
                        GameConstants.SERVER_TEXT + " " + nickClient + " ha abandonado el chat"),
                        this);
            }
            try {
                socket.close();
            } catch (IOException e) {System.err.println("Error al cerrar la conexión");}
        }
    }

    private void chatLoop() throws IOException, ClassNotFoundException {
        while (true){
            Object o = in.readObject();
            if (o instanceof ChatMessage chatMessage){
                String text = chatMessage.getText().trim();
                if (text.isEmpty()) {
                    continue;
                }
                ChatMessage chatText = new ChatMessage(nickClient, text);
                registry.broadcast(chatText, this);
            }
        }
    }
    private boolean registerPlayer() throws IOException, ClassNotFoundException {
        Object obj = in.readObject();
        if (!(obj instanceof RegisterNick request)){
            RegisterResponse registerResponse = new RegisterResponse(false,
                    "Error: se espera una peticion del registro");
            send(registerResponse);
            return false;
        }
        String reason = registry.register(request.getNick(), this);
        boolean accept = (reason == null);
        RegisterResponse registerResponse = new RegisterResponse(accept, reason);
        if (accept){
            nickClient = request.getNick().trim();
        }
        send(registerResponse);
        return accept;
    }

    public synchronized void send(Object o) throws IOException{
        out.writeObject(o);
        out.flush();
    }

    public String getNickClient() {return nickClient;}
}
