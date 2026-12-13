package com.zee.courseoauth2.usermanagement.exception;


import com.zee.courseoauth2.datatype.MessageType;
import com.zee.courseoauth2.exception.ErrorInfo;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * @dev : Ezekiel Eromosei
 * @date : 13 Dec, 2026
 */

@Getter
public class UserServiceException extends RuntimeException{

    private final ErrorInfo errorInfo;
    private final HttpStatus status;


    public UserServiceException(ErrorInfo errorInfo, HttpStatus status) {
        super(errorInfo.getDescription());
        this.errorInfo = errorInfo;
        this.status = status;
    }

    public UserServiceException(MessageType messageType, String errorCode, HttpStatus status) {
        super("");
        this.errorInfo = ErrorInfo.builder()
                .messageType(messageType)
                .errorCode(errorCode)
                .build();
        this.status = status;
    }

    public UserServiceException(MessageType messageType, String errorCode, String desc, HttpStatus status) {
        super("");
        this.errorInfo = ErrorInfo.builder()
                .messageType(messageType)
                .description(desc)
                .errorCode(errorCode)
                .build();
        this.status = status;
    }
}
