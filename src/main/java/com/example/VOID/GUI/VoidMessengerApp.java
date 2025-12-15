package com.example.VOID.GUI;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

public class VoidMessengerApp extends Application {

    private String currentUsername;
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.currentUsername = "User";
        showMessenger();
    }

    public void startWithUser(Stage stage, String username) {
        this.primaryStage = stage;
        this.currentUsername = username;
        showMessenger();
    }

    private void showMessenger() {
        AppConfig config = AppConfig.load();

        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-container");

        root.setLeft(createLeftPanel());
        root.setCenter(createCenterPanel());
        root.setRight(createRightPanel());

        Scene scene = new Scene(root, config.getWindowWidth(), config.getWindowHeight());
        scene.getStylesheets().add(getClass().getResource("/styles/dark-theme.css").toExternalForm());

        primaryStage.setTitle(config.getWindowTitle() + " - " + currentUsername);
        primaryStage.setMinWidth(config.getMinWidth());
        primaryStage.setMinHeight(config.getMinHeight());
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void logout() {
        AuthService.getInstance().logout();
        AuthView authView = new AuthView(primaryStage);
        primaryStage.setScene(authView.createScene());
        primaryStage.setWidth(400);
        primaryStage.setHeight(500);
        primaryStage.centerOnScreen();
    }

    private VBox createLeftPanel() {
        VBox leftPanel = new VBox(10);
        leftPanel.getStyleClass().add("left-panel");
        leftPanel.setPrefWidth(250);
        leftPanel.setPadding(new Insets(15));

        // Logo
        Label logo = new Label("VOID");
        logo.getStyleClass().add("logo");
        logo.setMaxWidth(Double.MAX_VALUE);
        logo.setAlignment(javafx.geometry.Pos.CENTER);

        // Search
        HBox searchBox = new HBox(10);
        searchBox.getStyleClass().add("search-box");
        FontIcon searchIcon = new FontIcon(Feather.SEARCH);
        searchIcon.setIconSize(16);
        searchIcon.setIconColor(javafx.scene.paint.Color.web("#888888"));
        TextField searchField = new TextField();
        searchField.setPromptText("Search conversations");
        searchField.getStyleClass().add("search-field");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchBox.getChildren().addAll(searchIcon, searchField);

        // Contact List
        VBox contactList = new VBox(5);
        contactList.getStyleClass().add("contact-list");
        contactList.getChildren().addAll(
                createContactItem("Sarah Chen", "Great work on the project", "12:45 PM", true, true),
                createContactItem("Mike Johnson", "Can we schedule a meeting", "11:30 AM", false, false),
                createContactItem("Emma Wilson", "Thanks for the quick response", "10:15 AM", true, false),
                createContactItem("Design Team", "Alex: New mockups are ready", "9:45 AM", true, false),
                createContactItem("Alex Rodriguez", "Perfect! See you then", "Yesterday", false, false)
        );

        ScrollPane scrollPane = new ScrollPane(contactList);
        scrollPane.getStyleClass().add("contact-scroll");
        scrollPane.setFitToWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // Logout button
        Button logoutBtn = new Button("Logout");
        logoutBtn.setGraphic(createIcon(Feather.LOG_OUT, 16, "#888888"));
        logoutBtn.getStyleClass().add("logout-btn");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> logout());

        leftPanel.getChildren().addAll(logo, searchBox, scrollPane, logoutBtn);
        return leftPanel;
    }

    private HBox createContactItem(String name, String lastMessage, String time, boolean online, boolean selected) {
        HBox item = new HBox(10);
        item.getStyleClass().add("contact-item");
        if (selected) item.getStyleClass().add("contact-item-selected");
        item.setPadding(new Insets(10));
        item.setAlignment(Pos.CENTER_LEFT);

        // Avatar
        StackPane avatarPane = new StackPane();
        Circle avatar = new Circle(20);
        avatar.getStyleClass().add("avatar");
        avatarPane.getChildren().add(avatar);

        if (online) {
            Circle statusDot = new Circle(6);
            statusDot.getStyleClass().add("status-online");
            StackPane.setAlignment(statusDot, Pos.BOTTOM_RIGHT);
            avatarPane.getChildren().add(statusDot);
        }

        // Text
        VBox textContent = new VBox(2);
        HBox nameRow = new HBox(5);

        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("contact-name");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label timeLabel = new Label(time);
        timeLabel.getStyleClass().add("contact-time");
        nameRow.getChildren().addAll(nameLabel, spacer, timeLabel);

        Label messageLabel = new Label(lastMessage);
        messageLabel.getStyleClass().add("contact-last-message");

        textContent.getChildren().addAll(nameRow, messageLabel);
        HBox.setHgrow(textContent, Priority.ALWAYS);

        item.getChildren().addAll(avatarPane, textContent);

        item.setOnMouseEntered(e -> { if (!selected) item.getStyleClass().add("contact-item-hover"); });
        item.setOnMouseExited(e -> item.getStyleClass().remove("contact-item-hover"));

        return item;
    }

    private VBox createCenterPanel() {
        VBox centerPanel = new VBox();
        centerPanel.getStyleClass().add("center-panel");

        // Header
        HBox chatHeader = new HBox(10);
        chatHeader.getStyleClass().add("chat-header");
        chatHeader.setAlignment(Pos.CENTER_LEFT);
        chatHeader.setPadding(new Insets(15));

        StackPane avatarPane = new StackPane();
        Circle avatar = new Circle(20);
        avatar.getStyleClass().add("avatar");
        Circle statusDot = new Circle(6);
        statusDot.getStyleClass().add("status-online");
        StackPane.setAlignment(statusDot, Pos.BOTTOM_RIGHT);
        avatarPane.getChildren().addAll(avatar, statusDot);

        VBox headerText = new VBox(2);
        Label nameLabel = new Label("Sarah Chen");
        nameLabel.getStyleClass().add("header-name");
        Label statusLabel = new Label("Active now");
        statusLabel.getStyleClass().add("header-status");
        headerText.getChildren().addAll(nameLabel, statusLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button callBtn = new Button();
        callBtn.setGraphic(createIcon(Feather.PHONE, 18, "#888888"));
        Button videoBtn = new Button();
        videoBtn.setGraphic(createIcon(Feather.VIDEO, 18, "#888888"));
        Button menuBtn = new Button();
        menuBtn.setGraphic(createIcon(Feather.MORE_VERTICAL, 18, "#888888"));
        callBtn.getStyleClass().add("header-btn");
        videoBtn.getStyleClass().add("header-btn");
        menuBtn.getStyleClass().add("header-btn");

        chatHeader.getChildren().addAll(avatarPane, headerText, spacer, callBtn, videoBtn, menuBtn);

        // Messages
        VBox messagesArea = new VBox(15);
        messagesArea.getStyleClass().add("messages-area");
        messagesArea.setPadding(new Insets(20));
        messagesArea.getChildren().addAll(
                createMessage("Hey! I've been reviewing the latest designs and they look fantastic. The user flow is much cleaner now.", "12:30 PM", false),
                createMessage("Thanks! I'm glad you like the improvements. The team worked really hard on simplifying the navigation.", "12:32 PM", true),
                createMessage("I have some feedback on the color scheme. Could we try a slightly darker shade for the secondary buttons?", "12:35 PM", false),
                createFileMessage("Project_Wireframes_v2.pdf", "2.3 MB", "12:35 PM"),
                createMessage("Perfect! I'll download this and review it with the team. We can implement those color changes by tomorrow.", "12:45 PM", true)
        );

        ScrollPane messagesScroll = new ScrollPane(messagesArea);
        messagesScroll.getStyleClass().add("messages-scroll");
        messagesScroll.setFitToWidth(true);
        VBox.setVgrow(messagesScroll, Priority.ALWAYS);

        // Input
        HBox inputArea = new HBox(10);
        inputArea.getStyleClass().add("input-area");
        inputArea.setPadding(new Insets(15));
        inputArea.setAlignment(Pos.CENTER);

        Button attachBtn = new Button();
        attachBtn.setGraphic(createIcon(Feather.PAPERCLIP, 18, "#888888"));
        attachBtn.getStyleClass().add("attach-btn");

        TextField messageInput = new TextField();
        messageInput.setPromptText("Type a message...");
        messageInput.getStyleClass().add("message-input");
        HBox.setHgrow(messageInput, Priority.ALWAYS);

        Button emojiBtn = new Button();
        emojiBtn.setGraphic(createIcon(Feather.SMILE, 18, "#888888"));
        emojiBtn.getStyleClass().add("emoji-btn");

        Button sendBtn = new Button();
        sendBtn.setGraphic(createIcon(Feather.SEND, 16, "#ffffff"));
        sendBtn.getStyleClass().add("send-btn");

        inputArea.getChildren().addAll(attachBtn, messageInput, emojiBtn, sendBtn);

        centerPanel.getChildren().addAll(chatHeader, messagesScroll, inputArea);
        return centerPanel;
    }

    private HBox createMessage(String text, String time, boolean isOutgoing) {
        HBox messageRow = new HBox();
        messageRow.setAlignment(isOutgoing ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

        VBox messageBox = new VBox(5);
        messageBox.getStyleClass().add(isOutgoing ? "message-outgoing" : "message-incoming");
        messageBox.setMaxWidth(400);
        messageBox.setPadding(new Insets(12, 15, 12, 15));

        if (!isOutgoing) {
            Circle avatar = new Circle(16);
            avatar.getStyleClass().add("avatar-small");
            HBox wrapper = new HBox(10);
            wrapper.setAlignment(Pos.TOP_LEFT);

            Label messageText = new Label(text);
            messageText.getStyleClass().add("message-text");
            messageText.setWrapText(true);

            wrapper.getChildren().addAll(avatar, messageText);
            messageBox.getChildren().add(wrapper);
        } else {
            Label messageText = new Label(text);
            messageText.getStyleClass().add("message-text-outgoing");
            messageText.setWrapText(true);
            messageBox.getChildren().add(messageText);
        }

        Label timeLabel = new Label("Today at " + time);
        timeLabel.getStyleClass().add("message-time");

        VBox container = new VBox(5);
        container.setAlignment(isOutgoing ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        container.getChildren().addAll(messageBox, timeLabel);

        messageRow.getChildren().add(container);
        return messageRow;
    }

    private HBox createFileMessage(String fileName, String fileSize, String time) {
        HBox messageRow = new HBox();
        messageRow.setAlignment(Pos.CENTER_LEFT);

        VBox container = new VBox(5);

        HBox fileBox = new HBox(10);
        fileBox.getStyleClass().add("file-message");
        fileBox.setPadding(new Insets(12, 15, 12, 15));
        fileBox.setAlignment(Pos.CENTER_LEFT);

        Circle avatar = new Circle(16);
        avatar.getStyleClass().add("avatar-small");

        VBox fileIcon = new VBox();
        fileIcon.getStyleClass().add("file-icon");
        Label pdfLabel = new Label("PDF");
        pdfLabel.getStyleClass().add("file-icon-text");
        fileIcon.getChildren().add(pdfLabel);
        fileIcon.setAlignment(Pos.CENTER);
        fileIcon.setPrefSize(40, 45);

        VBox fileInfo = new VBox(2);
        Label nameLabel = new Label(fileName);
        nameLabel.getStyleClass().add("file-name");
        Label sizeLabel = new Label(fileSize);
        sizeLabel.getStyleClass().add("file-size");
        fileInfo.getChildren().addAll(nameLabel, sizeLabel);

        Button downloadBtn = new Button();
        downloadBtn.setGraphic(createIcon(Feather.DOWNLOAD, 16, "#888888"));
        downloadBtn.getStyleClass().add("download-btn");

        fileBox.getChildren().addAll(avatar, fileIcon, fileInfo, downloadBtn);

        Label timeLabel = new Label("Today at " + time);
        timeLabel.getStyleClass().add("message-time");

        container.getChildren().addAll(fileBox, timeLabel);
        messageRow.getChildren().add(container);
        return messageRow;
    }

    private VBox createRightPanel() {
        VBox rightPanel = new VBox(20);
        rightPanel.getStyleClass().add("right-panel");
        rightPanel.setPrefWidth(220);
        rightPanel.setPadding(new Insets(20));
        rightPanel.setAlignment(Pos.TOP_CENTER);

        // Profile
        StackPane avatarPane = new StackPane();
        Circle avatar = new Circle(45);
        avatar.getStyleClass().add("avatar-large");
        Circle statusDot = new Circle(8);
        statusDot.getStyleClass().add("status-online-large");
        StackPane.setAlignment(statusDot, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(statusDot, new Insets(0, 10, 5, 0));
        avatarPane.getChildren().addAll(avatar, statusDot);

        Label nameLabel = new Label("Sarah Chen");
        nameLabel.getStyleClass().add("profile-name");

        Label statusLabel = new Label("Active now");
        statusLabel.getStyleClass().add("profile-status");

        HBox badges = new HBox(10);
        badges.setAlignment(Pos.CENTER);
        Label internetBadge = new Label("Internet");
        internetBadge.setGraphic(createIcon(Feather.WIFI, 12, "#00d26a"));
        internetBadge.getStyleClass().add("badge-internet");
        Label adminBadge = new Label("Admin");
        adminBadge.getStyleClass().add("badge-admin");
        badges.getChildren().addAll(internetBadge, adminBadge);

        // AI Section
        VBox aiSection = new VBox(10);
        aiSection.getStyleClass().add("ai-section");

        Label aiTitle = new Label("AI Assistant");
        aiTitle.getStyleClass().add("ai-title");

        VBox aiButtons = new VBox(8);
        aiButtons.getChildren().addAll(
                createAiButton("Quick Summary", Feather.FILE_TEXT),
                createAiButton("Translate Messages", Feather.GLOBE),
                createAiButton("Voice to Text", Feather.MIC),
                createAiButton("Smart Replies", Feather.ZAP),
                createAiButton("Key Topics", Feather.TAG)
        );
        aiSection.getChildren().addAll(aiTitle, aiButtons);

        rightPanel.getChildren().addAll(avatarPane, nameLabel, statusLabel, badges, aiSection);
        return rightPanel;
    }

    private Button createAiButton(String text, Feather icon) {
        Button btn = new Button(text);
        btn.setGraphic(createIcon(icon, 14, "#888888"));
        btn.getStyleClass().add("ai-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        return btn;
    }

    private FontIcon createIcon(Feather icon, int size, String color) {
        FontIcon fontIcon = new FontIcon(icon);
        fontIcon.setIconSize(size);
        fontIcon.setIconColor(javafx.scene.paint.Color.web(color));
        return fontIcon;
    }

    public static void main(String[] args) {
        launch(args);
    }
}