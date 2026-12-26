package com.mahendra.projects.fakestore.clients;

import io.restassured.response.Response;

import static com.mahendra.projects.fakestore.clients.ApiRequests.sensitiveRequest;

public class AuthClient {

    private static final String PATH = "/auth/login";

    public Response login(Object body) {
        return sensitiveRequest().body(body).post(PATH);
    }

    public Response loginWithGet() {
        return sensitiveRequest().get(PATH);
    }
}
