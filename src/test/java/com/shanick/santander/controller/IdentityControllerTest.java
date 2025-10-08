package com.shanick.santander.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class IdentityControllerTest {
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void shouldCreateIdentityWithData(){
        Map<String, String> createRequest = Map.of(
                "employeeId","EMP001",
                "firstName", "Shanick",
                "lastName", "Cuello",
                "email", "shanick@santander.es",
                "department", "IT"
        );
        
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/api/v1/identities",
                createRequest,
                Map.class
        );
        
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().get("id")).isNotNull();
        assertThat(response.getBody().get("employeeId")).isEqualTo("EMP001");
        assertThat(response.getBody().get("status")).isEqualTo("ACTIVE");
    } 
    
}
