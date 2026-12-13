package com.zee.courseoauth2.usermanagement.exception;


import com.zee.courseoauth2.datatype.ErrorCodeConstants;
import com.zee.courseoauth2.dto.ApiResponse;
import com.zee.courseoauth2.dto.AuthFieldError;
import com.zee.courseoauth2.util.AuthUtil;
import com.zee.courseoauth2.util.MessageSourceHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * @dev : Ezekiel Eromosei
 * @date : 13 Dec, 2026
 */

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSourceHandler messageSourceHandler;

    @ExceptionHandler(UserServiceException.class)
    public final ResponseEntity<ApiResponse<?>> onUserServiceException(UserServiceException ex){
        ApiResponse<?> errorResponse = AuthUtil.parseInfoToResponseDto(messageSourceHandler, ex.getErrorInfo());

        return new ResponseEntity<>(errorResponse, ex.getStatus());
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public final ResponseEntity<ApiResponse<?>> onMethodArgumentNotValidException(MethodArgumentNotValidException ex){

        List<AuthFieldError> fieldErrors = ex.getBindingResult().getFieldErrors()
                .stream()
                .distinct()
                .map(e -> new AuthFieldError(
                        ErrorCodeConstants.INVALID_USER_INPUT,
                        e.getField(),
                        e.getDefaultMessage(),
                        e.getRejectedValue()
                ))
                .toList();

        ApiResponse<String> apiResponse = ApiResponse.<String>builder()
                .successful(false)
                .fieldErrors(fieldErrors)
                .build();

        return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
    }
}
