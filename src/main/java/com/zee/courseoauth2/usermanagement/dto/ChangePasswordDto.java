package com.zee.courseoauth2.usermanagement.dto;


import jakarta.validation.constraints.NotBlank;

/**
 * @dev : Ezekiel Eromosei
 * @date : 18 Dec, 2026
 */

public record ChangePasswordDto(
        @NotBlank(message = "Old password cannot be empty")
        String oldPassword,
        @NotBlank(message = "New password cannot be empty")
        String newPassword

) {
}
