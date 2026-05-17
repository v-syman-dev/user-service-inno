package by.vladislav.user.service;

import java.time.Instant;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import by.vladislav.user.entity.User;
import by.vladislav.user.entity.dto.UserDto;
import by.vladislav.user.exception.EntityNotFoundException;
import by.vladislav.user.mapper.UserMapper;
import by.vladislav.user.repository.UserRepository;
import by.vladislav.user.specification.UserSpecification;
import lombok.RequiredArgsConstructor;

@CacheConfig(cacheNames = "users")
@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository userRepository;
  private final UserMapper userMapper;

  @Transactional
  public UserDto create(UserDto dto) {
    User newEntity = userMapper.toEntity(dto);

    newEntity.setCreatedAt(Instant.now());
    newEntity.setUpdatedAt(Instant.now());

    User savedEntity = userRepository.save(newEntity);

    return userMapper.toDto(savedEntity);
  }

  @Cacheable(key = "#id")
  @Transactional(readOnly = true)
  public UserDto findById(Long id) {
    User entity = userRepository.findById(id).orElseThrow(
        () -> new EntityNotFoundException("User", "id", id));

    return userMapper.toDto(entity);
  }

  @Transactional(readOnly = true)
  public Page<UserDto> findAll(String name, String surname, Pageable pageable) {
    Specification<User> specification = Specification.where(UserSpecification.hasFirstName(name))
        .and(UserSpecification.hasSurname(surname));

    Page<User> page = userRepository.findAll(specification, pageable);

    return page.map(userMapper::toDto);
  }

  @CachePut(key = "#id")
  @Transactional
  public UserDto updateById(UserDto dto, Long id) {
    User user = userRepository.findById(id).orElseThrow(
        () -> new EntityNotFoundException("User", "id", id));

    User updatedUser = userMapper.updateEntity(dto, user);

    return userMapper.toDto(updatedUser);
  }

  @Transactional
  public Boolean activateById(Long id) {
    User entity = userRepository.findById(id).orElseThrow(
        () -> new EntityNotFoundException("User", "id", id));

    entity.setIsActive(true);
    return true;
  }

  @Transactional
  public void deactivateById(Long id) {
    User entity = userRepository.findById(id).orElseThrow(
        () -> new EntityNotFoundException("User", "id", id));

    entity.setIsActive(false);
  }

  @CacheEvict(key = "#id")
  @Transactional
  public void deleteById(Long id) {
    if (!userRepository.existsById(id)) {
      throw new EntityNotFoundException("User", "id", id);
    }

    userRepository.deleteById(id);
  }
}
