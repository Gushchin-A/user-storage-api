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
import com.example.andrei.gushchin.model.UserEntity;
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
        UserEntity user1 = new UserEntity(UUID.randomUUID(), RAYMOND, AGE_52);
        UserEntity user2 = new UserEntity(UUID.randomUUID(), TERRY, AGE_40);
        List<UserEntity> expected = List.of(user1, user2);
        when(userRepository.findAll()).thenReturn(expected);

        // when
        List<UserEntity> actual = userService.findAll();

        // then
        assertEquals(expected, actual);
        verify(userRepository).findAll();
    }

    @Test
    void findIdReturnUserFromRepository() {
        // given
        UUID id = UUID.randomUUID();
        UserEntity expected = new UserEntity(id, RAYMOND, AGE_52);
        when(userRepository.findById(id)).thenReturn(Optional.of(expected));

        // when
        UserEntity actual = userService.findById(id);

        // then
        assertEquals(expected, actual);
        verify(userRepository).findById(id);
    }

    @Test
    void createUserReturnCreatedUserFromRepository() {
        // given
        CreateUserRequest request = new CreateUserRequest(ROSA, AGE_25);
        when(userRepository.save(any(UserEntity.class)))
                .thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        // when
        UserEntity created = userService.create(request);

        // then
        assertEquals(ROSA, created.getName());
        assertEquals(AGE_25, created.getAge());
        verify(userRepository).save(any(UserEntity.class));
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
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> userService.findById(id));
        verify(userRepository).findById(id);
    }

    @Test
    void updateChangeOnlyTransferredFields() {
        // given
        UUID id = UUID.randomUUID();
        UserEntity existing = new UserEntity(id, OLD, AGE_25);
        UpdateUserRequest patch = new UpdateUserRequest(NEW, null);

        when(userRepository.findById(id)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(UserEntity.class)))
                .thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        // when
        UserEntity updated = userService.update(id, patch);

        // then
        verify(userRepository).findById(id);
        verify(userRepository).save(any(UserEntity.class));
        assertEquals(id, updated.getId());
        assertEquals(NEW, updated.getName());
        assertEquals(AGE_25, updated.getAge());
    }

    @Test
    void updateUserNotFound() {
        UUID id = UUID.randomUUID();
        UpdateUserRequest patch = new UpdateUserRequest(ROSA, AGE_25);

        when(userRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> userService.update(id, patch));
        verify(userRepository).findById(id);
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
        UUID id = UUID.randomUUID();
        when(userRepository.existsById(id)).thenReturn(true);

        userService.deleteById(id);

        verify(userRepository).deleteById(id);
    }

    @Test
    void deleteByIdUserNotFound() {
        UUID id = UUID.randomUUID();

        when(userRepository.existsById(id)).thenReturn(false);
        assertThrows(NoSuchElementException.class, () -> userService.deleteById(id));
        verify(userRepository).existsById(id);
    }

    @Test
    void deleteByIdWhenIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> userService.deleteById(null));

        verifyNoInteractions(userRepository);
    }
}
