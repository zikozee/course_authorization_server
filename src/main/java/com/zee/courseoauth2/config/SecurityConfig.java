package com.zee.courseoauth2.config;


import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.zee.courseoauth2.config.customgrant.CustomGrantAuthenticationConverter;
import com.zee.courseoauth2.config.customgrant.CustomGrantAuthenticationProvider;
import com.zee.courseoauth2.config.customgrant.refreshtoken.CustomRefreshTokenAuthenticationProvider;
import com.zee.courseoauth2.config.customgrant.responsehandler.CustomOAuth2AccessTokenResponseHandler;
import com.zee.courseoauth2.config.logout.CustomOAuth2TokenRevocationAuthenticationConverter;
import com.zee.courseoauth2.config.logout.CustomOAuth2TokenRevocationAuthenticationProvider;
import com.zee.courseoauth2.oauth2errorhandler.CustomOAuth2ErrorAuthenticationFailureHandler;
import com.zee.courseoauth2.repository.impl.JpaAuthorizationService;
import com.zee.courseoauth2.service.CustomUserDetailsService;
import com.zee.courseoauth2.usermanagement.service.UserService;
import com.zee.courseoauth2.util.AuthConstants;
import com.zee.courseoauth2.util.CacheUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.encrypt.KeyStoreKeyFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2RefreshTokenAuthenticationProvider;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.util.StringUtils;

