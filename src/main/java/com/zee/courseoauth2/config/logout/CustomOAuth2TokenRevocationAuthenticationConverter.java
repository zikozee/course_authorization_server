package com.zee.courseoauth2.config.logout;


import com.zee.courseoauth2.datatype.ErrorCodeConstants;
import com.zee.courseoauth2.exception.CustomOAuth2AuthenticationException;
import com.zee.courseoauth2.oauth2errorhandler.CustomOAuth2Error;
import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2TokenRevocationAuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

/**
 * @dev : Ezekiel Eromosei
 * @date : 13 Dec, 2026
 */

public class CustomOAuth2TokenRevocationAuthenticationConverter implements AuthenticationConverter {


    @Override
    public @Nullable Authentication convert(@NonNull HttpServletRequest request) {
        final String token = request.getParameter(OAuth2ParameterNames.TOKEN);

        if(!StringUtils.hasText(token)){
            throw new CustomOAuth2AuthenticationException(new CustomOAuth2Error(
                    ErrorCodeConstants.INVALID_TOKEN,
                    "Token is missing",
                    null,
                    HttpStatus.BAD_REQUEST
            ));
        }

        Authentication clientPrincipal = SecurityContextHolder.getContext().getAuthentication();
        Assert.notNull(clientPrincipal, "clientPrincipal cannot be null");

        return new OAuth2TokenRevocationAuthenticationToken(token, clientPrincipal, null);
    }
}
