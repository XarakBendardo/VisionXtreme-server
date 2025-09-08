package com.example.visionextreme.unit.service;

import com.example.visionextreme.repository.iface.UserRepository;
import com.example.visionextreme.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;
    private final String userName = "existing_user";

    @Test
    public void creteIfDoesntExist_ShouldCallUserExists() {
        when(userRepository.userExists(userName))
                .thenReturn(false);

        userService.createIfDoesntExist(userName);

        verify(userRepository, times(1)).userExists(userName);
    }


    @Test
    public void creteIfDoesntExist_OnNonExistingUser_ShouldCallCreateUser() {
        when(userRepository.userExists(userName))
                .thenReturn(false);

        userService.createIfDoesntExist(userName);

        verify(userRepository, times(1)).createUser(userName);
    }

    @Test
    public void creteIfDoesntExist_OnExistingUser_ShouldCallNotCreateUser() {
        when(userRepository.userExists(userName))
                .thenReturn(true);

        userService.createIfDoesntExist(userName);

        verify(userRepository, never()).createUser(userName);
    }
}
