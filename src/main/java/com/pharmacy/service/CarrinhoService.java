package com.pharmacy.service;

import com.pharmacy.model.CartItem;
import com.pharmacy.model.Product;
import com.vaadin.flow.server.VaadinSession;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CarrinhoService {
    private static final String SESSION_KEY = "PHARMACY_CART";

    private CarrinhoService() {}

    @SuppressWarnings("unchecked")
    public static Map<Integer, CartItem> getItems() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) return new LinkedHashMap<>();
        Map<Integer, CartItem> items =
                (Map<Integer, CartItem>) session.getAttribute(SESSION_KEY);
        if (items == null) {
            items = new LinkedHashMap<>();
            session.setAttribute(SESSION_KEY, items);
        }
        return items;
    }

    public static void add(Product product) {
        if (product == null || product.getId() == null) return;
        Map<Integer, CartItem> items = getItems();
        CartItem item = items.get(product.getId());
        if (item == null) items.put(product.getId(), new CartItem(product, 1));
        else if (item.getQuantity() < product.getStock()) item.setQuantity(item.getQuantity() + 1);
    }

    public static void remove(Integer productId) { getItems().remove(productId); }
    public static void clear() { getItems().clear(); }
}
