package com.saluro;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs the whole flow through the real security chain, services and database. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PaymentFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;
    private String alice;
    private String aliceToken;
    private String bob;
    private String bobToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = json(send("/api/auth/login", null,
                Map.of("username", "admin", "password", "only-for-tests"))).get("token").asText();
        alice = "alice_" + UUID.randomUUID().toString().substring(0, 8);
        bob = "bob_" + UUID.randomUUID().toString().substring(0, 8);
        aliceToken = register(alice);
        bobToken = register(bob);
    }

    @Test
    void depositTransferAndWithdrawKeepBalancesCorrect() throws Exception {
        deposit(aliceToken, "100.00");
        send("/api/transactions/transfer", aliceToken,
                Map.of("recipientUsername", bob, "amount", "30.50", "note", "Lunch")).andExpect(status().isOk());
        String code = withdraw(bobToken, "10.50");
        assertBalance(aliceToken, "69.5");
        assertBalance(bobToken, "20.0");

        send("/api/admin/codes/withdraw/redeem", adminToken, Map.of("code", code)).andExpect(status().isOk());
        send("/api/admin/codes/withdraw/redeem", adminToken, Map.of("code", code)).andExpect(status().isBadRequest());
    }

    @Test
    void depositCodeWorksOnlyOnce() throws Exception {
        String code = deposit(aliceToken, "5.00");
        send("/api/codes/deposit/redeem", bobToken, Map.of("code", code)).andExpect(status().isBadRequest());
        assertBalance(bobToken, "0.0");
    }

    @Test
    void withdrawalCodeIsShownInFullOnlyOnce() throws Exception {
        deposit(aliceToken, "20.00");
        String code = withdraw(aliceToken, "20.00");
        String masked = "****-****-****-" + code.substring(15);

        mockMvc.perform(get("/api/codes/withdraw").header(HttpHeaders.AUTHORIZATION, "Bearer " + aliceToken))
                .andExpect(jsonPath("$[0].code").value(masked));
        JsonNode history = json(mockMvc.perform(get("/api/user/transactions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + aliceToken)));
        assertEquals(1, history.findValuesAsText("metadata").stream()
                .filter(("Withdrawal code: " + masked)::equals).count());
    }

    @Test
    void amountsBelowOneCentAreRejected() throws Exception {
        deposit(aliceToken, "1.00");
        send("/api/transactions/transfer", aliceToken, Map.of("recipientUsername", bob, "amount", "0.015"))
                .andExpect(status().isBadRequest());
        assertBalance(aliceToken, "1.0");
    }

    @Test
    void normalUsersCannotCreateDepositCodes() throws Exception {
        int status = send("/api/admin/codes/deposit/generate", aliceToken, Map.of("amount", "10.00"))
                .andReturn().getResponse().getStatus();
        assertEquals(403, status);
    }

    @Test
    void onlyTheConfiguredOriginPassesCors() throws Exception {
        mockMvc.perform(preflight("http://localhost:5500"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));
        mockMvc.perform(preflight("https://example.com"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    private static RequestBuilder preflight(String origin) {
        return options("/api/user/me").header(HttpHeaders.ORIGIN, origin)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET");
    }

    private String register(String username) throws Exception {
        return json(send("/api/auth/register", null, Map.of("username", username, "password", "password123")))
                .get("token").asText();
    }

    private String deposit(String token, String amount) throws Exception {
        String code = json(send("/api/admin/codes/deposit/generate", adminToken, Map.of("amount", amount)))
                .get("code").asText();
        send("/api/codes/deposit/redeem", token, Map.of("code", code)).andExpect(status().isOk());
        return code;
    }

    private String withdraw(String token, String amount) throws Exception {
        return json(send("/api/codes/withdraw/generate", token, Map.of("amount", amount))).get("code").asText();
    }

    private void assertBalance(String token, String expected) throws Exception {
        JsonNode me = json(mockMvc.perform(get("/api/user/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)));
        assertEquals(Double.parseDouble(expected), me.get("balance").asDouble());
    }

    private ResultActions send(String path, String token, Map<String, String> body) throws Exception {
        var request = post(path).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        if (token != null) {
            request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return mockMvc.perform(request);
    }

    private JsonNode json(ResultActions result) throws Exception {
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsString());
    }
}
