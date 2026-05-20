package server;

import java.io.IOException;
import java.net.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {
    private static final int PORT = 7777;

    private static Set<ClientHandler> clientHandlers = Collections.synchronizedSet(new HashSet<>());
    private static Map<String,ClientHandler> activeUsers = new ConcurrentHashMap<>();

    public static void addActiveUser(String username , ClientHandler handler){
        activeUsers.put(username, handler);

    }

    public static void removeActiveUser(String username) {
        if (username != null) {
            activeUsers.remove(username);
            System.out.println("User removed: " + username);
        }
    }
    public static void to_Active_Users(){
        String list= "USERLIST|" + String.join(",",activeUsers.keySet());

        for(ClientHandler handler : activeUsers.values()){
            handler.SendMessage(list);
        }
    }


    public static void routeMessage(String from , String to , String content){
        String cmd_format = (to.equals("ALL")) ? "[GLOBAL]" + from + ":" + content
                                               : "[PRIVATE]" + from + ":" + content ;

        if(to.equals("ALL")){
            activeUsers.values().forEach(h -> h.SendMessage(cmd_format));
        }else{
            if(activeUsers.containsKey(to)){
                activeUsers.get(to).SendMessage(cmd_format);
                activeUsers.get(from).SendMessage(cmd_format);

            }
        }
    }




    public static void main(String[] args){
        System.out.println("Server started on port : "+PORT);
        try{
            ServerSocket server_socket = new ServerSocket(PORT);
            while(true){
                Socket client_socket = server_socket.accept();
                ClientHandler handler = new ClientHandler(client_socket,clientHandlers);
                clientHandlers.add(handler);

                new Thread(handler).start();
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }


}



