package com.shopease.utils;

import com.shopease.exceptions.OutOfStockException;
import com.shopease.models.Product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CartManager {
    // Single instance (Singleton pattern)
    private static CartManager instance;

    // LinkedHashMap keeps insertion order
    private Map<Product, Integer> cartItems = new LinkedHashMap<>();

    private CartManager() {}

    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    // Add product to cart
    public synchronized void addItem(Product product, int quantity) throws OutOfStockException {
        if (product.getStock() < quantity) {
            throw new OutOfStockException(product.getName());
        }
        if (cartItems.containsKey(product)) {
            int current = cartItems.get(product);
            if (product.getStock() < current + quantity) {
                throw new OutOfStockException(product.getName());
            }
            cartItems.put(product, current + quantity);
        } else {
            cartItems.put(product, quantity);
        }
    }

    // Remove product from cart
    public synchronized void removeItem(Product product) {
        cartItems.remove(product);
    }

    // Update quantity
    public synchronized void updateQuantity(Product product, int quantity) throws OutOfStockException {
        if (quantity <= 0) {
            removeItem(product);
            return;
        }
        if (product.getStock() < quantity) {
            throw new OutOfStockException(product.getName());
        }
        cartItems.put(product, quantity);
    }

    // Get all cart items
    public Map<Product, Integer> getCartItems() {
        return cartItems;
    }

    // Get total price
    public double getTotal() {
        double total = 0;
        for (Map.Entry<Product, Integer> entry : cartItems.entrySet()) {
            total += entry.getKey().getPrice() * entry.getValue();
        }
        return total;
    }

    // Get total item count
    public int getItemCount() {
        int count = 0;
        for (int qty : cartItems.values()) {
            count += qty;
        }
        return count;
    }

    // Clear cart after order
    public void clearCart() {
        cartItems.clear();
    }

    // Check if cart is empty
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    // Get items as list for order processing
    public List<Product> getProductList() {
        return new ArrayList<>(cartItems.keySet());
    }
}