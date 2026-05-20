package server;

import java.net.*;
import java.io.*;
import java.util.*;



public class ClientHandler implements Runnable {
    private Socket socket;
    private Set<ClientHandler> ClientHandlers;
    private PrintWriter out;
    private BufferedReader in;

    UserManagement UM = new UserManagement();


    private String username;

    public ClientHandler(Socket s ,Set<ClientHandler> CHS){
        this.socket = s;
        this .ClientHandlers = CHS;
    }

    public String getUsername(){
        return this.username;
    }
    @Override
    public void run(){
        try{
            boolean auth = false;

            Scanner sc = new Scanner(System.in);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(),true);

            //Authentication
            while(!auth){
                String req = in.readLine();
                if(req==null) return;

                String[] parts = req.split("\\|");

                String cmd = parts[0];

                if(cmd.equals("SIGNUP")){
                    User user = new User(parts[1],parts[2],Integer.parseInt(parts[3]),parts[4]);
                    if(UM.signUp(user)){
                        out.println("SUCCESS");
                    }else{
                        out.println("Sign up Failed");
                    }
                }else if(cmd.equals("LOGIN")){
                    if(UM.login(parts[1],parts[2])){
                        this.username = parts[1];
                        out.println("SUCCESS");

                        ChatServer.addActiveUser(this.username, this);

                        ChatServer.to_Active_Users();
                        auth = true;

                    }else{
                        out.println("Login Failed!");
                    }
                }else{
                    out.println("Command not available");
                }

            }
            // Start Chatting
            String msg;
            while((msg = in.readLine()) != null) {
                // format MSG|TO|CONTENT
                String[] parts = msg.split("\\|", 3);
                if (parts.length == 3 && parts[0].equals("MSG")) {
                    String to = parts[1];
                    String content = parts[2];
                    ChatServer.routeMessage(this.username, to, content);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }finally {
            ChatServer.removeActiveUser(this.username);
            ChatServer.to_Active_Users();
        }

    }

    public void SendMessage(String msg){
        out.println(msg);
    }


}
