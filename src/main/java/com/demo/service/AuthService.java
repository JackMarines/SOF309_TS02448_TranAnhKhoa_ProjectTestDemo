package com.demo.service;

import com.demo.model.User;
import com.demo.repository.DataStore;

import java.util.Optional;
import java.util.regex.Pattern;

public class AuthService {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_]{4,20}$");

    private final DataStore dataStore;

    public AuthService() {
        this(DataStore.getInstance());
    }

    public AuthService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public User login(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            throw new IllegalArgumentException("Ten dang nhap va mat khau khong duoc de trong");
        }
        Optional<User> opt = dataStore.findUserByUsername(username);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Tai khoan khong ton tai");
        }
        User user = opt.get();
        if (!user.isActive()) {
            throw new IllegalStateException("Tai khoan da bi khoa");
        }
        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Mat khau khong chinh xac");
        }
        return user;
    }

    public User register(String username, String email, String password, String confirmPassword) {
        if (isBlank(username) || !USERNAME_PATTERN.matcher(username.trim()).matches()) {
            throw new IllegalArgumentException("Username phai tu 4-20 ky tu (chi gom chu, so, dau _)");
        }
        if (isBlank(email) || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Email khong dung dinh dang");
        }
        if (!isValidPassword(password)) {
            throw new IllegalArgumentException("Mat khau phai tu 6-20 ky tu, chua it nhat 1 chu hoa va 1 chu so");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Xac nhan mat khau khong khop");
        }
        if (dataStore.findUserByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username da ton tai");
        }
        boolean emailExists = dataStore.getUsers().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email.trim()));
        if (emailExists) {
            throw new IllegalArgumentException("Email da duoc su dung");
        }

        User newUser = new User(0, username.trim(), password, email.trim(), "USER", true);
        return dataStore.addUser(newUser);
    }

    public boolean isValidPassword(String password) {
        if (password == null || password.length() < 6 || password.length() > 20) {
            return false;
        }
        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        return hasUpper && hasDigit;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
