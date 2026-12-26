package com.zee.courseoauth2;


import com.zee.courseoauth2.testdto.PkceParameters;
import com.zee.courseoauth2.testdto.TokenData;
import com.zee.courseoauth2.testdto.TokenResponse;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.util.MultiValueMap;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


/**
 * @dev : Ezekiel Eromosei
 * @date : 26 Dec, 2026
 */

final class TestUtil {

    static final String BASE_URL = "http://127.0.0.1:8080";
    static final String REDIRECT_URI = "https://spring.io";
    static final String USERNAME = "user";
    static final String PASSWORD = "password";
    private static final String AUTHORIZATION_STATE = "authorization-code-test";

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private final JwtDecoder jwtDecoder;
    private final RegisteredClientRepository registeredClientRepository;

    TestUtil(WebApplicationContext context, ObjectMapper objectMapper, JwtDecoder jwtDecoder,
             RegisteredClientRepository registeredClientRepository) {

        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        this.objectMapper = objectMapper;
        this.jwtDecoder = jwtDecoder;
        this.registeredClientRepository = registeredClientRepository;
    }

    MockHttpSession authorize(MockHttpServletRequestBuilder requestBuilder) throws Exception {
        MvcResult authorization = mockMvc.perform(requestBuilder
                        .accept(MediaType.TEXT_HTML)
                        .queryParam("state", AUTHORIZATION_STATE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andReturn();

        MockHttpSession session = (MockHttpSession)authorization.getRequest().getSession(false);
        assertThat(session).isNotNull();
        return session;
    }

    public String loginAndGetAuthorizationCode(MockHttpSession session) throws Exception {
        mockMvc.perform(get(BASE_URL + "/login").session(session))
                .andExpect(status().isOk());

        MvcResult login = mockMvc.perform(post(BASE_URL + "/login").session(session)
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", USERNAME)
                        .param("password", PASSWORD))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String savedAuthorizationUrl = login.getResponse().getRedirectedUrl();
        session = (MockHttpSession)login.getRequest().getSession(false);

        assertThat(savedAuthorizationUrl).isNotNull().startsWith(BASE_URL + "/oauth2/authorize");
        assertThat(session).isNotNull();

        MvcResult callBack = mockMvc.perform(get(URI.create(savedAuthorizationUrl))
                        .session(session)
                        .accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String callBackUrl = callBack.getResponse().getRedirectedUrl();
        assertThat(callBackUrl).isNotNull().startsWith(REDIRECT_URI + "?");
        MultiValueMap<String, String> queryParams = UriComponentsBuilder.fromUriString(callBackUrl).build().getQueryParams();

        assertThat(queryParams).doesNotContainKey("error");
        assertThat(queryParams.getFirst("state")).isEqualTo(AUTHORIZATION_STATE);
        String code = queryParams.getFirst("code");
        assertThat(code).isNotBlank();
        return code;
    }

    public void assertTokenResponse(MockHttpServletRequestBuilder request, String expectedSubject,
                                    boolean expectsRefreshToken) throws Exception {

        MvcResult tokenResult = mockMvc.perform(request
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        TokenResponse tokenResponse = objectMapper.readValue(
                tokenResult.getResponse().getContentAsByteArray(), TokenResponse.class);

        assertThat(tokenResponse.successful()).isTrue();
        assertThat(tokenResponse.messageType()).isEqualTo("SUCCESS");
        assertThat(tokenResponse.data()).isNotNull();

        TokenData token = tokenResponse.data();
        assertThat(token.tokenType()).isEqualTo("Bearer");
        assertThat(token.expiresIn()).isPositive();
        assertThat(token.accessToken()).isNotBlank();

        if(expectsRefreshToken) {
            assertThat(token.refreshToken()).isNotBlank();
        } else  {
            assertThat(token.refreshToken()).isNull();
        }

        assertJwt(token.accessToken(), expectedSubject);

    }

    private void assertJwt(String accessToken, String expectedSubject) {
        Jwt jwt = jwtDecoder.decode(accessToken);
        Instant now = Instant.now();
        assertThat(jwt.getExpiresAt()).isNotNull().isAfter(now);
        assertThat(jwt.getIssuedAt()).isNotNull().isBeforeOrEqualTo(now);
        if(jwt.getNotBefore() != null) {
            assertThat(jwt.getNotBefore()).isBeforeOrEqualTo(now);
        }
        assertThat(jwt.getAudience()).contains("payment-service", "reporting-service");
        assertThat(jwt.getSubject()).isEqualTo(expectedSubject);
    }

    public PkceParameters generatePkceParameters() throws NoSuchAlgorithmException {
        byte[] verifierBytes = new byte[32];
        new SecureRandom().nextBytes(verifierBytes);
        String verifier = Base64.getUrlEncoder().withoutPadding().encodeToString(verifierBytes);
        String challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(
                MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
        return new PkceParameters(verifier, challenge);
    }

    public void assertRegisteredRedirectUri(String clientId) {
        RegisteredClient client = registeredClientRepository.findByClientId(clientId);
        assertThat(client).as("Registered client %s", clientId).isNotNull();
        assertThat(client.getRedirectUris()).as("Registered redirect URIs").contains(REDIRECT_URI);
    }
}
