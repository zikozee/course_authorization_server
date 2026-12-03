package com.zee.courseoauth2.oauth2errorhandler;


import com.zee.courseoauth2.Courseoauth2Application;
import com.zee.courseoauth2.datatype.MessageType;
import com.zee.courseoauth2.dto.ApiResponse;
import com.zee.courseoauth2.exception.ErrorInfo;
import com.zee.courseoauth2.util.AuthUtil;
import com.zee.courseoauth2.util.MessageSourceHandler;
import org.jspecify.annotations.NonNull;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.GenericHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * @dev : Ezekiel Eromosei
 * @date : 03 Dec, 2026
 * Implemented from {@link org.springframework.security.oauth2.core.http.converter.OAuth2ErrorHttpMessageConverter
 */

public class CustomOAuth2ErrorHttpMessageConverter extends AbstractHttpMessageConverter<CustomOAuth2Error> {

    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    private static final ParameterizedTypeReference<Map<String, Object>> STRING_OBJECT_MAP = new ParameterizedTypeReference<>() {};

    private final GenericHttpMessageConverter<Object> jsonMessageConverter = new CustomGenericHttpMessageConverterAdapter<>(new JacksonJsonHttpMessageConverter());


    public CustomOAuth2ErrorHttpMessageConverter(){
        super(DEFAULT_CHARSET, MediaType.APPLICATION_JSON, new MediaType("application", "*+json"));
    }

    @Override
    protected boolean supports(@NonNull Class<?> clazz) {
        return ApiResponse.class.isAssignableFrom(clazz);
    }

    @Override
    protected @NonNull CustomOAuth2Error readInternal(@NonNull Class<? extends CustomOAuth2Error> clazz, HttpInputMessage inputMessage) throws IOException, HttpMessageNotReadableException {
        return null;
    }

    @Override
    protected void writeInternal(@NonNull CustomOAuth2Error customOAuth2Error, @NonNull HttpOutputMessage outputMessage) throws IOException, HttpMessageNotWritableException {
        try {
            MessageSourceHandler messageSourceHandler = Courseoauth2Application.getContext().getBean("messageSourceHandler", MessageSourceHandler.class);
            ErrorInfo errorInfo = new ErrorInfo(MessageType.ERROR, customOAuth2Error.getErrorCode(), customOAuth2Error.getDescription(), null);
            ApiResponse<?> errorParameters = AuthUtil.parseInfoToResponseDto(messageSourceHandler, errorInfo);

            this.jsonMessageConverter.write(errorParameters, STRING_OBJECT_MAP.getType(), MediaType.APPLICATION_JSON,
                    outputMessage);
        }catch (Exception ex) {
            throw new HttpMessageNotWritableException(
                    "An error occurred writing the OAuth 2.0 Error: " + ex.getMessage(), ex);
        }
    }
}
