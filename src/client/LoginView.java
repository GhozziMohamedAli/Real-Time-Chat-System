package client;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class LoginView {
    private VBox root = new VBox(10);
    private ChatApp app;
    private NetworkService net;

    public LoginView(ChatApp app, NetworkService net) {
       this.app = app;
       this.net = net;
       showLoginFields();
    }

    private void showLoginFields(){
        root.getChildren().clear(); // clean screen

        TextField userIn = new TextField(); userIn.setPromptText("Username");
        PasswordField passIn = new PasswordField(); passIn.setPromptText("Password");
        Button loginBtn = new Button("Login");
        Button switchBtn = new Button("Don't have an account? Sign Up");

        loginBtn.setOnAction(e -> {
            String res = net.sendRequest("LOGIN|" + userIn.getText() + "|" + passIn.getText());
            if (res.equals("SUCCESS")) {
                app.showChat(userIn.getText());
            } else {
                showError("Login Failed", "Invalid username or password.");
            }
        });

        switchBtn.setOnAction(e -> showSignupFields());
        root.getChildren().addAll(new Label("Login"), userIn, passIn, loginBtn, switchBtn);

    }

    private void showSignupFields(){
        root.getChildren().clear();

        TextField nameIn = new TextField(); nameIn.setPromptText("Full Name");
        TextField ageIn = new TextField(); ageIn.setPromptText("Age");
        TextField userIn = new TextField(); userIn.setPromptText("Username");
        PasswordField passIn = new PasswordField(); passIn.setPromptText("Password");
        Button registerBtn = new Button("Register");
        Button backBtn = new Button("Back to Login");

        registerBtn.setOnAction(e -> {
            String res = net.sendRequest("SIGNUP|" + nameIn.getText() + "|" + userIn.getText() + "|" + ageIn.getText() + "|" + passIn.getText());
            if (res.equals("SUCCESS")) {
                showLoginFields();
            } else {
                showError("Signup Failed", "User could not be created.");
            }
        });

        backBtn.setOnAction(e -> showLoginFields());
        root.getChildren().addAll(new Label("Sign Up"), nameIn, ageIn, userIn, passIn, registerBtn, backBtn);
    }

    public void showError(String title, String msg){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public VBox getView() { return root; }
}