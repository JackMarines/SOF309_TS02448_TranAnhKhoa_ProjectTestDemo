package com.demo.repository;

import com.demo.model.Product;
import com.demo.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Kho du lieu trong bo nho duoc nap san tu file CSV (khong can Database).
 * Ho tro ham reset() de dua du lieu ve trang thai ban dau khi chay test.
 */
public class DataStore {
    private static final String USERS_CSV = "/data/users.csv";
    private static final String PRODUCTS_CSV = "/data/products.csv";

    private final List<User> users = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();
    private final AtomicInteger userIdSeq = new AtomicInteger(1);
    private final AtomicInteger productIdSeq = new AtomicInteger(1);

    private static final DataStore INSTANCE = new DataStore();

    private DataStore() {
        reset();
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    public synchronized void reset() {
        users.clear();
        products.clear();
        loadUsers();
        loadProducts();
    }

    private void loadUsers() {
        int maxId = 0;
        for (String line : readLines(USERS_CSV)) {
            String[] parts = line.split(",");
            if (parts.length < 6) {
                continue;
            }
            int id = Integer.parseInt(parts[0].trim());
            User user = new User(
                    id,
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim(),
                    parts[4].trim(),
                    Boolean.parseBoolean(parts[5].trim())
            );
            users.add(user);
            if (id > maxId) {
                maxId = id;
            }
        }
        userIdSeq.set(maxId + 1);
    }

    private void loadProducts() {
        int maxId = 0;
        for (String line : readLines(PRODUCTS_CSV)) {
            String[] parts = line.split(",");
            if (parts.length < 6) {
                continue;
            }
            int id = Integer.parseInt(parts[0].trim());
            Product product = new Product(
                    id,
                    parts[1].trim(),
                    parts[2].trim(),
                    Double.parseDouble(parts[3].trim()),
                    Integer.parseInt(parts[4].trim()),
                    parts[5].trim()
            );
            products.add(product);
            if (id > maxId) {
                maxId = id;
            }
        }
        productIdSeq.set(maxId + 1);
    }

    private List<String> readLines(String resourcePath) {
        List<String> lines = new ArrayList<>();
        try (InputStream is = DataStore.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalStateException("Khong tim thay file du lieu: " + resourcePath);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                        lines.add(trimmed);
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Loi doc file du lieu: " + resourcePath, e);
        }
        return lines;
    }

    public List<User> getUsers() {
        return users;
    }

    public Optional<User> findUserByUsername(String username) {
        if (username == null) {
            return Optional.empty();
        }
        return users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username.trim()))
                .findFirst();
    }

    public synchronized User addUser(User user) {
        user.setId(userIdSeq.getAndIncrement());
        users.add(user);
        return user;
    }

    public List<Product> getProducts() {
        return products;
    }

    public Optional<Product> findProductById(int id) {
        return products.stream().filter(p -> p.getId() == id).findFirst();
    }

    public Optional<Product> findProductByCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return products.stream()
                .filter(p -> p.getCode().equalsIgnoreCase(code.trim()))
                .findFirst();
    }

    public synchronized Product addProduct(Product product) {
        product.setId(productIdSeq.getAndIncrement());
        products.add(product);
        return product;
    }

    public synchronized boolean deleteProductById(int id) {
        return products.removeIf(p -> p.getId() == id);
    }
}
