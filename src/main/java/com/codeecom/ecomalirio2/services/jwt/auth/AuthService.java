package com.codeecom.ecomalirio2.services.jwt.auth;

import com.codeecom.ecomalirio2.dto.SignupRequest;
import com.codeecom.ecomalirio2.dto.UserDto;

public interface AuthService {

    UserDto createUser(SignupRequest signupRequest);

    Boolean hasUserWithEmail(String email);

}
