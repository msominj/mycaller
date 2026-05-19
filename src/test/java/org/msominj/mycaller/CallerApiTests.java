package org.msominj.mycaller;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class CallerApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void userCanRegisterWithOtp() throws Exception {
        MvcResult otpResult = mockMvc.perform(post("/api/auth/otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phoneNumber":"+27 82 000 0001"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phoneNumber").value("+27820000001"))
                .andExpect(jsonPath("$.deliveryStatus").value("SENT"))
                .andExpect(jsonPath("$.devOtp", not(blankOrNullString())))
                .andReturn();

        JsonNode otpResponse = objectMapper.readTree(otpResult.getResponse().getContentAsString());
        String otp = otpResponse.get("devOtp").asText();

        mockMvc.perform(post("/api/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phoneNumber":"+27820000001","otp":"%s","deviceId":"android-device-1"}
                                """.formatted(otp)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phoneNumber").value("+27820000001"))
                .andExpect(jsonPath("$.deviceId").value("android-device-1"))
                .andExpect(jsonPath("$.token", not(blankOrNullString())));
    }

    @Test
    void lookupReturnsKnownCallerIdentity() throws Exception {
        mockMvc.perform(get("/api/callers/lookup")
                        .param("phoneNumber", "+27110000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.callerName").value("Acme Support"))
                .andExpect(jsonPath("$.businessName").value("Acme Telecom"))
                .andExpect(jsonPath("$.verifiedBusiness").value(true))
                .andExpect(jsonPath("$.recommendation").value("ALLOW"));
    }

    @Test
    void lookupReturnsUnknownCallerWhenNumberIsMissingFromDirectory() throws Exception {
        mockMvc.perform(get("/api/callers/lookup")
                        .param("phoneNumber", "+27118889999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.callerName").value("Unknown Caller"))
                .andExpect(jsonPath("$.spamScore").value(0))
                .andExpect(jsonPath("$.riskLevel").value("NONE"));
    }

    @Test
    void reportsIncreaseSpamRiskAndLookupRecommendation() throws Exception {
        String number = "+27112223333";
        for (int report = 0; report < 3; report++) {
            mockMvc.perform(post("/api/reports")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"phoneNumber":"%s","category":"FRAUD","notes":"Suspicious call"}
                                    """.formatted(number)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.spamScore", greaterThanOrEqualTo(25)));
        }

        mockMvc.perform(get("/api/callers/lookup")
                        .param("phoneNumber", number))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spamScore").value(75))
                .andExpect(jsonPath("$.riskLevel").value("HIGH"))
                .andExpect(jsonPath("$.recommendation").value("WARN_AND_SUGGEST_BLOCK"));
    }

    @Test
    void blockedNumberIsReturnedAsRejectedForThatUser() throws Exception {
        String userId = "user-123";
        String number = "+27114445555";

        mockMvc.perform(post("/api/blocks")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phoneNumber":"%s"}
                                """.formatted(number)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(true));

        mockMvc.perform(get("/api/callers/lookup")
                        .header("X-User-Id", userId)
                        .param("phoneNumber", number))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocked").value(true))
                .andExpect(jsonPath("$.recommendation").value("REJECT_CALL"));
    }

    @Test
    void contactContributionRequiresConsent() throws Exception {
        mockMvc.perform(post("/api/contacts/contributions")
                        .header("X-User-Id", "contacts-user-no-consent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"contacts":[{"phoneHash":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa","label":"Jane Doe"}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Contact contribution consent is required"));
    }

    @Test
    void userCanGrantConsentAndUploadHashedContactLabels() throws Exception {
        String userId = "contacts-user-consented";

        mockMvc.perform(put("/api/contacts/consent")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"granted":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.consentType").value("CONTACT_CONTRIBUTION"))
                .andExpect(jsonPath("$.granted").value(true));

        mockMvc.perform(post("/api/contacts/contributions")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "contacts": [
                                    {"phoneHash":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa","label":"Jane Doe"},
                                    {"phoneHash":"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb","label":"Acme Support"}
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(2))
                .andExpect(jsonPath("$.totalContributed").value(2));

        mockMvc.perform(get("/api/contacts/summary")
                        .header("X-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consentGranted").value(true))
                .andExpect(jsonPath("$.totalContributed").value(2));
    }
}
