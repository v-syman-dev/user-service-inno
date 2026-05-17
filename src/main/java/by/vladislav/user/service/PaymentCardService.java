package by.vladislav.user.service;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import by.vladislav.user.entity.PaymentCard;
import by.vladislav.user.entity.User;
import by.vladislav.user.entity.dto.PaymentCardDto;
import by.vladislav.user.exception.EntityNotFoundException;
import by.vladislav.user.mapper.PaymentCardMapper;
import by.vladislav.user.repository.PaymentCardRepository;
import by.vladislav.user.repository.UserRepository;
import by.vladislav.user.specification.PaymentCardSpecification;
import lombok.RequiredArgsConstructor;

@CacheConfig(cacheNames = "cards")
@RequiredArgsConstructor
@Service
public class PaymentCardService {
  private final PaymentCardRepository cardRepository;
  private final UserRepository userRepository;
  private final PaymentCardMapper cardMapper;

  @Transactional
  public PaymentCardDto create(PaymentCardDto dto, Long userId) {
    PaymentCard newEntity = cardMapper.toEntity(dto);

    User user = userRepository.findById(userId).orElseThrow();

    newEntity.setUser(user);

    PaymentCard savedEntity = cardRepository.save(newEntity);

    return cardMapper.toDto(savedEntity);
  }

  @Cacheable(key = "#id")
  @Transactional(readOnly = true)
  public PaymentCardDto findById(Long id) {
    PaymentCard entity = cardRepository.findById(id).orElseThrow(
        () -> new EntityNotFoundException("Payment card", "id", id));

    return cardMapper.toDto(entity);
  }

  @Transactional(readOnly = true)
  public Page<PaymentCardDto> findAll(Long userId, Pageable pageable) {

    User user = userRepository.findById(userId).orElseThrow(
        () -> new EntityNotFoundException("User", "id", userId));

    Specification<PaymentCard> specification = Specification.where(PaymentCardSpecification.hasUserId(user));

    Page<PaymentCard> page = cardRepository.findAll(specification, pageable);

    return page.map(cardMapper::toDto);
  }

  @CachePut(key = "#id")
  @Transactional
  public PaymentCardDto updateById(PaymentCardDto dto, Long id) {
    PaymentCard entity = cardRepository.findById(id).orElseThrow(
        () -> new EntityNotFoundException("Payment card", "id", id));

    PaymentCard updatedEntity = cardMapper.updateEntity(dto, entity);

    return cardMapper.toDto(updatedEntity);
  }

  @Transactional
  public void activateById(Long id) {
    PaymentCard entity = cardRepository.findById(id).orElseThrow(
        () -> new EntityNotFoundException("Payment card", "id", id));

    entity.setIsActive(true);
  }

  @Transactional
  public void deactivateById(Long id) {
    PaymentCard entity = cardRepository.findById(id).orElseThrow(
        () -> new EntityNotFoundException("Payment card", "id", id));

    entity.setIsActive(false);
  }

  @Transactional
  @CacheEvict(key = "#id")
  public void deleteById(Long id) {
    if (!cardRepository.existsById(id)) {
      throw new EntityNotFoundException("Payment card", "id", id);
    }

    cardRepository.deleteById(id);
  }
}
