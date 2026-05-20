package client;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class ChatView {
    private BorderPane root = new BorderPane();
    private ListView<String> messageList = new ListView<>();
    private TextField input = new TextField();
    private Button sendBtn = new Button("Send");
    private ListView<String> userListView = new ListView<>();
    private String currentRecipient = "ALL"; // Default to Global
    private Label chatTitle = new Label("Chatting with: Global");




    public ChatView(ChatApp app, NetworkService network, String username) {
        root.setPadding(new Insets(10));

        //Top Bar Container
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7; -fx-border-width: 0 0 1 0;");

        // Title and the Dynamic "Chatting with" Label
        VBox titleContainer = new VBox(2); // Stack labels vertically for a pro look
        Label titleLabel = new Label("Global Chat Room");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        chatTitle.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
        titleContainer.getChildren().addAll(titleLabel, chatTitle);

        //Logout Button and Spacer
        Button logoutBtn = new Button("Log Out");
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS); // This pushes the logout button to the far right

        // Assemble and set as Top
        topBar.getChildren().addAll(titleContainer, spacer, logoutBtn);


        // Message Input
        HBox bottomBar = new HBox(10);
        bottomBar.setPadding(new Insets(10, 0, 0, 0));
        HBox.setHgrow(input, Priority.ALWAYS);
        bottomBar.getChildren().addAll(input, sendBtn);


        logoutBtn.setOnAction(e -> {
            network.closeConnection(); // Close the socket
            app.showLogin(); // Swap back to login screen
        });

        // SIDEBAR: Active Users
        VBox sidePanel = new VBox(10);
        sidePanel.setPadding(new Insets(10));
        sidePanel.setPrefWidth(150);

        Label sideTitle = new Label("Online Users");
        sideTitle.setStyle("-fx-font-weight: bold;");

        root.setCenter(messageList);
        root.setBottom(bottomBar);

        root.setTop(topBar);

        sidePanel.getChildren().addAll(sideTitle, userListView);
        root.setRight(sidePanel);



        root.setBottom(bottomBar);


        userListView.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(" ● " + item); // Unicode circle
                    setStyle("-fx-text-fill: " + (item.equals("ALL") ? "blue" : "green") + ";");
                }
            }
        });

        // Handle clicking a user to start a private chat
        userListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                currentRecipient = newVal;
                chatTitle.setText("Chatting with: " + currentRecipient);
            }
        });


        // Sending messages
        input.setOnAction(e -> sendBtn.fire());


        sendBtn.setOnAction(e -> {
            String msg = input.getText();
            if (!msg.isEmpty()) {
                network.sendMessage("MSG|" + currentRecipient + "|" + msg);
                input.clear();
            }
        });

        network.startListening(data -> {
            Platform.runLater(() -> {
                if (data.startsWith("USERLIST|")) {
                    String[] names = data.substring(9).split(",");
                    userListView.getItems().clear();
                    userListView.getItems().add("ALL"); // Option for global chat
                    userListView.getItems().addAll(names);
                } else {
                    messageList.getItems().add(data);
                }
            });
        });




    }

    public BorderPane getView() { return root; }
}