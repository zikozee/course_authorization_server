package com.zee.courseoauth2.dto;


/**
 * @dev : Ezekiel Eromosei
 * @date : 03 Dec, 2026
 */

public record AuthFieldError(
        String errorCode,
        String field,
        String message,
        Object rejectedInput
) {
}
