package com.example.attendancemanagementsystem.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.attendancemanagementsystem.models.User;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class LocalUserManager {
    private static final String PREF_NAME = "LocalUserPrefs";
    private static final String KEY_USERS_MAP = "local_users_map";

    private final SharedPreferences pref;
    private final Gson gson;

    public static class LocalAccount {
        private User user;
        private String password;

        public LocalAccount() {}

        public LocalAccount(User user, String password) {
            this.user = user;
            this.password = password;
        }

        public User getUser() { return user; }
        public void setUser(User user) { this.user = user; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public LocalUserManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public static boolean isValidGmail(String email) {
        if (email == null) return false;
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
        return cleanEmail.endsWith("@gmail.com") && cleanEmail.length() > 10;
    }

    private Map<String, LocalAccount> getUsersMap() {
        String json = pref.getString(KEY_USERS_MAP, null);
        if (json == null || json.isEmpty()) {
            return new HashMap<>();
        }
        try {
            Type type = new TypeToken<HashMap<String, LocalAccount>>() {}.getType();
            Map<String, LocalAccount> map = gson.fromJson(json, type);
            return map != null ? map : new HashMap<>();
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    private void saveUsersMap(Map<String, LocalAccount> map) {
        String json = gson.toJson(map);
        pref.edit().putString(KEY_USERS_MAP, json).apply();
    }

    public boolean registerUser(String name, String email, String password, String role) {
        if (!isValidGmail(email)) {
            return false;
        }
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
        Map<String, LocalAccount> users = getUsersMap();

        String userId = UUID.randomUUID().toString();
        User user = new User(userId, name.trim(), cleanEmail, role);
        LocalAccount account = new LocalAccount(user, password);

        users.put(cleanEmail, account);
        saveUsersMap(users);
        return true;
    }

    public User authenticate(String email, String password) {
        if (!isValidGmail(email)) {
            return null;
        }
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
        Map<String, LocalAccount> users = getUsersMap();

        if (users.containsKey(cleanEmail)) {
            LocalAccount account = users.get(cleanEmail);
            if (account != null && account.getPassword() != null && account.getPassword().equals(password)) {
                return account.getUser();
            } else {
                return null; // Incorrect password
            }
        }

        // Auto-create local account for any new valid Gmail address
        String name = deriveNameFromEmail(cleanEmail);
        String role = deriveRoleFromEmail(cleanEmail);
        String userId = UUID.randomUUID().toString();
        User user = new User(userId, name, cleanEmail, role);

        LocalAccount account = new LocalAccount(user, password);
        users.put(cleanEmail, account);
        saveUsersMap(users);

        return user;
    }

    public boolean isEmailRegistered(String email) {
        if (email == null) return false;
        Map<String, LocalAccount> users = getUsersMap();
        return users.containsKey(email.trim().toLowerCase(Locale.ROOT));
    }

    public static String deriveNameFromEmail(String email) {
        String prefix = email.split("@")[0];
        String[] parts = prefix.split("[._\\-]");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(Character.toUpperCase(part.charAt(0)));
                if (part.length() > 1) {
                    sb.append(part.substring(1).toLowerCase(Locale.ROOT));
                }
            }
        }
        return sb.length() > 0 ? sb.toString() : "User";
    }

    public static String deriveRoleFromEmail(String email) {
        String lower = email.toLowerCase(Locale.ROOT);
        if (lower.contains("admin")) {
            return "ADMIN";
        } else if (lower.contains("teacher")) {
            return "TEACHER";
        } else {
            return "STUDENT";
        }
    }
}
