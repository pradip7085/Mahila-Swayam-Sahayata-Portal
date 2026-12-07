package com.mahila.portal;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mahila.portal.dto.auth.LoginRequest;
import com.mahila.portal.dto.auth.RegisterCustomerRequest;
import com.mahila.portal.dto.auth.RegisterShgRequest;
import com.mahila.portal.dto.cart.AddToCartRequest;
import com.mahila.portal.dto.customer.AddressRequest;
import com.mahila.portal.dto.order.CheckoutRequest;
import com.mahila.portal.dto.order.UpdateOrderStatusRequest;
import com.mahila.portal.dto.product.ProductRequest;
import com.mahila.portal.entity.enums.OrderStatus;
import com.mahila.portal.entity.enums.PaymentMethod;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PortalIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void publicEndpoints_returnSeededData_andProtectedEndpointsRequireAuth() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray());

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());

        mockMvc.perform(get("/api/cart"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validationErrors_returnBadRequest() throws Exception {
        RegisterCustomerRequest invalid = new RegisterCustomerRequest();
        invalid.setFullName("A");
        invalid.setEmail("bad-email");
        invalid.setPhone("123");
        invalid.setPassword("short");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void fullEndToEndMarketplaceWorkflow() throws Exception {
        // 1. Login as seeded Admin
        LoginRequest adminLogin = new LoginRequest();
        adminLogin.setEmail("admin@mahilaportal.in");
        adminLogin.setPassword("Password@123");
        String adminToken = loginAndGetToken(adminLogin);

        // 2. Register a new SHG (initially PENDING)
        RegisterShgRequest shgReq = new RegisterShgRequest();
        shgReq.setGroupName("Test Mahila Bachat Gat");
        shgReq.setVillage("Karad");
        shgReq.setTaluka("Karad");
        shgReq.setDistrict("Satara");
        shgReq.setPincode("415110");
        shgReq.setContactPerson("Asha Mane");
        shgReq.setMobileNumber("9811223344");
        shgReq.setEmail("test.shg@mahilaportal.in");
        shgReq.setPassword("Password@123");

        MvcResult shgRegRes = mockMvc.perform(post("/api/shg/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(shgReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.shgVerificationStatus").value("PENDING"))
                .andReturn();
        String shgToken = extractToken(shgRegRes);

        // Fetch SHG ID from profile
        MvcResult shgProfRes = mockMvc.perform(get("/api/shg/profile")
                        .header("Authorization", "Bearer " + shgToken))
                .andExpect(status().isOk())
                .andReturn();
        long shgId = objectMapper.readTree(shgProfRes.getResponse().getContentAsString())
                .get("data").get("id").asLong();

        // 3. Unverified SHG cannot create product (403 Forbidden)
        ProductRequest prodReq = new ProductRequest();
        prodReq.setCategoryId(1L);
        prodReq.setName("Handmade Jute Tote");
        prodReq.setDescription("Strong woven jute shopping bag crafted in Karad.");
        prodReq.setPrice(new BigDecimal("350.00"));
        prodReq.setStockQuantity(15);
        prodReq.setUnit("Piece");

        mockMvc.perform(post("/api/shg/products")
                        .header("Authorization", "Bearer " + shgToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(prodReq)))
                .andExpect(status().isForbidden());

        // 4. Admin approves SHG
        mockMvc.perform(put("/api/admin/shgs/" + shgId + "/approve")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.verificationStatus").value("VERIFIED"));

        // 5. Verified SHG creates product (status PENDING)
        MvcResult prodCreateRes = mockMvc.perform(post("/api/shg/products")
                        .header("Authorization", "Bearer " + shgToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(prodReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.approvalStatus").value("PENDING"))
                .andReturn();
        long productId = objectMapper.readTree(prodCreateRes.getResponse().getContentAsString())
                .get("data").get("id").asLong();

        // 6. Admin approves product
        mockMvc.perform(put("/api/admin/products/" + productId + "/approve")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.approvalStatus").value("APPROVED"));

        // 7. Register new Customer
        RegisterCustomerRequest custReq = new RegisterCustomerRequest();
        custReq.setFullName("Sneha Deshpande");
        custReq.setEmail("sneha.buyer@mahilaportal.in");
        custReq.setPhone("9890112233");
        custReq.setPassword("Password@123");

        MvcResult custRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(custReq)))
                .andExpect(status().isCreated())
                .andReturn();
        String custToken = extractToken(custRes);

        // Customer is blocked from admin routes
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + custToken))
                .andExpect(status().isForbidden());

        // 8. Customer adds product to persistent cart
        AddToCartRequest cartReq = new AddToCartRequest();
        cartReq.setProductId(productId);
        cartReq.setQuantity(2);

        mockMvc.perform(post("/api/cart/items")
                        .header("Authorization", "Bearer " + custToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cartReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems").value(2))
                .andExpect(jsonPath("$.data.subtotal").value(700.00));

        // 9. Customer places COD order
        AddressRequest addr = new AddressRequest();
        addr.setRecipientName("Sneha Deshpande");
        addr.setPhone("9890112233");
        addr.setAddressLine1("21, Tilak Road");
        addr.setVillageOrCity("Pune");
        addr.setDistrict("Pune");
        addr.setPincode("411030");

        CheckoutRequest checkout = new CheckoutRequest();
        checkout.setNewAddress(addr);
        checkout.setPaymentMethod(PaymentMethod.COD);

        MvcResult orderRes = mockMvc.perform(post("/api/orders")
                        .header("Authorization", "Bearer " + custToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(checkout)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.totalAmount").value(700.00))
                .andExpect(jsonPath("$.data.status").value("PLACED"))
                .andReturn();

        long orderId = objectMapper.readTree(orderRes.getResponse().getContentAsString())
                .get("data").get("id").asLong();

        // 10. Stock was reduced from 15 to 13
        MvcResult prodGet = mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andReturn();
        int remainingStock = objectMapper.readTree(prodGet.getResponse().getContentAsString())
                .get("data").get("stockQuantity").asInt();
        assertEquals(13, remainingStock);

        // 11. SHG confirms order
        UpdateOrderStatusRequest statusReq = new UpdateOrderStatusRequest();
        statusReq.setStatus(OrderStatus.CONFIRMED);
        mockMvc.perform(put("/api/shg/orders/" + orderId + "/status")
                        .header("Authorization", "Bearer " + shgToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));
    }

    private String loginAndGetToken(LoginRequest req) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();
        return extractToken(res);
    }

    private String extractToken(MvcResult res) throws Exception {
        JsonNode node = objectMapper.readTree(res.getResponse().getContentAsString());
        return node.get("data").get("token").asText();
    }
}
