package com.zee.courseoauth2.config.customgrant;


import com.zee.courseoauth2.config.customgrant.util.ConverterUtil;
import com.zee.courseoauth2.datatype.ErrorCodeConstants;
import com.zee.courseoauth2.exception.CustomOAuth2AuthenticationException;
import com.zee.courseoauth2.oauth2errorhandler.CustomOAuth2Error;
import jakarta.servlet.http.HttpServletRequest;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.util.MultiValueMap;

import java.util.HashMap;
import java.util.Map;

/**
 * @dev : Ezekiel Eromosei
 * @date : 07 Dec, 2026
 */

public class CustomGrantAuthenticationConverter implements AuthenticationConverter {

    @Override
    public @Nullable Authentication convert(HttpServletRequest request) {

        final String grantType = request.getParameter(OAuth2ParameterNames.GRANT_TYPE);

        // this will be the last converter hence why we throw exception and not return null
        if(!grantType.equals("custom_oauth_grant")){
            throw new CustomOAuth2AuthenticationException(
                    new CustomOAuth2Error(ErrorCodeConstants.INVALID_GRANT,
                            "Invalid grant_type", request.getRequestURI(),
                            HttpStatus.BAD_REQUEST));
        }

        Authentication clientPrincipal = SecurityContextHolder.getContext().getAuthentication();

         MultiValueMap<String, String> parameters = ConverterUtil.getFormParameters(request);

         Map<String, Object> additionalParameters = new HashMap<>();

        parameters.forEach((key, value) -> {
            if(!key.equals(OAuth2ParameterNames.GRANT_TYPE)){
                additionalParameters.put(key, value.getFirst());
            }
        });

        //converter -> token -> provider

        return new CustomGrantAuthenticationToken(grantType, clientPrincipal, additionalParameters);
    }
}
