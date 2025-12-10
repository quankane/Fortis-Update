package com.example.haus.controller;

import com.example.haus.constant.UrlConstant;
import com.example.haus.domain.dto.request.address.AddressRequestDto;
import com.example.haus.domain.dto.response.address.AddressResponseDto;
import com.example.haus.service.AddressService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AddressController.class)
@AutoConfigureMockMvc(addFilters = false)
class AddressControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AddressService addressService;

    private AddressRequestDto sampleRequest() {
        return new AddressRequestDto(
                "Recipient",
                "0987654321",
                "VN",
                "HN",
                "HM",
                "XP",
                "Detail"
        );
    }

    @Test
    void addAddress_shouldReturnOk() throws Exception {
        Mockito.when(addressService.addAddress(Mockito.eq("user@mail.com"), Mockito.any()))
                .thenReturn(new AddressResponseDto());

        mockMvc.perform(post("/api/v1" + UrlConstant.Address.ADD_ADDRESS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void getAddressById_shouldReturnOk() throws Exception {
        Mockito.when(addressService.getAddressById(1L)).thenReturn(new AddressResponseDto());

        mockMvc.perform(get("/api/v1" + UrlConstant.Address.GET_ADDRESS, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void getAddressesByUser_shouldReturnOk() throws Exception {
        Mockito.when(addressService.getAddressesByUserId("user@mail.com"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1" + UrlConstant.Address.GET_ADDRESSES_BY_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void updateAddress_shouldReturnOk() throws Exception {
        Mockito.when(addressService.updateAddress(Mockito.eq("user@mail.com"), Mockito.eq(1L), Mockito.any()))
                .thenReturn(new AddressResponseDto());

        mockMvc.perform(put("/api/v1" + UrlConstant.Address.UPDATE_ADDRESS, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", notNullValue()));
    }

    @Test
    void deleteAddress_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1" + UrlConstant.Address.DELETE_ADDRESS, 1L))
                .andExpect(status().isOk());
    }
}
