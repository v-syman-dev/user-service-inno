package by.vladislav.user.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import by.vladislav.user.entity.User;
import by.vladislav.user.entity.dto.UserDto;
import by.vladislav.user.exception.EntityNotFoundException;
import by.vladislav.user.mapper.UserMapper;
import by.vladislav.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private UserMapper userMapper;

  @InjectMocks
  private UserService userService;

  private User user;
  private UserDto userDto;

  @BeforeEach
  void setUp() {
    user = User.builder()
        .id(1L)
        .name("Vladislav")
        .surname("Syman")
        .email("vladislav@example.com")
        .birthDate(LocalDate.of(2006, 8, 22))
        .isActive(true)
        .build();

    userDto = new UserDto(
        1L, "Vladislav", "Syman", LocalDate.of(2006, 8, 22),
        "vladislav@example.com", true, null, Instant.now(), Instant.now());
  }

  @Test
  void create_ShouldReturnUserDto() {
    when(userMapper.toEntity(any(UserDto.class))).thenReturn(user);
    when(userRepository.save(any(User.class))).thenReturn(user);
    when(userMapper.toDto(any(User.class))).thenReturn(userDto);

    UserDto result = userService.create(userDto);

    assertNotNull(result);
    assertEquals(userDto.name(), result.name());
    verify(userRepository, times(1)).save(any(User.class));
  }

  @Test
  void findById_ShouldReturnUserDto_WhenUserExists() {
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    when(userMapper.toDto(user)).thenReturn(userDto);

    UserDto result = userService.findById(1L);

    assertNotNull(result);
    assertEquals(1L, result.id());
  }

  @Test
  void findById_ShouldThrowException_WhenUserDoesNotExist() {
    when(userRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> userService.findById(1L));
  }

  @Test
  @SuppressWarnings("unchecked")
  void findAll_ShouldReturnPagedUsers() {
    Pageable pageable = PageRequest.of(0, 10);
    Page<User> userPage = new PageImpl<>(List.of(user));

    when(userRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(userPage);
    when(userMapper.toDto(any(User.class))).thenReturn(userDto);

    Page<UserDto> result = userService.findAll("Vladislav", "Syman", pageable);

    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(userRepository, times(1)).findAll(any(Specification.class), eq(pageable));
  }

  @Test
  void updateById_ShouldReturnUpdatedUserDto() {
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    when(userMapper.updateEntity(any(UserDto.class), any(User.class))).thenReturn(user);
    when(userMapper.toDto(any(User.class))).thenReturn(userDto);

    UserDto result = userService.updateById(userDto, 1L);

    assertNotNull(result);
    verify(userMapper, times(1)).updateEntity(userDto, user);
  }

  @Test
  void activateById_ShouldSetIsActiveToTrue() {
    user.setIsActive(false);
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));

    userService.activateById(1L);

    assertTrue(user.getIsActive());
  }

  @Test
  void deactivateById_ShouldSetIsActiveToFalse() {
    user.setIsActive(true);
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));

    userService.deactivateById(1L);

    assertFalse(user.getIsActive());
  }

  @Test
  void deleteById_ShouldDeleteUser_WhenUserExists() {
    when(userRepository.existsById(1L)).thenReturn(true);

    userService.deleteById(1L);

    verify(userRepository, times(1)).deleteById(1L);
  }

  @Test
  void deleteById_ShouldThrowException_WhenUserDoesNotExist() {
    when(userRepository.existsById(1L)).thenReturn(false);

    assertThrows(EntityNotFoundException.class, () -> userService.deleteById(1L));
    verify(userRepository, never()).deleteById(anyLong());
  }
}
