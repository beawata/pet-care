package com.beawata.petcare.services;

import com.beawata.petcare.entities.User;
import com.beawata.petcare.factory.Factory;
import com.beawata.petcare.repositories.UserRepository;
import com.beawata.petcare.services.exceptions.ForbiddenException;
import com.beawata.petcare.util.CustomUserUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @InjectMocks
    private AuthService authService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomUserUtil customUserUtil;

    private User tutor;
    private User admin;
    private Long selfId;
    private Long otherId;
    private String nonExistingUsername;

    @BeforeEach
    void setUp() {
        tutor = Factory.createTutor();
        admin = Factory.createAdmin();

        selfId = tutor.getId();
        otherId = tutor.getId() + 99;
        nonExistingUsername = "nonexistingusername";
    }

    @Test
    public void authenticatedShouldReturnUserWhenUserExists(){
        Mockito.when(customUserUtil.getLoggedUsername()).thenReturn(tutor.getEmail());
        Mockito.when(userRepository.findByEmail(tutor.getEmail())).thenReturn(tutor);

        User result = authService.authenticated();

        Assertions.assertNotNull(result);
        Assertions.assertEquals(tutor.getId(), result.getId());
        Assertions.assertEquals(tutor.getEmail(), result.getEmail());
        Mockito.verify(userRepository, Mockito.times(1)).findByEmail(tutor.getEmail());
    }

    @Test
    public void authenticatedShouldThrowUsernameNotFoundExceptionWhenUserDoesNotExist(){
        Mockito.when(customUserUtil.getLoggedUsername()).thenReturn(nonExistingUsername);
        Mockito.when(userRepository.findByEmail(nonExistingUsername)).thenReturn(null);

        Assertions.assertThrows(UsernameNotFoundException.class,
                () -> {
            authService.authenticated();
                });
    }

    @Test
    public void validateSelfOrAdminShouldDoNothingWhenSelfLogged() {
        Mockito.when(customUserUtil.getLoggedUsername()).thenReturn(tutor.getEmail());
        Mockito.when(userRepository.findByEmail(tutor.getEmail())).thenReturn(tutor);

        Assertions.assertDoesNotThrow(() -> {
            authService.validateSelfOrAdmin(selfId);
        });
    }

    @Test
    public void validateSelfOrAdminShouldDoNothingWhenAdminLogged() {
        Mockito.when(customUserUtil.getLoggedUsername()).thenReturn(admin.getEmail());
        Mockito.when(userRepository.findByEmail(admin.getEmail())).thenReturn(admin);

        Assertions.assertDoesNotThrow(() -> {
            authService.validateSelfOrAdmin(otherId);
        });
    }

    @Test
    public void validateSelfOrAdminShouldThrowForbiddenExceptionWhenOtherNonAdminUserLogged() {
        Mockito.when(customUserUtil.getLoggedUsername()).thenReturn(tutor.getEmail());
        Mockito.when(userRepository.findByEmail(tutor.getEmail())).thenReturn(tutor);

        Assertions.assertThrows(ForbiddenException.class, () -> {
            authService.validateSelfOrAdmin(otherId);
        });
    }
}
