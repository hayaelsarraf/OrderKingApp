package customerdesktop.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import customerdesktop.model.Customer;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class ApiService {

    private static final String BASE_URL =
            "http://localhost:8080/customers";

    private final HttpClient client =
            HttpClient.newHttpClient();

    private final Gson gson = new Gson();

    public List<Customer> getCustomers()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request,
                        HttpResponse.BodyHandlers.ofString());

        Type listType =
                new TypeToken<List<Customer>>() {}.getType();

        return gson.fromJson(response.body(), listType);
    }

    public void addCustomer(Customer customer)
            throws IOException, InterruptedException {

        String json = gson.toJson(customer);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        client.send(request,
                HttpResponse.BodyHandlers.ofString());
    }

    public void deleteCustomer(Long id)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .DELETE()
                .build();

        client.send(request,
                HttpResponse.BodyHandlers.ofString());
    }
    public void updateCustomer(Long id, Customer customer)
            throws IOException, InterruptedException {

        String json = gson.toJson(customer);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + id))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        client.send(request,
                HttpResponse.BodyHandlers.ofString());
    }
}