package com.zee.courseoauth2.config.customgrant.util;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * @dev : Ezekiel Eromosei
 * @date : 07 Dec, 2026
 */

public final class ConverterUtil {
    private ConverterUtil(){

    }


    public static MultiValueMap<String, String> getFormParameters(HttpServletRequest request){
        Map<String, String[]> parameterMap = request.getParameterMap();
        MultiValueMap<String, String> parameters = new LinkedMultiValueMap<>();
        parameterMap.forEach((key, values) -> {

            String queryString = StringUtils.hasText(request.getQueryString()) ? request.getQueryString() : "";

            if(!queryString.contains(key) && values.length > 0) {
                for (String value: values){
                    parameters.add(key, value);
                }
            }
        });
        return parameters;
    }
}
