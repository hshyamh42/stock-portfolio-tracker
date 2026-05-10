package com.angelbroking.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Service
public class CurrencyConverterService {

    @Value("${currency.converter.api.key}")
    private String apiKey;


    public Double getSGDToInr() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://v6.exchangerate-api.com/v6/" + apiKey + "/latest/SGD"))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            String responseBody = response.body();
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(responseBody);
            double rate = jsonNode.get("conversion_rates").get("INR").asDouble();
            System.out.println("1 SGD to INR: " + rate);
            return rate;
        } else {
            System.err.println("Failed to get exchange rate. HTTP response code: " + response.statusCode());
        }
        return 0D;
    }
}
