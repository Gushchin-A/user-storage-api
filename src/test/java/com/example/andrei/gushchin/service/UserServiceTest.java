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
import com.example.andrei.gushchin.repository.UserRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UserServiceTest {

    private static final String RAYMOND = "Raymond";
    private static final String TERRY = "Terry";
    private static final String ROSA = "Rosa";
    private static final String NEW = "NewName";
    private static final String OLD = "OldName";
    private static final int AGE_52 = 52;
    private static final int AGE_40 = 40;
    private static final int AGE_25 = 25;
    private static final int NEGATIVE_10 = -10;
    private static final int ZERO = 0;

    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserService userService = new UserService(userRepository);

    @Test
    void findAllReturnListFromRepository() {
        // given
        User user1 = new User(UUID.randomUUID(), RAYMOND, AGE_52);
        User user2 = new User(UUID.randomUUID(), TERRY, AGE_40);
        List<User> expected = List.of(user1, user2);
        when(userRepository.findAllByIsDeletedFalse()).thenReturn(expected);

        // when
        List<User> actual = userService.findAll();

        // then
        assertEquals(expected, actual);
        verify(userRepository).findAllByIsDeletedFalse();
    }

    @Test
    void findIdReturnUserFromRepository() {
        // given
        UUID id = UUID.randomUUID();
        User expected = new User(id, RAYMOND, AGE_52);
        when(userRepository.findByIdAndIsDeletedFalse(id)).thenReturn(Optional.of(expected));

        // when
        User actual = userService.findById(id);

        // then
        assertEquals(expected, actual);
        verify(userRepository).findByIdAndIsDeletedFalse(id);
    }

    @Test
    void createUserReturnCreatedUserFromRepository() {
        // given
        CreateUserRequest request = new CreateUserRequest(ROSA, AGE_25);
        when(userRepository.save(any(User.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        // when
        User created = userService.create(request);

        // then
        assertEquals(ROSA, created.getName());
        assertEquals(AGE_25, created.getAge());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUserWithNull() {
        assertThrows(IllegalArgumentException.class, () -> userService.create(null));
        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserWithNameIsBlank() {
        CreateUserRequest request = new CreateUserRequest(" ", AGE_25);
        assertThrows(IllegalArgumentException.class, () -> userService.create(request));
        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserWithAgeIsNull() {
        CreateUserRequest request = new CreateUserRequest(ROSA, null);
        assertThrows(IllegalArgumentException.class, () -> userService.create(request));
        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserWithAgeIsNegativeOrZero() {
        CreateUserRequest request1 = new CreateUserRequest(ROSA, NEGATIVE_10);
        CreateUserRequest request2 = new CreateUserRequest(ROSA, ZERO);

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
        when(userRepository.findByIdAndIsDeletedFalse(id)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> userService.findById(id));
        verify(userRepository).findByIdAndIsDeletedFalse(id);
    }

    @Test
    void updateChangeOnlyTransferredFields() {
        // given
        UUID id = UUID.randomUUID();
        User existing = new User(id, OLD, AGE_25);
        UpdateUserRequest patch = new UpdateUserRequest(NEW, null);

        when(userRepository.findByIdAndIsDeletedFalse(id)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        // when
        User updated = userService.update(id, patch);

        // then
        verify(userRepository).findByIdAndIsDeletedFalse(id);
        verify(userRepository).save(any(User.class));
        assertEquals(id, updated.getId());
        assertEquals(NEW, updated.getName());
        assertEquals(AGE_25, updated.getAge());
    }

    @Test
    void updateUserNotFound() {
        UUID id = UUID.randomUUID();
        UpdateUserRequest patch = new UpdateUserRequest(ROSA, AGE_25);

        when(userRepository.findByIdAndIsDeletedFalse(id)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> userService.update(id, patch));
        verify(userRepository).findByIdAndIsDeletedFalse(id);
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
        User existing = new User(id, ROSA, AGE_25);

        when(userRepository.findByIdAndIsDeletedFalse(id)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        // when
        userService.deleteById(id);

        // then
        verify(userRepository).findByIdAndIsDeletedFalse(id);
        verify(userRepository).save(existing);
    }

    @Test
    void findAllReturnEmptyListWhenRepositoryHasNoUsers() {
        // given
        when(userRepository.findAllByIsDeletedFalse()).thenReturn(List.of());

        // when
        List<User> actual = userService.findAll();

        // then
        assertEquals(List.of(), actual);
        verify(userRepository).findAllByIsDeletedFalse();
    }

    @Test
    void deleteByIdUserNotFound() {
        UUID id = UUID.randomUUID();

        when(userRepository.findByIdAndIsDeletedFalse(id)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> userService.deleteById(id));
        verify(userRepository).findByIdAndIsDeletedFalse(id);
    }

    @Test
    void deleteByIdWhenIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> userService.deleteById(null));

        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserWithNameIsNull() {
        CreateUserRequest request = new CreateUserRequest(null, AGE_25);

        assertThrows(IllegalArgumentException.class, () -> userService.create(request));
        verifyNoInteractions(userRepository);
    }
}
