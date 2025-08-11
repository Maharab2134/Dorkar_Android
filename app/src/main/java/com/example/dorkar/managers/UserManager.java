package com.example.dorkar.managers;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.dorkar.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

public class UserManager {
    private static final String PREF_NAME = "user_prefs";
    private static final String KEY_USER = "current_user";
    private static UserManager instance;
    private final SharedPreferences preferences;
    private final FirebaseFirestore db;
    private User currentUser;

    private UserManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized UserManager getInstance(Context context) {
        if (instance == null) {
            instance = new UserManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveUser(User user) {
        currentUser = user;
        preferences.edit()
                .putString(KEY_USER, new Gson().toJson(user))
                .apply();
    }

    public User getCurrentUser() {
        if (currentUser == null) {
            String userJson = preferences.getString(KEY_USER, null);
            if (userJson != null) {
                currentUser = new Gson().fromJson(userJson, User.class);
            }
        }
        return currentUser;
    }

    public void clearUser() {
        currentUser = null;
        preferences.edit().clear().apply();
    }

    public boolean isProvider() {
        User user = getCurrentUser();
        return user != null && user.isProvider();
    }

    public boolean isCustomer() {
        User user = getCurrentUser();
        return user != null && user.isCustomer();
    }

    public void updateProviderAvailability(boolean isAvailable, OnCompleteListener listener) {
        if (!isProvider()) {
            listener.onError("User is not a service provider");
            return;
        }

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.collection("users").document(userId)
                .update("available", isAvailable)
                .addOnSuccessListener(aVoid -> {
                    if (currentUser != null) {
                        currentUser.setAvailable(isAvailable);
                        saveUser(currentUser);
                    }
                    listener.onSuccess();
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void updateProviderRating(double rating, OnCompleteListener listener) {
        if (!isProvider()) {
            listener.onError("User is not a service provider");
            return;
        }

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.collection("users").document(userId)
                .update(
                    "rating", rating,
                    "totalRatings", getCurrentUser().getTotalRatings() + 1
                )
                .addOnSuccessListener(aVoid -> {
                    if (currentUser != null) {
                        currentUser.setRating(rating);
                        currentUser.setTotalRatings(currentUser.getTotalRatings() + 1);
                        saveUser(currentUser);
                    }
                    listener.onSuccess();
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public interface OnCompleteListener {
        void onSuccess();
        void onError(String error);
    }
} 