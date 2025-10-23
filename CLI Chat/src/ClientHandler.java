import java.io.*;
import java.net.Socket;
import java.util.Set;

public class ClientHandler implements Runnable {

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String username;
    private Set<ClientHandler> clients;

    public ClientHandler(Socket socket, Set<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
    }
    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            out.println("Please enter your username: ");
            username = in.readLine();
            broadcast(username + " joined");

            String message;
            while ((message = in.readLine()) != null) {
                if (message.equalsIgnoreCase("/exit")) {
                    break;
                }
                broadcast(username + ": " + message);
            }
        } catch (IOException e) {
            System.out.println("Disconnected.");
        }finally {
            try {
                socket.close();
            } catch (IOException e) {}
            clients.remove(this);
            broadcast(username + " left the chat.");
        }
    }

    private void broadcast(String msg) {
        synchronized (clients) {
            for (ClientHandler client : clients) {
                client.out.println(msg);
            }
        }
    }
}
