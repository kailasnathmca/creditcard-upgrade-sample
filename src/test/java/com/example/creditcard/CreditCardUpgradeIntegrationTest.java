package com.example.creditcard;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class CreditCardUpgradeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static WireMockServer wireMock;

    @BeforeAll
    static void setupServer() {
        wireMock = new WireMockServer(0); // random port
        wireMock.start();
        configureFor("localhost", wireMock.port());
    }

    @AfterAll
    static void stopServer() {
        if (wireMock != null) wireMock.stop();
    }

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("mainframe.base-url", () -> "http://localhost:" + wireMock.port());
    }

    @Test
    void upgrade_success() throws Exception {
        // Stub the external mainframe endpoint
        wireMock.stubFor(post(urlPathEqualTo("/zos/credit-cards/123/upgrade"))
                .withRequestBody(matchingJsonPath("$.customerId", equalTo("C001")))
                .withRequestBody(matchingJsonPath("$.targetTier", equalTo("PLATINUM")))
                .willReturn(aResponse().withStatus(200).withBody("{"status":"OK"}")));

        // Use MockMvc with a String URL (NOT a WireMock UrlPattern)
        mockMvc.perform(post("/credit-cards/123/upgrade")
                        .contentType("application/json")
                        .content("{"customerId":"C001","targetTier":"PLATINUM"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void upgrade_failure_from_mainframe() throws Exception {
        wireMock.stubFor(post(urlPathEqualTo("/zos/credit-cards/999/upgrade"))
                .willReturn(aResponse().withStatus(500)));

        mockMvc.perform(post("/credit-cards/999/upgrade")
                        .contentType("application/json")
                        .content("{"customerId":"C002","targetTier":"GOLD"}"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value("FAILED"));
    }
}
