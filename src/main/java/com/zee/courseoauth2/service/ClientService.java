package com.zee.courseoauth2.service;


import com.zee.courseoauth2.datatype.ErrorCodeConstants;
import com.zee.courseoauth2.dto.ClientResponse;
import com.zee.courseoauth2.entity.Client;
import com.zee.courseoauth2.exception.CustomOAuth2AuthenticationException;
import com.zee.courseoauth2.oauth2errorhandler.CustomOAuth2Error;
import com.zee.courseoauth2.repository.ClientRepository;
import com.zee.courseoauth2.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @dev : Ezekiel Eromosei
 * @date : 13 Dec, 2026
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientService {
    public static final String AUDIENCE_CACHE_KEY = "AUDIENCE_CACHE_KEY_";

    private final ClientRepository clientRepository;
    private final CacheUtil cacheUtil;


    public List<String> getAudiencesByClientId(String clientId){
        List<String> cachedAudience = cacheUtil.getDataList(AUDIENCE_CACHE_KEY + clientId, String.class);
        if(cachedAudience != null && !cachedAudience.isEmpty()){
            return cachedAudience;
        }


        Optional<Client> optionalClient = clientRepository.findByClientId(clientId);
        if(optionalClient.isEmpty()){
            log.info("Invalid client with clientId: {}", clientId);
            throw new CustomOAuth2AuthenticationException(new CustomOAuth2Error(ErrorCodeConstants.INVALID_CLIENT, HttpStatus.UNAUTHORIZED));
        }

        List<String> audiences = Arrays.asList(optionalClient.get().getAudience().split(","));
        cacheUtil.cacheGenericData(AUDIENCE_CACHE_KEY + clientId, audiences, false, 24, TimeUnit.HOURS);
        return audiences;
    }

    public ClientResponse getAllClients(){
        return new ClientResponse(
                clientRepository.findAll()
                        .stream()
                        .map(client ->
                                ClientResponse.ClientDto.builder()
                                        .clientId(client.getClientId())
                                        .clientName(client.getClientName())
                                        .authenticationMethods(
                                                new ArrayList<>(
                                                        StringUtils.commaDelimitedListToSet(client.getClientAuthenticationMethods())
                                                )
                                        )
                                        .grantTypes(
                                                new ArrayList<>(
                                                        StringUtils.commaDelimitedListToSet(client.getAuthorizationGrantTypes())
                                                )
                                        )
                                        .redirectUris(
                                                new ArrayList<>(
                                                        StringUtils.commaDelimitedListToSet(client.getRedirectUris())
                                                )
                                        )
                                        .postLogoutRedirectUris(
                                                new ArrayList<>(
                                                        StringUtils.commaDelimitedListToSet(client.getPostLogoutRedirectUris())
                                                )
                                        )
                                        .scopes(
                                                new ArrayList<>(
                                                        StringUtils.commaDelimitedListToSet(client.getScopes())
                                                )
                                        )
                                        .accessTokenTtL(client.getAccessTokenTimeToLiveInMinutes())
                                        .refreshTokenTtl(client.getRefreshTokenTimeToLiveInMinutes())
                                        .requiresProofKey(client.isRequiresProofKey())
                                        .audience(
                                                new ArrayList<>(
                                                        StringUtils.commaDelimitedListToSet(client.getAudience())
                                                )
                                        )
                                        .build()
                                )
                        .toList()
        );
    }

}
