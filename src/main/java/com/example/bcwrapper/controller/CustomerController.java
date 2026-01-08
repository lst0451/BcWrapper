package com.example.bcwrapper.controller;

import com.example.bcwrapper.model.CustomerDto;
import com.example.bcwrapper.service.BcService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api")
public class CustomerController {

    private final BcService bcService;

    public CustomerController(BcService bcService) {
        this.bcService = bcService;
    }

    @PostMapping("/customer")
    public ResponseEntity<String> createCustomer(@RequestBody CustomerDto customerDto) {
        try {
            String result = bcService.createCustomer(customerDto);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error creating customer: " + e.getMessage());
        }
    }

    private static final Logger log = LoggerFactory.getLogger(BcService.class);

    @GetMapping("/customers")
    public ResponseEntity<String> getCustomers() {
        log.info("Received request for getCustomers");
        try {
            String result = bcService.getCustomers();
            log.info("Successfully retrieved customers: {}", result.substring(0, Math.min(result.length(), 100)) + "...");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error getting customers", e);
            return ResponseEntity.internalServerError().body("Error getting customers: " + e.getMessage());
        }
    }

    @GetMapping("/customer/{id}")
    public ResponseEntity<String> getCustomer(@PathVariable String id) {
        try {
            String result = bcService.getCustomer(id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error getting customer: " + e.getMessage());
        }
    }
}