import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @dev : Ezekiel Eromosei
 * @date : 26 Nov, 2026
 */

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${private-key.name}")
    private String privateKeyName;

    @Value("${private-key.password}")
    private String privateKeyPassword;

    @Value("${private-key.alias}")
    private String privateKeyAlias;

    @Value("${private-key.id}")
    private String privateKeyId;



    @Bean
    @Order(1)
    SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http,
                                                               CustomOAuth2ErrorAuthenticationFailureHandler authFailureHandler,
                                                               CustomUserDetailsService userDetailsService,
                                                               PasswordEncoder passwordEncoder,
                                                               OAuth2TokenGenerator<OAuth2Token> tokenGenerator,
                                                               CacheUtil cacheUtil,
                                                               JpaAuthorizationService authorizationService,
                                                               UserService userService) throws Exception {

        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer =
                new OAuth2AuthorizationServerConfigurer();

        http
                .cors(Customizer.withDefaults())
                .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
                .with(authorizationServerConfigurer, authorizationServer ->
                        authorizationServer
                                .oidc(Customizer.withDefaults()) // Enable OpenID Connect 1.0
                                .tokenEndpoint(tokenEndpoint ->
                                        tokenEndpoint
                                                .accessTokenRequestConverters(converters ->
                                                        converters.add(new CustomGrantAuthenticationConverter()))
                                                .authenticationProviders(providers -> {
                                                    providers.removeIf(OAuth2RefreshTokenAuthenticationProvider.class::isInstance);
                                                    providers.add(new CustomGrantAuthenticationProvider(
                                                            userDetailsService, passwordEncoder,
                                                            tokenGenerator, cacheUtil,authorizationService,
                                                            userService
                                                    ));
                                                    providers.add(new CustomRefreshTokenAuthenticationProvider(
                                                       authorizationService, cacheUtil, tokenGenerator
                                                    ));
                                                })
                                                .accessTokenResponseHandler(new CustomOAuth2AccessTokenResponseHandler())
                                                .errorResponseHandler(authFailureHandler)
                                )
                                .tokenRevocationEndpoint(revoke ->
                                        revoke
                                                .revocationRequestConverter(new CustomOAuth2TokenRevocationAuthenticationConverter())
                                                .authenticationProvider(new CustomOAuth2TokenRevocationAuthenticationProvider(
                                                        authorizationService, cacheUtil
                                                ))
                                                .errorResponseHandler(authFailureHandler)
                                        )
                )
                .authorizeHttpRequests(authorize ->
                        authorize
                                .anyRequest().authenticated()
                )
                .exceptionHandling(exceptions -> exceptions
                        .defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/login"),
                                new MediaTypeRequestMatcher(MediaType.TEXT_HTML)
                        )

                );

        return http.build();
    }


    @Bean
    @Order(2)
    SecurityFilterChain defaultServerSecurityFilterChain(HttpSecurity http, @Value("${public.path}")String publicPaths,
                                                         OAuth2UserService<OidcUserRequest, OidcUser> oidcUserService) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .sessionManagement(session ->

                        session
                                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                                .maximumSessions(1)
                                .maxSessionsPreventsLogin(false)
                        )
                .authorizeHttpRequests(authorize -> {
                    if(StringUtils.hasText(publicPaths)){
                        Arrays.stream(publicPaths.split(","))
                                .forEach(path -> authorize.requestMatchers(path.trim()).permitAll());
                    }
                    authorize
                            .anyRequest().authenticated();
                })
                .formLogin(Customizer.withDefaults())
                .oauth2Login(oauth2 ->
                        oauth2.userInfoEndpoint(userInfo ->
                        userInfo.oidcUserService(oidcUserService)))
                .oauth2ResourceServer(resourceServer ->
                        resourceServer.jwt(Customizer.withDefaults())
                );

        return http.build();
    }


    @Bean
    JWKSource<SecurityContext> jWKSource() {

        KeyStoreKeyFactory keyStoreKeyFactory = new KeyStoreKeyFactory(
                new ClassPathResource(privateKeyName),
                privateKeyPassword.toCharArray()
        );

        KeyPair keyPair = keyStoreKeyFactory.getKeyPair(privateKeyAlias);

        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();

        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID(privateKeyId) // it must be the same
                .build();

        JWKSet jwkSet = new JWKSet(rsaKey);
        return new ImmutableJWKSet<>(jwkSet);

    }


    @Bean
    JwtDecoder jwtDecoder(JWKSource<SecurityContext> jWKSource) {
       return OAuth2AuthorizationServerConfiguration.jwtDecoder(jWKSource);
    }

    @Bean
    AuthorizationServerSettings authorizationServerSettings(@Value("${custom.logout-endpoint}")String customLogoutEndpoint) {
        AuthorizationServerSettings.Builder builder = AuthorizationServerSettings.builder();

        if(StringUtils.hasText(customLogoutEndpoint)){
            builder.tokenRevocationEndpoint(customLogoutEndpoint);
        }

        return builder.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    OAuth2TokenGenerator<OAuth2Token> tokenGenerator(JWKSource<SecurityContext> jWKSource,
                                                     OAuth2TokenCustomizer<JwtEncodingContext> oAuth2TokenCustomizer) {
        JwtGenerator jwtGenerator = new JwtGenerator(new NimbusJwtEncoder(jWKSource));
        jwtGenerator.setJwtCustomizer(oAuth2TokenCustomizer);
        OAuth2AccessTokenGenerator accessTokenGenerator = new OAuth2AccessTokenGenerator();
        OAuth2RefreshTokenGenerator refreshTokenGenerator = new OAuth2RefreshTokenGenerator();

        return new DelegatingOAuth2TokenGenerator(jwtGenerator, accessTokenGenerator, refreshTokenGenerator);
    }


    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwtConverter -> {
            List<String> authorities = jwtConverter.getClaim(AuthConstants.AUTHORITIES);
            return authorities.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toSet());
        });

        return jwtAuthenticationConverter;
    }


    @Bean
    ClientRegistrationRepository clientRegistrationRepository(
            @Value("${oauth2.login.google.client-id}") String googleClientId,
            @Value("${oauth2.login.google.client-secret}") String googleClientSecret) {


        ClientRegistration googleRegistration = CommonOAuth2Provider.GOOGLE
                .getBuilder(AuthConstants.GOOGLE_PROVIDER)
                .clientId(googleClientId)
                .clientSecret(googleClientSecret)
                .build();

        return new InMemoryClientRegistrationRepository(googleRegistration);
    }


    /**
     * Resolves issues with AuthenticationTime when generating token in OAuth2AuthorizationCodeAuthentication Provider during social login
     */
    @Bean
    OAuth2UserService<OidcUserRequest, OidcUser> oidcUserService() {

        OidcUserService delegate = new OidcUserService();

        return userRequest -> {
            OidcUser user = delegate.loadUser(userRequest);
            Set<GrantedAuthority> authorities = new HashSet<>(user.getAuthorities());
            authorities.add(FactorGrantedAuthority.fromFactor(AuthConstants.GOOGLE_PROVIDER));

            return new DefaultOidcUser(
                    authorities,
                    user.getIdToken(),
                    user.getUserInfo(),
                    IdTokenClaimNames.SUB
            );
        };
    }



}
