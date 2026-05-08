package com.example.andrei.gushchin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.andrei.gushchin.dto.CreateUserRequest;
import com.example.andrei.gushchin.dto.UpdateUserRequest;
import com.example.andrei.gushchin.entity.User;
import com.example.andrei.gushchin.exception.UserNotFoundException;
import com.example.andrei.gushchin.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserServiceTest {
    private final UserRepository userRepository = mock(UserRepository.class);
    private final OutboxService outboxService = mock(OutboxService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final UserService userService = new UserService(userRepository, outboxService, objectMapper);

    @Test
    void findAllReturnListFromRepository() {
        // given
        UUID id1 = UUID.randomUUID();
        User user1 = new User("Raymond", 52);
        user1.setId(id1);

        UUID id2 = UUID.randomUUID();
        User user2 = new User("Terry", 40);
        user2.setId(id2);

        List<User> expected = List.of(user1, user2);
        when(userRepository.findAllByDeletedFalse()).thenReturn(expected);

        // when
        List<User> actual = userService.findAll();

        // then
        assertEquals(expected, actual);
        verify(userRepository).findAllByDeletedFalse();
    }

    @Test
    void findIdReturnUserFromRepository() {
        // given
        UUID id = UUID.randomUUID();
        User expected = new User("Raymond", 52);
        expected.setId(id);
        when(userRepository.findByIdAndDeletedFalse(id)).thenReturn(Optional.of(expected));

        // when
        User actual = userService.findById(id);

        // then
        assertEquals(expected, actual);
        verify(userRepository).findByIdAndDeletedFalse(id);
    }

    @Test
    void createUserReturnCreatedUserFromRepository() {
        // given
        CreateUserRequest request = new CreateUserRequest("Rosa", 25);
        when(userRepository.save(any(User.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        // when
        User created = userService.create(request);

        // then
        assertEquals("Rosa", created.getName());
        assertEquals(25, created.getAge());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUserWithNull() {
        assertThrows(IllegalArgumentException.class, () -> userService.create(null));
        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserWithNameIsBlank() {
        CreateUserRequest request = new CreateUserRequest(" ", 25);
        assertThrows(IllegalArgumentException.class, () -> userService.create(request));
        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserWithAgeIsNull() {
        CreateUserRequest request = new CreateUserRequest("Rosa", null);
        assertThrows(IllegalArgumentException.class, () -> userService.create(request));
        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserWithAgeIsNegativeOrZero() {
        CreateUserRequest request1 = new CreateUserRequest("Rosa", -10);
        CreateUserRequest request2 = new CreateUserRequest("Rosa", 0);

        assertThrows(IllegalArgumentException.class, () -> userService.create(request1));
        assertThrows(IllegalArgumentException.class, () -> userService.create(request2));
        verifyNoInteractions(userRepository);
    }

    @Test
    void findByIdWithIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> userService.findById(null));
        verifyNoInteractions(userRepository);
    }

    @Test
    void findByIdWhenUserNotFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findByIdAndDeletedFalse(id)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.findById(id));
        verify(userRepository).findByIdAndDeletedFalse(id);
    }

    @Test
    void updateChangeOnlyTransferredFields() {
        // given
        UUID id = UUID.randomUUID();
        User existing = new User("OldName", 25);
        existing.setId(id);
        UpdateUserRequest patch = new UpdateUserRequest("NewName", null);

        when(userRepository.findByIdAndDeletedFalse(id)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        // when
        User updated = userService.update(id, patch);

        // then
        verify(userRepository).findByIdAndDeletedFalse(id);
        verify(userRepository).save(any(User.class));
        assertEquals(id, updated.getId());
        assertEquals("NewName", updated.getName());
        assertEquals(25, updated.getAge());
    }

    @Test
    void updateUserNotFound() {
        UUID id = UUID.randomUUID();
        UpdateUserRequest patch = new UpdateUserRequest("Rosa", 25);

        when(userRepository.findByIdAndDeletedFalse(id)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> userService.update(id, patch));
        verify(userRepository).findByIdAndDeletedFalse(id);
    }

    @Test
    void updateWhenPatchIsEmpty() {
        UUID id = UUID.randomUUID();
        UpdateUserRequest patch = new UpdateUserRequest(null, null);

        assertThrows(IllegalArgumentException.class, () -> userService.update(id, patch));
        verifyNoInteractions(userRepository);
    }

    @Test
    void deleteByIdCallRepositoryWhenUserDeleted() {
        // given
        UUID id = UUID.randomUUID();
        User existing = new User("Rosa", 25);
        existing.setId(id);

        when(userRepository.findByIdAndDeletedFalse(id)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        // when
        userService.deleteById(id);

        // then
        verify(userRepository).findByIdAndDeletedFalse(id);
        verify(userRepository).save(existing);
    }

    @Test
    void findAllReturnEmptyListWhenRepositoryHasNoUsers() {
        // given
        when(userRepository.findAllByDeletedFalse()).thenReturn(List.of());

        // when
        List<User> actual = userService.findAll();

        // then
        assertEquals(List.of(), actual);
        verify(userRepository).findAllByDeletedFalse();
    }

    @Test
    void deleteByIdUserNotFound() {
        UUID id = UUID.randomUUID();

        when(userRepository.findByIdAndDeletedFalse(id)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.deleteById(id));
        verify(userRepository).findByIdAndDeletedFalse(id);
    }

    @Test
    void deleteByIdWhenIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> userService.deleteById(null));

        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserWithNameIsNull() {
        CreateUserRequest request = new CreateUserRequest(null, 25);

        assertThrows(IllegalArgumentException.class, () -> userService.create(request));
        verifyNoInteractions(userRepository);
    }
}
