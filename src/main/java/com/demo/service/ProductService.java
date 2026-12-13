package com.demo.service;

import com.demo.model.Product;
import com.demo.repository.DataStore;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProductService {
    private final DataStore dataStore;

    public ProductService() {
        this(DataStore.getInstance());
    }

    public ProductService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<Product> findAll() {
        return List.copyOf(dataStore.getProducts());
    }

    public List<Product> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String lower = keyword.trim().toLowerCase();
        return dataStore.getProducts().stream()
                .filter(p -> p.getCode().toLowerCase().contains(lower)
                        || p.getName().toLowerCase().contains(lower)
                        || p.getCategory().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public Optional<Product> findById(int id) {
        return dataStore.findProductById(id);
    }

    public Product create(String code, String name, double price, int quantity, String category) {
        validateProductInput(code, name, price, quantity, category);
        if (dataStore.findProductByCode(code).isPresent()) {
            throw new IllegalArgumentException("Ma san pham da ton tai: " + code.trim());
        }
        Product product = new Product(0, code.trim().toUpperCase(), name.trim(), price, quantity, category.trim());
        return dataStore.addProduct(product);
    }

    public Product update(int id, String code, String name, double price, int quantity, String category) {
        validateProductInput(code, name, price, quantity, category);
        Product existing = dataStore.findProductById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay san pham co ID: " + id));

        Optional<Product> duplicate = dataStore.findProductByCode(code);
        if (duplicate.isPresent() && duplicate.get().getId() != id) {
            throw new IllegalArgumentException("Ma san pham da ton tai: " + code.trim());
        }

        existing.setCode(code.trim().toUpperCase());
        existing.setName(name.trim());
        existing.setPrice(price);
        existing.setQuantity(quantity);
        existing.setCategory(category.trim());
        return existing;
    }

    public boolean delete(int id) {
        return dataStore.deleteProductById(id);
    }

    private void validateProductInput(String code, String name, double price, int quantity, String category) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Ma san pham khong duoc de trong");
        }
        if (name == null || name.trim().length() < 3 || name.trim().length() > 100) {
            throw new IllegalArgumentException("Ten san pham phai tu 3-100 ky tu");
        }
        if (price <= 0 || price > 1_000_000_000) {
            throw new IllegalArgumentException("Gia san pham phai lon hon 0 va <= 1 ty");
        }
        if (quantity < 0 || quantity > 10_000) {
            throw new IllegalArgumentException("So luong phai tu 0 den 10000");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Danh muc khong duoc de trong");
        }
    }
}
