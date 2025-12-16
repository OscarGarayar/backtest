package com.bambinos.central.iam.infrastructure.tokens.jwt;

import com.bambinos.central.iam.application.internal.outboundedservices.tokens.TokenService;
import jakarta.servlet.http.HttpServletRequest;


public interface BearerTokenService extends TokenService {
    String getBearerTokenFrom(HttpServletRequest token);
//    String generateToken(Authentication authentication);
}
