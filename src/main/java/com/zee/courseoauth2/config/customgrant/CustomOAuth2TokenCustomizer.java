package com.zee.courseoauth2.config.customgrant;


import com.zee.courseoauth2.service.ClientService;
import com.zee.courseoauth2.usermanagement.permission.system.SystemPermissionSource;
import com.zee.courseoauth2.usermanagement.service.UserService;
import com.zee.courseoauth2.util.AuthConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @dev : Ezekiel Eromosei
 * @date : 13 Dec, 2026
 */

@Component
@RequiredArgsConstructor
public class CustomOAuth2TokenCustomizer implements OAuth2TokenCustomizer<JwtEncodingContext> {
    private final UserService userService;
    private final ClientService clientService;

    @Override
    public void customize(JwtEncodingContext context) {
        Authentication authenticationPrincipal = context.getPrincipal();
        Set<String> authorities = new HashSet<>();

        if(OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())){
            if(Objects.equals(context.getAuthorizationGrantType(), AuthorizationGrantType.CLIENT_CREDENTIALS)){
                authorities = Arrays.stream(SystemPermissionSource.values())
                        .map(SystemPermissionSource::getPermission)
                        .collect(Collectors.toSet());
            }

            if(Objects.equals(context.getAuthorizationGrantType(), new AuthorizationGrantType(AuthConstants.CUSTOM_GRANT))){
                injectSessionIdToClaims(context, authenticationPrincipal);
                authorities = authenticationPrincipal.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toSet());


                String username = resolveUsername(authenticationPrincipal);
                context.getClaims().claim(AuthConstants.USERNAME, username);
            }

            // this will be necessary for social login
            if(Objects.equals(context.getAuthorizationGrantType(), AuthorizationGrantType.AUTHORIZATION_CODE)){
                String username = resolveUsername(authenticationPrincipal);

                context.getClaims().claim(AuthConstants.USERNAME, username);

                List<String> permissions = userService.getPermissionsByUsernameOrEmail(username);
                authorities = new HashSet<>(permissions);

            }

            if(Objects.equals(context.getAuthorizationGrantType(), AuthorizationGrantType.REFRESH_TOKEN)){
                String username = resolveUsername(authenticationPrincipal);

                List<String> permissions = userService.getPermissionsByUsernameOrEmail(username);
                authorities = new HashSet<>(permissions);
                context.getClaims().claim(AuthConstants.USERNAME, username);
            }


        }


        context.getClaims().claim(AuthConstants.AUTHORITIES, authorities);
        // type client credentials
        context.getClaims().claim(AuthConstants.IS_SYSTEM_TO_SYSTEM,
                String.valueOf(Objects.equals(context.getAuthorizationGrantType(), AuthorizationGrantType.CLIENT_CREDENTIALS)));

        // overriding audience
        List<String> audiences = clientService.getAudiencesByClientId(context.getRegisteredClient().getClientId());
        context.getClaims().audience(audiences);

    }

    private void injectSessionIdToClaims(JwtEncodingContext context, Authentication authenticationPrincipal){
        if(!(authenticationPrincipal instanceof AnonymousAuthenticationToken)
                && authenticationPrincipal.getDetails() instanceof HashMap) {

            HashMap<String, Object> details = (HashMap<String, Object>) authenticationPrincipal.getDetails();
            if(details != null && !details.isEmpty()){
                context.getClaims().claim(AuthConstants.SESSION_ID, details.get(AuthConstants.SESSION_ID));
            }
        }
    }


    private String resolveUsername(Authentication authentication){

        Object principal = authentication.getPrincipal();

        // Google / OIDC login
        if(principal instanceof OidcUser oidcUser){
            return oidcUser.getEmail();
        }

        if(principal instanceof UserDetails userDetails){
            return userDetails.getUsername();
        }

        return authentication.getName();
    }
}
