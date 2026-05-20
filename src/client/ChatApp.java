package client;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ChatApp extends Application {
    private Stage stage;
    private NetworkService network;



    @Override
    public void start(Stage stage) {
        this.stage = stage;
        this.network = new NetworkService("127.0.0.1", 7777);
        showLogin();
    }

    public void showLogin() {
        LoginView view = new LoginView(this, network);
        Scene scene = new Scene(view.getView(), 350, 450);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    public void showChat(String user) {
        ChatView view = new ChatView(this,network, user);
        Scene scene = new Scene(view.getView(), 500, 400);
        scene.getStylesheets().add(getClass().getResource("ChatStyle.css").toExternalForm());
        stage.setTitle("Logged in as : "+user);
        stage.setScene(scene);
    }



    public static void main(String[] args) { launch(args); }
}