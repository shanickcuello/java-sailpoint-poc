package com.shanick.santander.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
public class DatabaseConnectionTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldConnectToDatabaseSuccessfully(){
        String query = "SELECT 1";

        Integer result = jdbcTemplate.queryForObject(query, Integer.class);

        int expectedResult = 1;
        assertThat(result).isEqualTo(expectedResult);
    }

}
