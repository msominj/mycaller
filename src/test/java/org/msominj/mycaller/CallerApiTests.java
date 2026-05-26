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
import org.springframework.mock.web.MockCookie;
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
    void reportsReduceSpamScoreWhenUserMarksLegit() throws Exception {
        String number = "+27113334444";
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/api/reports")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"phoneNumber":"%s","category":"SPAM","notes":"Unwanted call"}
                                    """.formatted(number)))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(post("/api/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phoneNumber":"%s","category":"LEGIT","notes":"Verified business"}
                                """.formatted(number)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spamScore").value(30));

        mockMvc.perform(get("/api/callers/lookup")
                        .param("phoneNumber", number))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spamScore").value(30))
                .andExpect(jsonPath("$.riskLevel").value("LOW"))
                .andExpect(jsonPath("$.recommendation").value("ALLOW"));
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

    @Test
    void authenticatedUserCanPersistAndRetrieveCallLogs() throws Exception {
        MvcResult otpResult = mockMvc.perform(post("/api/auth/otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phoneNumber":"+27820000001"}
                                """))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode otpResponse = objectMapper.readTree(otpResult.getResponse().getContentAsString());
        String otp = otpResponse.get("devOtp").asText();

        MvcResult verifyResult = mockMvc.perform(post("/api/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phoneNumber":"+27820000001","otp":"%s","deviceId":"web-demo"}
                                """.formatted(otp)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", not(blankOrNullString())))
                .andReturn();

        JsonNode verifyResponse = objectMapper.readTree(verifyResult.getResponse().getContentAsString());
        String token = verifyResponse.get("token").asText();

        mockMvc.perform(post("/api/calls")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phoneNumber": "+27115556666",
                                  "callerName": "Enterprise Support",
                                  "direction": "OUTGOING",
                                  "source": "Web Dialer",
                                  "timestamp": "2026-05-25T19:00:00Z"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phoneNumber").value("+27115556666"))
                .andExpect(jsonPath("$.callerName").value("Enterprise Support"));

        mockMvc.perform(get("/api/calls")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].phoneNumber").value("+27115556666"))
                .andExpect(jsonPath("$[0].callerName").value("Enterprise Support"));
    }

    @Test
    void enterpriseScreenCanAutoBlockHighRiskCaller() throws Exception {
        String userId = "policy-user";
        String number = "+27116667777";
        for (int report = 0; report < 3; report++) {
            mockMvc.perform(post("/api/reports")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"phoneNumber":"%s","category":"ROBOCALL","notes":"Automated spam campaign"}
                                    """.formatted(number)))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(post("/api/callers/screen")
                        .header("X-User-Id", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phoneNumber":"%s","autoBlock":true,"autoBlockThreshold":75}
                                """.formatted(number)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.action").value("REJECT_CALL"))
                .andExpect(jsonPath("$.autoBlocked").value(true))
                .andExpect(jsonPath("$.caller.blocked").value(true))
                .andExpect(jsonPath("$.caller.recommendation").value("REJECT_CALL"));
    }

    @Test
    void userCanBulkImportBlockedNumbers() throws Exception {
        mockMvc.perform(post("/api/blocks/bulk")
                        .header("X-User-Id", "bulk-user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phoneNumbers":["+27 11 777 0001","+27 11 777 0002"],"reason":"Tenant-wide spam campaign"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requested").value(2))
                .andExpect(jsonPath("$.blocked").value(2))
                .andExpect(jsonPath("$.numbers[0].phoneNumber").value("+27117770001"))
                .andExpect(jsonPath("$.numbers[1].phoneNumber").value("+27117770002"));
    }

    @Test
    void adminOverviewReturnsSpamMonitoringMetrics() throws Exception {
        mockMvc.perform(post("/api/reports")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"phoneNumber":"+27118880001","category":"SPAM","notes":"Campaign sample"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/spam/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReports", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.distinctNumbers", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.lowRiskNumbers", greaterThanOrEqualTo(1)));
    }

    @Test
    void socialLoginCreatesSessionCookieAndProfile() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/social")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "provider":"GOOGLE",
                                  "email":"social.user@example.com",
                                  "name":"Social User",
                                  "avatar":"https://example.com/avatar.png",
                                  "providerUserId":"google-social-user"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("social.user@example.com"))
                .andExpect(jsonPath("$.name").value("Social User"))
                .andExpect(jsonPath("$.authProvider").value("GOOGLE"))
                .andExpect(jsonPath("$.token", not(blankOrNullString())))
                .andReturn();

        String sessionToken = result.getResponse().getCookie("mycaller_token").getValue();

        mockMvc.perform(get("/api/auth/me")
                        .cookie(new MockCookie("mycaller_token", sessionToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("social.user@example.com"))
                .andExpect(jsonPath("$.authProvider").value("GOOGLE"));
    }
}
