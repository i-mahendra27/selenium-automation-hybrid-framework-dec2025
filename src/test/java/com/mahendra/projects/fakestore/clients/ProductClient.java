package com.mahendra.projects.fakestore.clients;

import io.restassured.response.Response;

import java.util.Map;

import static com.mahendra.projects.fakestore.clients.ApiRequests.request;

public class ProductClient {

    private static final String PATH = "/products";
    private static final String PATH_WITH_ID = PATH + "/{id}";

    public Response getAll() {
        return getAll(Map.of());
    }

    public Response getAll(Map<String, ?> queryParams) {
        return request().queryParams(queryParams).get(PATH);
    }

    public Response getById(Object id) {
        return request().get(PATH_WITH_ID, id);
    }

    public Response getCategories() {
        return request().get(PATH + "/categories");
    }

    public Response getByCategory(String category) {
        return request().get(PATH + "/category/{category}", category);
    }

    public Response create(Object body) {
        return request().body(body).post(PATH);
    }

    public Response replace(Object id, Object body) {
        return request().body(body).put(PATH_WITH_ID, id);
    }

    public Response update(Object id, Object body) {
        return request().body(body).patch(PATH_WITH_ID, id);
    }

    public Response delete(Object id) {
        return request().delete(PATH_WITH_ID, id);
    }

    public Response deleteWithoutId() {
        return request().delete(PATH);
    }
}
