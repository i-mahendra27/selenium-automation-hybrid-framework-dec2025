package com.mahendra.projects.fakestore.models;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Product(Integer id, String title, Double price, String description, String image, String category) {

    public Product withId(int newId) {
        return new Product(newId, title, price, description, image, category);
    }
}
