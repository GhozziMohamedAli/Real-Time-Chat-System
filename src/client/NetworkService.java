package client;

import java.io.*;
import java.net.*;
import java.util.function.Consumer;

public class NetworkService {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public NetworkService(String ip, int port) {
        try {
            socket = new Socket(ip, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (IOException e) { e.printStackTrace(); }
    }

    public String sendRequest(String req) {
        out.println(req);
        try { return in.readLine(); } catch (IOException e) { return "ERR"; }
    }

    public void startListening(Consumer<String> callback) {
        new Thread(() -> {
            try {
                String msg;
                while ((msg = in.readLine()) != null) callback.accept(msg);
            } catch (IOException e) { e.printStackTrace(); }
        }).start();
    }

    public void sendMessage(String msg) { out.println(msg); }

    public void closeConnection() {
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}