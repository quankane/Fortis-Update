package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.domain.dto.request.auth.*;
import com.example.haus.domain.dto.request.auth.otp.VerifyOtpRequestDto;
import com.example.haus.domain.dto.response.auth.LoginResponseDto;
import com.example.haus.domain.dto.response.auth.RefreshTokenResponseDto;
import com.example.haus.domain.dto.response.user.UserResponseDto;
import com.example.haus.service.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthenticationService authenticationService;

    @Test
    void login_shouldReturnOk() throws Exception {
        LoginRequestDto request = new LoginRequestDto("user@mail.com", "password");
        Mockito.when(authenticationService.authentication(Mockito.any()))
                .thenReturn(new LoginResponseDto());

        mockMvc.perform(post("/api/v1" + UrlConstant.Auth.LOGIN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void logout_shouldReturnNoContent() throws Exception {
        LogoutRequestDto request = new LogoutRequestDto("refresh-token");

        mockMvc.perform(post("/api/v1" + UrlConstant.Auth.LOGOUT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void refresh_shouldReturnOk() throws Exception {
        RefreshTokenRequestDto request = new RefreshTokenRequestDto("refresh-token");
        Mockito.when(authenticationService.refresh(Mockito.any()))
                .thenReturn(new RefreshTokenResponseDto("newAccess", "newRefresh", "new"));

        mockMvc.perform(post("/api/v1" + UrlConstant.Auth.REFRESH_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void register_shouldReturnCreated() throws Exception {
        RegisterRequestDto request = new RegisterRequestDto("username", "Pass@1234", "first", "last", "user@mail.com");

        mockMvc.perform(post("/api/v1" + UrlConstant.Auth.REGISTER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void verifyOtp_shouldReturnCreated() throws Exception {
        VerifyOtpRequestDto request = new VerifyOtpRequestDto("user@mail.com", "123456");
        Mockito.when(authenticationService.verifyOtpToRegister(Mockito.any()))
                .thenReturn(new UserResponseDto());

        mockMvc.perform(post("/api/v1" + UrlConstant.Auth.VERIFY_OTP)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void forgotPassword_shouldReturnAccepted() throws Exception {
        ForgotPasswordRequestDto request = new ForgotPasswordRequestDto("user@mail.com");

        mockMvc.perform(post("/api/v1" + UrlConstant.Auth.FORGOT_PASSWORD)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted());
    }

    @Test
    void verifyOtpResetPassword_shouldReturnOk() throws Exception {
        VerifyOtpRequestDto request = new VerifyOtpRequestDto("user@mail.com", "123456");
        Mockito.when(authenticationService.verifyOtpToResetPassword(Mockito.any()))
                .thenReturn(true);

        mockMvc.perform(post("/api/v1" + UrlConstant.Auth.VERIFY_OTP_TO_RESET_PASSWORD)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void resetPassword_shouldReturnOk() throws Exception {
        ResetPasswordRequestDto request = new ResetPasswordRequestDto("user@mail.com", "Newpass@123");
        Mockito.when(authenticationService.resetPassword(Mockito.any()))
                .thenReturn(new UserResponseDto());

        mockMvc.perform(post("/api/v1" + UrlConstant.Auth.RESET_PASSWORD)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
