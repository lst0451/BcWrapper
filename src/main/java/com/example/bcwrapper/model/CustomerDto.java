package com.example.bcwrapper.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CustomerDto {
    @JsonProperty("number")
    private String number;

    @JsonProperty("displayName")
    private String displayName;

    @JsonProperty("type")
    private String type; // "Company" or "Person"

    @JsonProperty("addressLine1")
    private String addressLine1;

    @JsonProperty("city")
    private String city;

    // Add other fields as needed
}
