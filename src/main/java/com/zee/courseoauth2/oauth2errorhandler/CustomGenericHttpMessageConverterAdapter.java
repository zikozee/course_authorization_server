package com.zee.courseoauth2.oauth2errorhandler;


import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.core.ResolvableType;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.GenericHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.http.converter.SmartHttpMessageConverter;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

/**
 * @dev : Ezekiel Eromosei
 * @date : 03 Dec, 2026
 * Implemented from {@link org.springframework.security.oauth2.core.http.converter.GenericHttpMessageConverterAdapter}
 */

public class CustomGenericHttpMessageConverterAdapter<T> implements GenericHttpMessageConverter<T> {

    private final SmartHttpMessageConverter<T> smartConverter;

    CustomGenericHttpMessageConverterAdapter(SmartHttpMessageConverter<T> smartConverter) {
        this.smartConverter = smartConverter;
    }

    @Override
    public boolean canRead(@NonNull Type type, @Nullable Class<?> contextClass, @Nullable MediaType mediaType) {
        return this.smartConverter.canRead(ResolvableType.forType(type), mediaType);
    }

    @Override
    public @NonNull T read(@NonNull Type type, @Nullable Class<?> contextClass, @NonNull  HttpInputMessage inputMessage)
            throws IOException, HttpMessageNotReadableException {
        return this.smartConverter.read(ResolvableType.forType(type), inputMessage, null);
    }

    @Override
    public boolean canWrite(@Nullable Type type, @NonNull Class<?> clazz, @Nullable MediaType mediaType) {
        return this.smartConverter.canWrite(ResolvableType.forType(type), clazz, mediaType);
    }

    @Override
    public void write(@NonNull  T t, @Nullable Type type, @Nullable MediaType contentType, @NonNull HttpOutputMessage outputMessage)
            throws IOException, HttpMessageNotWritableException {
        this.smartConverter.write(t, ResolvableType.forType(type), contentType, outputMessage, null);
    }

    @Override
    public boolean canRead(@NonNull  Class<?> clazz, @Nullable MediaType mediaType) {
        return this.smartConverter.canRead(ResolvableType.forClass(clazz), mediaType);
    }

    @Override
    public boolean canWrite(@NonNull  Class<?> clazz, @Nullable MediaType mediaType) {
        return this.smartConverter.canWrite(clazz, mediaType);
    }

    @Override
    public @NonNull List<MediaType> getSupportedMediaTypes() {
        return this.smartConverter.getSupportedMediaTypes();
    }

    @Override
    public @NonNull T read(@NonNull Class<? extends T> clazz, @NonNull HttpInputMessage inputMessage)
            throws IOException, HttpMessageNotReadableException {
        return this.smartConverter.read(clazz, inputMessage);
    }

    @Override
    public void write(@NonNull T t, @Nullable MediaType contentType, @NonNull  HttpOutputMessage outputMessage)
            throws IOException, HttpMessageNotWritableException {
        this.smartConverter.write(t, contentType, outputMessage);
    }

}
