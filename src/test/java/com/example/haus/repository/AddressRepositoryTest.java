package com.example.haus.repository;

import com.example.haus.domain.entity.address.Address;
import com.example.haus.domain.entity.user.Role;
import com.example.haus.domain.entity.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class AddressRepositoryTest {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private User persistUser() {
        User user = User.builder()
                .username("user@mail.com")
                .password("Pass@123")
                .email("user@mail.com")
                .role(Role.USER)
                .build();
        return userRepository.save(user);
    }

    private Address persistAddress(User user, boolean deleted) {
        Address address = Address.builder()
                .recipientName("Rec")
                .phoneNumber("0987")
                .country("VN")
                .city("HN")
                .district("HM")
                .commune("XP")
                .detailAddress("Detail")
                .isDeleted(deleted)
                .user(user)
                .build();
        return addressRepository.save(address);
    }

    @Test
    void findByIdAndIsDeletedFalse_shouldReturnActiveAddress() {
        User user = persistUser();
        Address address = persistAddress(user, false);

        Optional<Address> found = addressRepository.findByIdAndIsDeletedFalse(address.getId());
        assertThat(found).isPresent();
    }

    @Test
    void getAddressByUserId_shouldReturnList() {
        User user = persistUser();
        Address address = persistAddress(user, false);

        List<Address> addresses = addressRepository.getAddressByUserId(user.getId());
        assertThat(addresses).hasSize(1);
    }

    @Test
    void findByIdAndUserUsername_shouldRespectDeletedFlag() {
        User user = persistUser();
        Address active = persistAddress(user, false);
        Address deleted = persistAddress(user, true);

        Optional<Address> foundActive = addressRepository.findByIdAndUserUsernameAndIsDeletedFalse(active.getId(), user.getUsername());
        Optional<Address> foundDeleted = addressRepository.findByIdAndUserUsernameAndIsDeletedFalse(deleted.getId(), user.getUsername());

        assertThat(foundActive).isPresent();
        assertThat(foundDeleted).isEmpty();
    }
}
