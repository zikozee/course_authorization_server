package com.zee.courseoauth2.config.logout;


import com.zee.courseoauth2.config.customgrant.CustomGrantAuthenticationToken;
import com.zee.courseoauth2.config.customgrant.util.CustomOAuth2AuthenticationProviderUtils;
import com.zee.courseoauth2.datatype.ErrorCodeConstants;
import com.zee.courseoauth2.dto.UserCache;
import com.zee.courseoauth2.entity.Authorization;
import com.zee.courseoauth2.exception.CustomOAuth2AuthenticationException;
import com.zee.courseoauth2.oauth2errorhandler.CustomOAuth2Error;
import com.zee.courseoauth2.repository.impl.JpaAuthorizationService;
import com.zee.courseoauth2.util.AuthConstants;
import com.zee.courseoauth2.util.CacheUtil;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2TokenRevocationAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.util.Assert;

import java.util.Optional;

/**
 * @dev : Ezekiel Eromosei
 * @date : 13 Dec, 2026
 */

@Slf4j
public class CustomOAuth2TokenRevocationAuthenticationProvider implements AuthenticationProvider {
    private final JpaAuthorizationService authorizationService;
    private final CacheUtil cacheUtil;

    public CustomOAuth2TokenRevocationAuthenticationProvider(JpaAuthorizationService authorizationService, CacheUtil cacheUtil) {
        Assert.notNull(authorizationService, "authorizationService cannot be null");
        Assert.notNull(cacheUtil, "cacheUtil cannot be null");

        this.authorizationService = authorizationService;
        this.cacheUtil = cacheUtil;
    }

    @Override
    public @Nullable Authentication authenticate(@NonNull Authentication authentication) throws AuthenticationException {
        OAuth2TokenRevocationAuthenticationToken tokenRevocationAuthentication = (OAuth2TokenRevocationAuthenticationToken) authentication;

        OAuth2ClientAuthenticationToken clientPrincipal = CustomOAuth2AuthenticationProviderUtils
                .getAuthenticatedClientElseThrowInvalidClient(tokenRevocationAuthentication);

        RegisteredClient registeredClient = clientPrincipal.getRegisteredClient();
        if(registeredClient == null){
            throw new CustomOAuth2AuthenticationException(new CustomOAuth2Error(ErrorCodeConstants.INVALID_CLIENT, "invalid_client", null, HttpStatus.BAD_REQUEST));
        }

        Optional<Authorization> optionalAuthorization = this.authorizationService
                .findByAccessToken(tokenRevocationAuthentication.getToken());

        if (optionalAuthorization.isEmpty()){
            if(log.isTraceEnabled()){
                log.trace("Did not authenticate token revocation request since token was not found");
            }
            return tokenRevocationAuthentication;
        }
        Authorization authorization = optionalAuthorization.get();
        if(!registeredClient.getId().equals(authorization.getRegisteredClientId())){
            log.info("Registered client-id does not match token client-id");
            throw new CustomOAuth2AuthenticationException(new CustomOAuth2Error(
                    ErrorCodeConstants.INVALID_TOKEN, "", null, HttpStatus.BAD_REQUEST));
        }

        OAuth2Authorization oAuth2Authorization = this.authorizationService.fromAuthorizationEntity(authorization);
        OAuth2Authorization.Token<OAuth2Token> token = oAuth2Authorization.getToken(tokenRevocationAuthentication.getToken());
        Assert.notNull(token, "token cannot be null");
        authorizationService.deleteAuthRecordOnLogout(tokenRevocationAuthentication.getToken());

        final String sessionId = authorization.getSessionId();
        UserCache loginCache = cacheUtil.getData(AuthConstants.LOGIN_SESSION_CACHE_KEY + sessionId, UserCache.class);
        if(loginCache != null){
            cacheUtil.removeKey(AuthConstants.LOGIN_SESSION_CACHE_KEY + sessionId);
            log.info("cache cleared for session with id: {}", sessionId);
        }

        if (log.isTraceEnabled()) {
            log.trace("Saved authorization with revoked token");
            // This log is kept separate for consistency with other providers
            log.trace("Authenticated token revocation request");
        }


        return new OAuth2TokenRevocationAuthenticationToken(token.getToken(), clientPrincipal);
    }

    @Override
    public boolean supports(@NonNull Class<?> authentication) {
        return OAuth2TokenRevocationAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
