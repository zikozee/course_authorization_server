package com.zee.courseoauth2.config.customgrant.responsehandler;


import com.zee.courseoauth2.datatype.ErrorCodeConstants;
import com.zee.courseoauth2.exception.CustomOAuth2AuthenticationException;
import com.zee.courseoauth2.oauth2errorhandler.CustomOAuth2Error;
import com.zee.courseoauth2.util.AuthConstants;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.security.oauth2.core.endpoint.OAuth2AccessTokenResponse;
import org.springframework.security.oauth2.core.http.converter.OAuth2AccessTokenResponseHttpMessageConverter;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationContext;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.function.Consumer;

/**
 * @dev : Ezekiel Eromosei
 * @date : 08 Dec, 2026
 */

@Slf4j
public class CustomOAuth2AccessTokenResponseHandler implements AuthenticationSuccessHandler {

    final OAuth2AccessTokenResponseHttpMessageConverter httpMessageConverter = new OAuth2AccessTokenResponseHttpMessageConverter();
    private @Nullable Consumer<OAuth2AccessTokenAuthenticationContext> accessTokenResponseCustomizer;

    @Override
    public void onAuthenticationSuccess(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                        @NonNull Authentication authentication) throws IOException, ServletException {

        if(!(authentication instanceof OAuth2AccessTokenAuthenticationToken accessTokenAuthenticationToken)){
            if(log.isErrorEnabled()){
                log.error("{} must be of type {} but was {}", Authentication.class.getSimpleName(),
                        OAuth2AccessTokenAuthenticationToken.class.getName(), authentication.getClass().getName());
            }
            CustomOAuth2Error error = new CustomOAuth2Error(ErrorCodeConstants.SERVER_ERROR,
                    "Unable to process the access token response", AuthConstants.ERROR_URI, HttpStatus.INTERNAL_SERVER_ERROR);
            throw new CustomOAuth2AuthenticationException(error);
        }

        OAuth2AccessToken accessToken = accessTokenAuthenticationToken.getAccessToken();
        OAuth2RefreshToken refreshToken = accessTokenAuthenticationToken.getRefreshToken();

        Map<String, Object> additionalParameters = accessTokenAuthenticationToken.getAdditionalParameters();
        OAuth2AccessTokenResponse.Builder builder = OAuth2AccessTokenResponse.withToken(accessToken.getTokenValue())
                .tokenType(accessToken.getTokenType())
                .scopes(accessToken.getScopes());
        if (accessToken.getIssuedAt() != null && accessToken.getExpiresAt() != null) {
            builder.expiresIn(ChronoUnit.SECONDS.between(accessToken.getIssuedAt(), accessToken.getExpiresAt()));
        }
        if (refreshToken != null) {
            builder.refreshToken(refreshToken.getTokenValue());
        }
        if (!CollectionUtils.isEmpty(additionalParameters)) {
            builder.additionalParameters(additionalParameters);
        }

        if(this.accessTokenResponseCustomizer != null){
            // @formatter:off
            OAuth2AccessTokenAuthenticationContext accessTokenAuthenticationContext =
                    OAuth2AccessTokenAuthenticationContext.with(accessTokenAuthenticationToken)
                            .accessTokenResponse(builder)
                            .build();
            // @formatter:on
            this.accessTokenResponseCustomizer.accept(accessTokenAuthenticationContext);
            if (log.isTraceEnabled()) {
                log.trace("Customized access token response");
            }
        }


        OAuth2AccessTokenResponse accessTokenResponse = builder.build();
        ServletServerHttpResponse httpResponse = new ServletServerHttpResponse(response);
        httpMessageConverter.setAccessTokenResponseParametersConverter(new CustomOAuth2AccessTokenResponseMapConverter());
        this.httpMessageConverter.write(accessTokenResponse, null, httpResponse);

    }
}
