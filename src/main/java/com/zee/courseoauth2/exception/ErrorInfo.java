package com.zee.courseoauth2.exception;


import com.zee.courseoauth2.datatype.MessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @dev : Ezekiel Eromosei
 * @date : 03 Dec, 2026
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorInfo {
    private MessageType messageType;
    private String errorCode;
    private String description;
    private String[] placeholderValues;
}
