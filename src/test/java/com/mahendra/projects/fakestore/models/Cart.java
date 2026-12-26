package com.mahendra.projects.fakestore.models;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Cart(Integer id, Integer userId, String date, List<Item> products) {

    public record Item(int productId, int quantity) {
    }

    public Cart withId(int newId) {
        return new Cart(newId, userId, date, products);
    }
}
