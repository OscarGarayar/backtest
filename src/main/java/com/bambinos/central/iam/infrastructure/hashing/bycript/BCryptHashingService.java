package com.bambinos.central.iam.infrastructure.hashing.bycript;

import com.bambinos.central.iam.application.internal.outboundedservices.hashing.HashingService;
import org.springframework.security.crypto.password.PasswordEncoder;

public interface BCryptHashingService extends HashingService, PasswordEncoder {
}
