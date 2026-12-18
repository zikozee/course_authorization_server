package com.zee.courseoauth2.util;


import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTParser;
import com.zee.courseoauth2.datatype.ErrorCodeConstants;
import com.zee.courseoauth2.dto.ApiResponse;
import com.zee.courseoauth2.dto.ErrorMessage;
import com.zee.courseoauth2.exception.ErrorInfo;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.util.StringUtils;

import java.util.UUID;

/**
 * @dev : Ezekiel Eromosei
 * @date : 28 Nov, 2026
 */

@Slf4j
public final class AuthUtil {

    private AuthUtil(){
        throw new OAuth2AuthenticationException("This is utility class and cannot be instantiated");
    }

    public static AuthorizationGrantType resolveAuthorizationGrantType(String authorizationGrantType) {
        if (AuthorizationGrantType.AUTHORIZATION_CODE.getValue().equals(authorizationGrantType)){
            return AuthorizationGrantType.AUTHORIZATION_CODE;
        } else if (AuthorizationGrantType.CLIENT_CREDENTIALS.getValue().equals(authorizationGrantType)) {
            return AuthorizationGrantType.CLIENT_CREDENTIALS;
        } else if (AuthorizationGrantType.REFRESH_TOKEN.getValue().equals(authorizationGrantType)) {
            return AuthorizationGrantType.REFRESH_TOKEN;
        }
        return new AuthorizationGrantType(authorizationGrantType);
    }

    public static UUID fromString(String uuid){
        return UUID.fromString(uuid);
    }

    public static String uuidToString(UUID uuid){
        return uuid.toString();
    }

    public static ClientAuthenticationMethod resolveClientAuthenticationMethod(String clientAuthenticationMethod){
        if (ClientAuthenticationMethod.CLIENT_SECRET_BASIC.getValue().equals(clientAuthenticationMethod)){
            return ClientAuthenticationMethod.CLIENT_SECRET_BASIC;
        } else if (ClientAuthenticationMethod.CLIENT_SECRET_POST.getValue().equals(clientAuthenticationMethod)) {
            return ClientAuthenticationMethod.CLIENT_SECRET_POST;
        } else if (ClientAuthenticationMethod.NONE.getValue().equals(clientAuthenticationMethod)) {
            return ClientAuthenticationMethod.NONE;
        }
        return new ClientAuthenticationMethod(clientAuthenticationMethod);

    }


    public static ApiResponse<?> parseInfoToResponseDto(MessageSourceHandler messageSourceHandler,
                                                        ErrorInfo errorInfo){
        ErrorMessage errorMessage;
        String description = errorInfo.getDescription();
        try {
            errorMessage = messageSourceHandler.getErrorCodeMessage(errorInfo.getErrorCode(), errorInfo.getPlaceholderValues());
        }catch (Exception ex){
            log.debug("Failed to parse exception: {}, {}", errorInfo, ex.getMessage(), ex);
            description += ", extra exception is: " + ex.getMessage();
            errorMessage = messageSourceHandler.getErrorCodeMessage(ErrorCodeConstants.SOMETHING_WENT_WRONG);
        }

        return ApiResponse.<String>builder()
                .successful(false)
                .messageType(errorInfo.getMessageType())
                .detailedErrorDescription(description)
                .errorCode(errorMessage.getErrorCode())
                .errorMessage(errorMessage.getMessage())
                .build();
    }

    public static String getUsernameFromJwtAuthenticationToken(JwtAuthenticationToken jwtAuthenticationToken) {
        final String token = jwtAuthenticationToken.getToken().getTokenValue();

        return getValueFromAccessToken(token, AuthConstants.USERNAME);
    }

    public static String getValueFromAccessToken(String token, String key){
        JSONObject jsonObject = jwtJsonObject(token);
        if(jsonObject != null){
            return jsonObject.getString(key);
        }
        return null;
    }

    public static JSONObject jwtJsonObject(String token){
        try{
            if(StringUtils.hasText(token)){
                JWT jwt = JWTParser.parse(token);
                return new JSONObject(jwt.getJWTClaimsSet().getClaims());
            }
            return null;
        }catch (Exception _){
            return null;
        }
    }
}
