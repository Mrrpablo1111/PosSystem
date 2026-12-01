package com.sh.sh.pos.system.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sh.sh.pos.system.user.dto.UserDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {
	private String accessToken;
	private String refreshToken;
	private String message;
	private String title;
	private UserDTO user;

}
