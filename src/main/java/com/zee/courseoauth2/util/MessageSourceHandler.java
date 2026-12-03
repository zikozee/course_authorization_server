package com.zee.courseoauth2.util;


import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.zee.courseoauth2.dto.ErrorMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @dev : Ezekiel Eromosei
 * @date : 03 Dec, 2026
 */

@Component
@RequiredArgsConstructor
public class MessageSourceHandler {

    private static final Pattern PATTERN = Pattern.compile("\\$\\{(.+?)}");

    private final MessageSource messageSource;


    public ErrorMessage  getErrorCodeMessage(String errorCode, String... messageParams){
        Locale locale = LocaleContextHolder.getLocale();
        String message = messageSource.getMessage(errorCode, null, locale);
        Type mapType = new TypeToken<Map<String, String>>(){}.getType();
        Map<String, String> errorCodeMap = new Gson().fromJson(message, mapType);

        if(errorCodeMap == null || errorCodeMap.isEmpty()){
            return  null;
        }

        ErrorMessage errorMessage = new ErrorMessage(errorCode, message);
        String resolvedMessage = resolvePlaceholders(errorCodeMap.get("message"), locale, messageParams);
        if(resolvedMessage == null || resolvedMessage.isBlank() || messageParams == null
                || messageParams.length == 0){
            errorMessage.setMessage(resolvedMessage);
        }else {
            errorMessage.setMessage(String.format(resolvedMessage, (Object[]) messageParams));
        }

        return errorMessage;

    }

    private String resolvePlaceholders(String input, Locale locale, String... messageParams){
        if (input == null || input.isBlank()){
            return  null;
        }

        Matcher matcher = PATTERN.matcher(input);
        StringBuilder resolvedValue = new StringBuilder();

        while(matcher.find()){
            String placeHolderKey = matcher.group(1);
            String placeHolderValue = messageSource.getMessage(placeHolderKey, messageParams, locale);
            matcher.appendReplacement(resolvedValue, Matcher.quoteReplacement(placeHolderValue));
        }

        matcher.appendTail(resolvedValue);
        return resolvedValue.toString();
    }
}
