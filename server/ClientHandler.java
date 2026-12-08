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

            while (!registered){
                registered = registerPlayer();
            }
            registry.broadcast(new ServerMessage
                            (GameConstants.SERVER_TEXT + " " + nickClient + " ha entrado al chat"),
                    this);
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
            if (o instanceof CommandMessage commandMessage){
                String text = commandMessage.getCommand();
                if (text == null || text.trim().isEmpty()){continue;}
                handleCommand(commandMessage.getCommand());

            } else if (o instanceof ChatMessage chatMessage){
                String text = chatMessage.getText();
                if (text == null || text.trim().isEmpty()){continue;}
                text = chatMessage.getText().trim();
                if (text.isEmpty()) {
                    continue;
                }
                ChatMessage chatText = new ChatMessage(nickClient, text);
                registry.broadcast(chatText, this);
            }
        }
    }

    private void handleCommand(String text) throws IOException {
        String[] textCommand = text.trim().split("\\s+");
        String command = textCommand[0].toLowerCase();
        switch (command) {
            case GameConstants.SUMMARY_COMMAND:
                if (textCommand.length == 1) {
                    registry.summaryCommand();
                } else {
                    sendSyntaxError("Uso: " + GameConstants.SUMMARY_COMMAND);
                }
                break;
            case GameConstants.HELP_COMMAND:
                if (textCommand.length == 1) {
                    send(helpCommand());
                } else {
                    sendSyntaxError("Uso: " + GameConstants.HELP_COMMAND);
                }
                break;
            case GameConstants.ATTACK_COMMAND:
                if (textCommand.length == 2) {
                    String targetNick = textCommand[1];
                    String reponses = registry.attackCommand(nickClient, targetNick);
                    if (reponses != null){
                        ServerMessage serverMessage = new ServerMessage(GameConstants.SERVER_TEXT + " " +reponses);
                        send(serverMessage);
                    }
                } else {
                    sendSyntaxError("Uso: " + GameConstants.ATTACK_COMMAND + " <nombre_usuario>");
                }
                break;
            case GameConstants.MINE_COMMAND:
                if (textCommand.length == 1){
                    String data = registry.mineCommand(nickClient);
                    if (data != null){
                        ServerMessage message = new ServerMessage(data);
                        send(message);
                    }
                }else {
                    sendSyntaxError("Uso: " + GameConstants.MINE_COMMAND );
                }
                break;
            case GameConstants.GIVE_COMMAND:
                if (textCommand.length == 3){
                    try {
                        int amount = Integer.parseInt(textCommand[1]);
                        String receiver = textCommand[2];
                        if (amount <= 0){
                            ServerMessage serverMessage = new ServerMessage(
                                    GameConstants.SERVER_TEXT + " No puedes dar una cantidad negativa o 0"
                            );
                            send(serverMessage);
                            break;
                        }
                        String reponses = registry.giveCommand(nickClient, receiver, amount);
                        if (reponses != null){
                            ServerMessage serverMessage = new ServerMessage(GameConstants.SERVER_TEXT + " "
                                    + reponses);
                            send(serverMessage);
                        }
                    } catch (NumberFormatException e){
                        sendSyntaxError("Uso: " + GameConstants.GIVE_COMMAND + " <cantidad> <nombre_usuario>" );
                        break;
                    }
                }else {
                    sendSyntaxError("Uso: " + GameConstants.GIVE_COMMAND + " <cantidad> <nombre_usuario>" );
                }
                break;
            default:
                ServerMessage serverMessage = new ServerMessage(
                        GameConstants.SERVER_TEXT + " Comando desconocido"
                );
                send(serverMessage);
                break;
        }
    }

    private void sendSyntaxError(String usage) throws IOException {
        ServerMessage serverMessage = new ServerMessage(
                GameConstants.SERVER_TEXT + " Sintaxis incorrecta. " + usage
        );
        send(serverMessage);
    }

    private ServerMessage helpCommand(){
        StringBuilder sb = new StringBuilder();
        sb.append(GameConstants.SERVER_TEXT + " Comandos disponibles")
                .append("\n")
                .append(GameConstants.HELP_COMMAND + ": Muestra los comandos" )
                .append("\n")
                .append(GameConstants.EXIT_COMMAND + ": Sales del chat")
                .append("\n")
                .append(GameConstants.SUMMARY_COMMAND + ": Muestra los datos de todos los jugadores")
                .append("\n")
                .append(GameConstants.ATTACK_COMMAND + " <nombre_usuario>" + ": Ataca a otro jugador")
                .append("\n")
                .append(GameConstants.MINE_COMMAND + ": Muestra tus datos")
                .append("\n")
                .append(GameConstants.GIVE_COMMAND + " <cantidad> <nombre_usuario>"
                        +": Donas una cantidad de monedas a un jugador");

        String help = sb.toString();
        return new ServerMessage(help);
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
