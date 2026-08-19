package ch.vinos3.backend.cart.guest;

import java.util.ArrayList;
import java.util.List;

public class GuestCart {

    private String token;
    private List<GuestCartItem> items = new ArrayList<>();

    public GuestCart(String token, List<GuestCartItem> items) {
        this.token = token;
        this.items = items;
    }


    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public List<GuestCartItem> getItems() {
        return items;
    }

    public void setItems(List<GuestCartItem> items) {
        this.items = items;
    }
}
