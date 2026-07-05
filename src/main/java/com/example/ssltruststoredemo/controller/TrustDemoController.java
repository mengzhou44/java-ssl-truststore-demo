package com.example.ssltruststoredemo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@RestController
public class TrustDemoController {

    private static final URI TARGET = URI.create("https://self-signed.badssl.com/");

    @GetMapping("/check")
    public String check() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(TARGET).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return "Status: " + response.statusCode() + "\n" + response.body();
    }
}
