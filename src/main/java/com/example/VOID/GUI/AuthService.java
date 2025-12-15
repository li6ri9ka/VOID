package com.example.VOID.GUI;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

public class AuthService {

    private static AuthService instance;
    private static final String USERS_FILE = "users.dat";
    private Map<String, String> users; // username -> hashed password
    private String currentUser;

    private AuthService() {
        users = new HashMap<>();
        loadUsers();
    }

    public static AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public boolean register(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        if (password == null || password.length() < 4) {
            return false;
        }
        if (users.containsKey(username.toLowerCase())) {
            return false; // User already exists
        }

        users.put(username.toLowerCase(), hashPassword(password));
        saveUsers();
        return true;
    }

    public boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }

        String hashedPassword = users.get(username.toLowerCase());
        if (hashedPassword == null) {
            return false; // User not found
        }

        if (hashedPassword.equals(hashPassword(password))) {
            currentUser = username;
            return true;
        }
        return false;
    }

    public void logout() {
        currentUser = null;
    }

    public String getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean userExists(String username) {
        return users.containsKey(username.toLowerCase());
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    @SuppressWarnings("unchecked")
    private void loadUsers() {
        Path path = Paths.get(USERS_FILE);
        if (Files.exists(path)) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
                users = (Map<String, String>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                users = new HashMap<>();
            }
        }
    }

    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
