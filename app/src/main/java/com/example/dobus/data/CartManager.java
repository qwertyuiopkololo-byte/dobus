package com.example.dobus.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.dobus.model.CartItem;
import com.example.dobus.model.Product;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CartManager {
    private static final String PREFS = "dobus_cart";
    private static final String KEY_ITEMS = "items";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private final ProductRepository productRepository;

    public CartManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        productRepository = new ProductRepository();
    }

    public List<CartItem> getItems() {
        String json = prefs.getString(KEY_ITEMS, "[]");
        Type type = new TypeToken<ArrayList<StoredCartItem>>() {}.getType();
        List<StoredCartItem> stored = gson.fromJson(json, type);
        List<CartItem> result = new ArrayList<>();
        if (stored == null) return result;
        for (StoredCartItem item : stored) {
            Product product = productRepository.getById(item.productId);
            if (product != null) {
                result.add(new CartItem(product, item.quantity));
            }
        }
        return result;
    }

    public void addProduct(Product product) {
        List<StoredCartItem> stored = getStoredItems();
        for (StoredCartItem item : stored) {
            if (item.productId.equals(product.getId())) {
                item.quantity++;
                saveStoredItems(stored);
                return;
            }
        }
        stored.add(new StoredCartItem(product.getId(), 1));
        saveStoredItems(stored);
    }

    public void updateQuantity(String productId, int quantity) {
        List<StoredCartItem> stored = getStoredItems();
        Iterator<StoredCartItem> it = stored.iterator();
        while (it.hasNext()) {
            StoredCartItem item = it.next();
            if (item.productId.equals(productId)) {
                if (quantity <= 0) {
                    it.remove();
                } else {
                    item.quantity = quantity;
                }
                break;
            }
        }
        saveStoredItems(stored);
    }

    public void removeProduct(String productId) {
        updateQuantity(productId, 0);
    }

    public void clear() {
        prefs.edit().remove(KEY_ITEMS).apply();
    }

    public double getTotal() {
        double total = 0;
        for (CartItem item : getItems()) {
            total += item.getTotal();
        }
        return total;
    }

    public int getItemCount() {
        int count = 0;
        for (CartItem item : getItems()) {
            count += item.getQuantity();
        }
        return count;
    }

    private List<StoredCartItem> getStoredItems() {
        String json = prefs.getString(KEY_ITEMS, "[]");
        Type type = new TypeToken<ArrayList<StoredCartItem>>() {}.getType();
        List<StoredCartItem> stored = gson.fromJson(json, type);
        return stored != null ? stored : new ArrayList<>();
    }

    private void saveStoredItems(List<StoredCartItem> items) {
        prefs.edit().putString(KEY_ITEMS, gson.toJson(items)).apply();
    }

    private static class StoredCartItem {
        String productId;
        int quantity;

        StoredCartItem(String productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
}
