package com.zee.courseoauth2.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @dev : Ezekiel Eromosei
 * @date : 03 Dec, 2026
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorMessage{
    private String errorCode;
    private String message;
}
