package com.example.bcwrapper.service;

import com.example.bcwrapper.config.BcConfig;
import com.example.bcwrapper.model.CustomerDto;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;
import java.util.Base64;

// Imports cleaned up
import java.net.HttpURLConnection;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.net.URL;

@Service
public class BcService {

    private final RestClient restClient;
    private final BcConfig bcConfig;
    private final String basicAuthHeader;

    public BcService(BcConfig bcConfig, RestClient.Builder restClientBuilder) {
        this.bcConfig = bcConfig;

        System.out.println("Initializing BcService with Base URL: " + bcConfig.getBaseUrl());
        System.out.println("Company ID: " + bcConfig.getCompanyId());
        System.out.println("Username: " + bcConfig.getAuth().getUsername());

        this.basicAuthHeader = "Basic " + Base64.getEncoder().encodeToString(
                (bcConfig.getAuth().getUsername() + ":" + bcConfig.getAuth().getPassword()).getBytes());

        this.restClient = restClientBuilder
                .baseUrl(bcConfig.getBaseUrl())
                .defaultHeader("Authorization", this.basicAuthHeader)
                .build();
    }

    public String createCustomer(CustomerDto customer) {
        return restClient.post()
                .uri(getCompanyPath() + "/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .body(customer)
                .retrieve()
                .body(String.class);
    }

    public String getCustomers() {
        System.out.println("DEBUG: Starting getCustomers request using HttpURLConnection...");
        HttpURLConnection con = null;
        try {
            // Tuning URL to reduce payload size and avoid huge responses hanging
            String fullUrl = bcConfig.getBaseUrl() + getCompanyPath() + "/customers?$top=5&$select=id,displayName";
            System.out.println("DEBUG: Request URL: " + fullUrl);

            URL url = new URL(fullUrl);
            con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("Authorization", basicAuthHeader);
            con.setRequestProperty("Accept", "application/json");
            con.setRequestProperty("Connection", "close"); // CRITICAL: Stop hanging
            con.setConnectTimeout(5000);
            con.setReadTimeout(10000); // 10s timeout, fail fast

            int status = con.getResponseCode();
            System.out.println("DEBUG: Response Code: " + status);

            java.io.InputStream is = (status >= 200 && status < 300) ? con.getInputStream() : con.getErrorStream();
            if (is == null) {
                is = con.getInputStream();
            }

            try (BufferedReader in = new BufferedReader(new InputStreamReader(is))) {
                StringBuilder content = new StringBuilder();
                char[] buffer = new char[1024];
                int charsRead;
                int totalRead = 0;
                while ((charsRead = in.read(buffer)) != -1) {
                    content.append(buffer, 0, charsRead);
                    totalRead += charsRead;
                    System.out.println("DEBUG: Read chunk " + charsRead + " chars. Total: " + totalRead);
                }
                String responseBody = content.toString();

                if (status >= 200 && status < 300) {
                    return responseBody;
                } else {
                    throw new RuntimeException("Failed to get customers: " + status + " " + responseBody);
                }
            }

        } catch (Exception e) {
            System.out.println("DEBUG: Exception in getCustomers: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e);
        } finally {
            if (con != null) {
                try {
                    con.disconnect();
                } catch (Exception ex) {
                }
            }
        }
    }

    public String getCustomer(String customerId) {
        return restClient.get()
                .uri(getCompanyPath() + "/customers(" + customerId + ")")
                .retrieve()
                .body(String.class);
    }

    private String getCompanyPath() {
        if (bcConfig.getCompanyId() != null && !bcConfig.getCompanyId().isEmpty()) {
            return "/companies(" + bcConfig.getCompanyId() + ")";
        }
        return "/companies"; // This might fail if multiple companies exist and no default is set, but keeping logic consistent
    }
}
