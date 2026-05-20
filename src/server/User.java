package server;

import java.io.Serializable;

public class User  implements Serializable{
    private String fullName;
    private String username;
    private int age;
    private String password;

    public User(String fullName, String username, int age, String password) {
        this.fullName = fullName;
        this.username = username;
        this.age = age;
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }



}
