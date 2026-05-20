package server;

import java.util.HashMap;
import java.io.*;

public class UserManagement {

    private static final String Data_file="users.dat";
    private HashMap<String,User> users= new HashMap<>();

    public UserManagement(){
        loadUsers();
    }

    public synchronized boolean signUp(User user){
        if (users.containsKey(user.getUsername())) return false;
        users.put(user.getUsername(),user);
        saveUsers();
        return true;
    }

    public synchronized boolean login(String username , String password){
        if(!users.containsKey(username)) return false;
        User user = users.get(username);
        return user.getPassword().equals(password);
    }

    private void saveUsers(){
        try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(Data_file))){
            oos.writeObject(users);
        }catch (IOException e){
            System.out.println(e.getMessage());
        }

    }

    private void loadUsers(){
        File file = new File(Data_file);
        if(!file.exists()) return;

        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))){
            users = (HashMap<String, User>) ois.readObject();
        }catch(Exception e){
            System.out.println(e.getMessage());
        }

    }
}
