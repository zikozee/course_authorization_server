package com.zee.courseoauth2.util;


/**
 * @dev : Ezekiel Eromosei
 * @date : 07 Dec, 2026
 */

public final class AuthConstants {



    private AuthConstants(){}

    public static final String CUSTOM_GRANT = "custom_oauth_grant";
    public static final String USERNAME = "username";

    public static final String ERROR_URI = "https://datatracker.ietf.org/doc/html/rfc6749#section-5.2";

    public static final String LOGIN_SESSION_CACHE_KEY = "LOGIN_SESSION_CACHE_KEY_";
    public static final String SESSION_ID = "sessionId";

    public static final String INVALID_DPOP_PROOF = "invalid_dpop_proof";

    public static final String ACCESS_TOKEN = "accessToken";
    public static final String REFRESH_TOKEN = "refreshToken";
    public static final String EXPIRES_IN = "expiresIn";
    public static final String TOKEN_TYPE = "tokenType";

    public static final String AUTHORITIES = "authorities";
    public static final String IS_SYSTEM_TO_SYSTEM = "isSystemToSystem";

    public static final String GOOGLE_PROVIDER = "google";
}
