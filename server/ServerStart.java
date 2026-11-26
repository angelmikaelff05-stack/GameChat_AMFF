package server;

import java.io.IOException;
import java.net.ServerSocket;

public class ServerStart {

    static void main() {
//mensaje 1
        try (ServerSocket serverSocket = new ServerSocket(0)){

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
