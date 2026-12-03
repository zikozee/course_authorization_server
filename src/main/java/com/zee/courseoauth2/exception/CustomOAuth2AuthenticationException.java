package com.zee.courseoauth2.exception;


import com.zee.courseoauth2.oauth2errorhandler.CustomOAuth2Error;
import lombok.Getter;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;

/**
 * @dev : Ezekiel Eromosei
 * @date : 03 Dec, 2026
 * Implemented from {@link org.springframework.security.oauth2.core.OAuth2AuthenticationException}
 */

@Getter
public class CustomOAuth2AuthenticationException extends OAuth2AuthenticationException {

    private final CustomOAuth2Error error;

    public CustomOAuth2AuthenticationException(CustomOAuth2Error error) {
        super(new OAuth2Error(error.getErrorCode(), error.getDescription(), error.getUri()));
        this.error = error;
    }
}
