package com.codingshuttle.youtube.hospitalManagement.security;

import com.codingshuttle.youtube.hospitalManagement.dto.LoginResponseDto;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.stream.Collectors;

import org.springframework.web.util.UriComponentsBuilder;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final AuthService authService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal(); // Oauth2 object is inside principal class or object

        String registrationId = token.getAuthorizedClientRegistrationId();

        ResponseEntity<LoginResponseDto> loginResponse = authService.handleOAuth2LoginRequest(oAuth2User,
                registrationId); 

        LoginResponseDto loginResponseDto = loginResponse.getBody();
        if(loginResponseDto == null) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "OAuth2 login failed");
            return;
        }

        String roles = loginResponseDto.getRoles() == null ? "" :
                loginResponseDto.getRoles()
                        .stream()
                        .map(Enum::name)
                        .collect(Collectors.joining(","));

        String redirectUrl = UriComponentsBuilder.fromPath("/pages/auth/oauth-callback.html")
                .queryParam("token", loginResponseDto.getJwt())
                .queryParam("userId", loginResponseDto.getUserId())
                .queryParam("username", loginResponseDto.getUsername())
                .queryParam("roles", roles)
                .build()
                .encode()
                .toUriString();

        response.sendRedirect(redirectUrl);
    }
}
