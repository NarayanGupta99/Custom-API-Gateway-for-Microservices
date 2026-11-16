package com.ryan.gatekeeper.API_management_service.dto.responseDto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
public class LoginResponse {  //it must return jwt token

    private String token;
    private String tokenType;
    private Long expiresInSeconds;
    private String role;
    private Long organisationId;

}
