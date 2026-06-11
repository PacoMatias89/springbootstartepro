package com.starterpro.product;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starterpro.auth.dto.RegisterRequest;
import com.starterpro.auth.dto.TokenResponse;
import com.starterpro.product.dto.ProductRequest;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerIT {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired JdbcTemplate jdbcTemplate;

    private String userToken;
    private String adminToken;

    @BeforeEach
    void setup() throws Exception {
        jdbcTemplate.execute("DELETE FROM products");
        jdbcTemplate.execute("DELETE FROM refresh_tokens");
        jdbcTemplate.execute("DELETE FROM users");

        userToken = registerAndGetToken("produser@example.com", "P@ssw0rd1!");
        adminToken = promoteToAdminAndGetToken("prodadmin@example.com", "P@ssw0rd1!");
    }

    @Test
    void adminCanCreateProduct() throws Exception {
        ProductRequest req = new ProductRequest("Widget", "A great widget", new BigDecimal("19.99"));
        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Widget"));
    }

    @Test
    void userCannotCreateProduct() throws Exception {
        ProductRequest req = new ProductRequest("Forbidden Widget", null, new BigDecimal("9.99"));
        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    void listProductsRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void crudFlowForAdmin() throws Exception {
        // Create
        ProductRequest create = new ProductRequest("Gadget", "Cool gadget", new BigDecimal("49.99"));
        MvcResult createResult = mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andReturn();

        Long id = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("id").asLong();

        // Read
        mockMvc.perform(get("/api/products/" + id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gadget"));

        // List
        mockMvc.perform(get("/api/products")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        // Update
        ProductRequest update = new ProductRequest("Gadget v2", "Updated", new BigDecimal("59.99"));
        mockMvc.perform(put("/api/products/" + id)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Gadget v2"));

        // Delete
        mockMvc.perform(delete("/api/products/" + id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        // Verify 404
        mockMvc.perform(get("/api/products/" + id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void createProductWithInvalidPriceReturns400() throws Exception {
        ProductRequest bad = new ProductRequest("Bad", null, new BigDecimal("-1.00"));
        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest());
    }

    // --- helpers ---

    private String registerAndGetToken(String email, String password) throws Exception {
        RegisterRequest reg = new RegisterRequest(email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), TokenResponse.class).accessToken();
    }

    private String promoteToAdminAndGetToken(String email, String password) throws Exception {
        registerAndGetToken(email, password);
        // Promote to ADMIN via direct DB update for test setup
        jdbcTemplate.update(
                "UPDATE users SET role = 'ADMIN'::user_role WHERE email = ?", email);
        // Login again to get token with ADMIN role
        RegisterRequest login = new RegisterRequest(email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), TokenResponse.class).accessToken();
    }
}
