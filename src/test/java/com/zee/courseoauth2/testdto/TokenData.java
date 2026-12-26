package com.zee.courseoauth2.testdto;


/**
 * @dev : Ezekiel Eromosei
 * @date : 26 Dec, 2026
 */

public record TokenData(long expiresIn, String accessToken, String tokenType, String refreshToken) {
}
