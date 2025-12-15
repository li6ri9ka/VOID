package com.example.VOID.GUI;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.feather.Feather;

public class AuthView {

    private Stage stage;
    private VBox container;
    private boolean isLoginMode = true;

    public AuthView(Stage stage) {
        this.stage = stage;
    }

    public Scene createScene() {
        container = new VBox(20);
        container.getStyleClass().add("auth-container");
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(40));

        updateView();

        Scene scene = new Scene(container, 400, 500);
        scene.getStylesheets().add(getClass().getResource("/styles/dark-theme.css").toExternalForm());
        return scene;
    }

    private void updateView() {
        container.getChildren().clear();

        // Logo
        Label logo = new Label("VOID");
        logo.getStyleClass().add("auth-logo");

        // Title
        Label title = new Label(isLoginMode ? "Welcome back" : "Create account");
        title.getStyleClass().add("auth-title");

        // Subtitle
        Label subtitle = new Label(isLoginMode ? "Sign in to continue" : "Sign up to get started");
        subtitle.getStyleClass().add("auth-subtitle");

        // Form
        VBox form = new VBox(15);
        form.setAlignment(Pos.CENTER);
        form.setMaxWidth(300);

        // Login field
        VBox loginBox = createInputField("Username", Feather.USER, false);
        TextField loginField = (TextField) loginBox.lookup(".auth-input");

        // Password field
        VBox passwordBox = createInputField("Password", Feather.LOCK, true);
        PasswordField passwordField = (PasswordField) passwordBox.lookup(".auth-input");

        form.getChildren().addAll(loginBox, passwordBox);

        // Submit button
        Button submitBtn = new Button(isLoginMode ? "Sign In" : "Sign Up");
        submitBtn.getStyleClass().add("auth-submit-btn");
        submitBtn.setMaxWidth(300);
        submitBtn.setGraphic(createIcon(isLoginMode ? Feather.LOG_IN : Feather.USER_PLUS, 16, "#ffffff"));

        submitBtn.setOnAction(e -> {
            String login = loginField.getText().trim();
            String password = passwordField.getText();

            if (login.isEmpty() || password.isEmpty()) {
                showError("Please fill in all fields");
                return;
            }

            AuthService authService = AuthService.getInstance();

            if (isLoginMode) {
                // Login
                if (authService.login(login, password)) {
                    onAuthSuccess(login);
                } else {
                    showError("Invalid username or password");
                }
            } else {
                // Register
                if (password.length() < 4) {
                    showError("Password must be at least 4 characters");
                    return;
                }
                if (authService.userExists(login)) {
                    showError("Username already taken");
                    return;
                }
                if (authService.register(login, password)) {
                    authService.login(login, password);
                    onAuthSuccess(login);
                } else {
                    showError("Registration failed");
                }
            }
        });

        // Switch mode link
        HBox switchBox = new HBox(5);
        switchBox.setAlignment(Pos.CENTER);
        Label switchText = new Label(isLoginMode ? "Don't have an account?" : "Already have an account?");
        switchText.getStyleClass().add("auth-switch-text");
        Hyperlink switchLink = new Hyperlink(isLoginMode ? "Sign Up" : "Sign In");
        switchLink.getStyleClass().add("auth-switch-link");
        switchLink.setOnAction(e -> {
            isLoginMode = !isLoginMode;
            updateView();
        });
        switchBox.getChildren().addAll(switchText, switchLink);

        container.getChildren().addAll(logo, title, subtitle, form, submitBtn, switchBox);
    }

    private VBox createInputField(String placeholder, Feather icon, boolean isPassword) {
        VBox fieldBox = new VBox(8);
        fieldBox.setMaxWidth(300);

        HBox inputContainer = new HBox(10);
        inputContainer.getStyleClass().add("auth-input-container");
        inputContainer.setAlignment(Pos.CENTER_LEFT);
        inputContainer.setPadding(new Insets(12, 15, 12, 15));

        FontIcon fieldIcon = createIcon(icon, 18, "#888888");

        Control inputField;
        if (isPassword) {
            PasswordField pf = new PasswordField();
            pf.setPromptText(placeholder);
            pf.getStyleClass().add("auth-input");
            inputField = pf;
        } else {
            TextField tf = new TextField();
            tf.setPromptText(placeholder);
            tf.getStyleClass().add("auth-input");
            inputField = tf;
        }
        HBox.setHgrow(inputField, Priority.ALWAYS);

        inputContainer.getChildren().addAll(fieldIcon, inputField);
        fieldBox.getChildren().add(inputContainer);

        return fieldBox;
    }

    private FontIcon createIcon(Feather icon, int size, String color) {
        FontIcon fontIcon = new FontIcon(icon);
        fontIcon.setIconSize(size);
        fontIcon.setIconColor(Color.web(color));
        return fontIcon;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void onAuthSuccess(String username) {
        // Switch to main messenger view
        AppConfig config = AppConfig.load();
        stage.setWidth(config.getWindowWidth());
        stage.setHeight(config.getWindowHeight());
        stage.setMinWidth(config.getMinWidth());
        stage.setMinHeight(config.getMinHeight());
        stage.centerOnScreen();

        VoidMessengerApp app = new VoidMessengerApp();
        app.startWithUser(stage, username);
    }
}
