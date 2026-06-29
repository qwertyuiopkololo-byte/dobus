package com.example.dobus.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.dobus.model.UserAccount;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SessionManager {
    private static final String PREFS = "dobus_session";
    private static final String KEY_CITY = "city";
    private static final String KEY_CITY_SET = "city_set";
    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_CURRENT_EMAIL = "current_email";
    private static final String KEY_USERS = "users";
    private static final String KEY_SORT = "sort_order";

    public static final String SORT_PRICE_ASC = "price_asc";
    public static final String SORT_PRICE_DESC = "price_desc";
    public static final String SORT_NAME_ASC = "name_asc";
    public static final String SORT_NAME_DESC = "name_desc";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public boolean isCitySet() {
        return prefs.getBoolean(KEY_CITY_SET, false);
    }

    public String getCity() {
        return prefs.getString(KEY_CITY, "г. Энгельс");
    }

    public void setCity(String city) {
        prefs.edit().putString(KEY_CITY, city).putBoolean(KEY_CITY_SET, true).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public String getCurrentEmail() {
        return prefs.getString(KEY_CURRENT_EMAIL, "");
    }

    public UserAccount getCurrentUser() {
        String email = getCurrentEmail();
        if (email.isEmpty()) return null;
        for (UserAccount user : getUsers()) {
            if (user.getEmail().equalsIgnoreCase(email)) return user;
        }
        return null;
    }

    public void login(String email, String password) {
        for (UserAccount user : getUsers()) {
            if (user.getEmail().equalsIgnoreCase(email) && user.getPassword().equals(password)) {
                prefs.edit().putBoolean(KEY_LOGGED_IN, true).putString(KEY_CURRENT_EMAIL, email).apply();
                return;
            }
        }
        throw new IllegalArgumentException("Неверный email или пароль");
    }

    public void logout() {
        prefs.edit().putBoolean(KEY_LOGGED_IN, false).remove(KEY_CURRENT_EMAIL).apply();
    }

    public void register(UserAccount account) {
        List<UserAccount> users = getUsers();
        for (UserAccount user : users) {
            if (user.getEmail().equalsIgnoreCase(account.getEmail())) {
                throw new IllegalArgumentException("Пользователь с таким email уже зарегистрирован");
            }
        }
        users.add(account);
        saveUsers(users);
        prefs.edit().putBoolean(KEY_LOGGED_IN, true).putString(KEY_CURRENT_EMAIL, account.getEmail()).apply();
    }

    private List<UserAccount> getUsers() {
        String json = prefs.getString(KEY_USERS, "[]");
        Type type = new TypeToken<ArrayList<UserAccount>>() {}.getType();
        List<UserAccount> users = gson.fromJson(json, type);
        return users != null ? users : new ArrayList<>();
    }

    private void saveUsers(List<UserAccount> users) {
        prefs.edit().putString(KEY_USERS, gson.toJson(users)).apply();
    }

    public String getSortOrder() {
        return prefs.getString(KEY_SORT, SORT_PRICE_ASC);
    }

    public void setSortOrder(String sort) {
        prefs.edit().putString(KEY_SORT, sort).apply();
    }
}
