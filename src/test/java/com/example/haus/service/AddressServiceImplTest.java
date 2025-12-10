package com.example.haus.service;

import com.example.haus.domain.dto.request.address.AddressRequestDto;
import com.example.haus.domain.dto.response.address.AddressResponseDto;
import com.example.haus.domain.entity.address.Address;
import com.example.haus.domain.entity.user.Role;
import com.example.haus.domain.entity.user.User;
import com.example.haus.domain.mapper.AddressMapper;
import com.example.haus.exception.ResourceNotFoundException;
import com.example.haus.repository.AddressRepository;
import com.example.haus.repository.UserRepository;
import com.example.haus.service.impl.AddressServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddressServiceImplTest {

    @Mock
    private AddressMapper addressMapper;
    @Mock
    private AddressRepository addressRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AddressServiceImpl addressService;

    private User user;
    private AddressRequestDto requestDto;
    private Address address;

    @BeforeEach
    void setup() {
        user = User.builder()
                .id("u1")
                .username("user@mail.com")
                .email("user@mail.com")
                .password("Pass@123")
                .role(Role.USER)
                .addresses(new ArrayList<>())
                .isDeleted(false)
                .build();

        requestDto = new AddressRequestDto("Rec", "0987654321", "VN", "HN", "HM", "XP", "Detail");
        address = Address.builder().id(1L).isDeleted(false).build();
    }

    @Test
    void addAddress_shouldMapAndSave() {
        when(userRepository.findByUsernameAndIsDeletedFalse("user@mail.com"))
                .thenReturn(Optional.of(user));
        when(addressMapper.addressRequestDtoToAddress(requestDto)).thenReturn(address);
        when(addressRepository.save(any(Address.class))).thenReturn(address);
        when(addressMapper.addressToAddressResponseDto(any(Address.class)))
                .thenReturn(new AddressResponseDto());

        AddressResponseDto result = addressService.addAddress("user@mail.com", requestDto);

        assertThat(result).isNotNull();
        verify(addressRepository).save(address);
        assertThat(address.getUser()).isEqualTo(user);
    }

    @Test
    void addAddress_shouldThrowWhenUserMissing() {
        when(userRepository.findByUsernameAndIsDeletedFalse("user@mail.com"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> addressService.addAddress("user@mail.com", requestDto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateAddress_shouldUpdateAndSave() {
        when(addressRepository.findByIdAndUserUsernameAndIsDeletedFalse(1L, "user@mail.com"))
                .thenReturn(Optional.of(address));
        when(addressRepository.save(any(Address.class))).thenReturn(address);
        when(addressMapper.addressToAddressResponseDto(address)).thenReturn(new AddressResponseDto());

        AddressResponseDto result = addressService.updateAddress("user@mail.com", 1L, requestDto);

        assertThat(result).isNotNull();
        verify(addressMapper).updateAddressFromDto(requestDto, address);
    }

    @Test
    void getAddressById_shouldReturnResponse() {
        when(addressRepository.findByIdAndIsDeletedFalse(1L))
                .thenReturn(Optional.of(address));
        when(addressMapper.addressToAddressResponseDto(address)).thenReturn(new AddressResponseDto());

        AddressResponseDto result = addressService.getAddressById(1L);
        assertThat(result).isNotNull();
    }

    @Test
    void getAddressesByUser_shouldMapList() {
        when(userRepository.findByUsernameAndIsDeletedFalse("user@mail.com"))
                .thenReturn(Optional.of(user));
        when(addressRepository.getAddressByUserId("u1"))
                .thenReturn(List.of(address));
        when(addressMapper.addressToAddressResponseDto(address))
                .thenReturn(new AddressResponseDto());

        List<AddressResponseDto> result = addressService.getAddressesByUserId("user@mail.com");
        assertThat(result).hasSize(1);
    }

    @Test
    void deleteAddress_shouldSoftDelete() {
        when(addressRepository.findByIdAndUserUsernameAndIsDeletedFalse(1L, "user@mail.com"))
                .thenReturn(Optional.of(address));

        addressService.deleteAddress("user@mail.com", 1L);

        ArgumentCaptor<Address> captor = ArgumentCaptor.forClass(Address.class);
        verify(addressRepository).save(captor.capture());
        assertThat(captor.getValue().getIsDeleted()).isTrue();
    }
}
