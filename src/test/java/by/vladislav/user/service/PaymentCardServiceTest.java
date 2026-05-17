package by.vladislav.user.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.YearMonth;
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

import by.vladislav.user.entity.PaymentCard;
import by.vladislav.user.entity.User;
import by.vladislav.user.entity.dto.PaymentCardDto;
import by.vladislav.user.exception.EntityNotFoundException;
import by.vladislav.user.mapper.PaymentCardMapper;
import by.vladislav.user.repository.PaymentCardRepository;
import by.vladislav.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class PaymentCardServiceTest {

  @Mock
  private PaymentCardRepository cardRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private PaymentCardMapper cardMapper;

  @InjectMocks
  private PaymentCardService paymentCardService;

  private PaymentCard card;
  private PaymentCardDto cardDto;
  private User user;

  @BeforeEach
  void setUp() {
    user = User.builder().id(1L).build();

    card = PaymentCard.builder()
        .id(1L)
        .user(user)
        .number(4444555566667777L)
        .holder("VLADISLAV SYMAN")
        .expirationDate(YearMonth.of(2028, 12))
        .isActive(true)
        .build();

    cardDto = new PaymentCardDto(
        1L, 1L, 4444555566667777L, "VLADISLAV SYMAN",
        YearMonth.of(2028, 12), true, Instant.now(), Instant.now());
  }

  @Test
  void create_ShouldReturnPaymentCardDto() {
    when(cardMapper.toEntity(any(PaymentCardDto.class))).thenReturn(card);
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cardRepository.save(any(PaymentCard.class))).thenReturn(card);
    when(cardMapper.toDto(any(PaymentCard.class))).thenReturn(cardDto);

    PaymentCardDto result = paymentCardService.create(cardDto, 1L);

    assertNotNull(result);
    assertEquals(cardDto.number(), result.number());
    assertEquals(user, card.getUser());
    verify(cardRepository, times(1)).save(any(PaymentCard.class));
  }

  @Test
  void create_ShouldThrowException_WhenUserDoesNotExist() {
    when(cardMapper.toEntity(any(PaymentCardDto.class))).thenReturn(card);
    when(userRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(Exception.class, () -> paymentCardService.create(cardDto, 1L));
    verify(cardRepository, never()).save(any(PaymentCard.class));
  }

  @Test
  void findById_ShouldReturnPaymentCardDto_WhenExists() {
    when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
    when(cardMapper.toDto(card)).thenReturn(cardDto);

    PaymentCardDto result = paymentCardService.findById(1L);

    assertNotNull(result);
    assertEquals(1L, result.id());
  }

  @Test
  void findById_ShouldThrowException_WhenDoesNotExist() {
    when(cardRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> paymentCardService.findById(1L));
  }

  @Test
  @SuppressWarnings("unchecked")
  void findAll_ShouldReturnPagedCards_WhenUserExists() {
    Pageable pageable = PageRequest.of(0, 10);
    Page<PaymentCard> cardPage = new PageImpl<>(List.of(card));

    when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    when(cardRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(cardPage);
    when(cardMapper.toDto(any(PaymentCard.class))).thenReturn(cardDto);

    Page<PaymentCardDto> result = paymentCardService.findAll(1L, pageable);

    assertNotNull(result);
    assertEquals(1, result.getTotalElements());
    verify(cardRepository, times(1)).findAll(any(Specification.class), eq(pageable));
  }

  @Test
  void findAll_ShouldThrowException_WhenUserDoesNotExist() {
    Pageable pageable = PageRequest.of(0, 10);
    when(userRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> paymentCardService.findAll(1L, pageable));
  }

  @Test
  void updateById_ShouldReturnUpdatedCardDto() {
    when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
    when(cardMapper.updateEntity(any(PaymentCardDto.class), any(PaymentCard.class))).thenReturn(card);
    when(cardMapper.toDto(any(PaymentCard.class))).thenReturn(cardDto);

    PaymentCardDto result = paymentCardService.updateById(cardDto, 1L);

    assertNotNull(result);
    verify(cardMapper, times(1)).updateEntity(cardDto, card);
  }

  @Test
  void activateById_ShouldSetIsActiveToTrue() {
    card.setIsActive(false);
    when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

    paymentCardService.activateById(1L);

    assertTrue(card.getIsActive());
  }

  @Test
  void deactivateById_ShouldSetIsActiveToFalse() {
    card.setIsActive(true);
    when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

    paymentCardService.deactivateById(1L);

    assertFalse(card.getIsActive());
  }

  @Test
  void deleteById_ShouldDeleteCard_WhenExists() {
    when(cardRepository.existsById(1L)).thenReturn(true);

    paymentCardService.deleteById(1L);

    verify(cardRepository, times(1)).deleteById(1L);
  }

  @Test
  void deleteById_ShouldThrowException_WhenDoesNotExist() {
    when(cardRepository.existsById(1L)).thenReturn(false);

    assertThrows(EntityNotFoundException.class, () -> paymentCardService.deleteById(1L));
    verify(cardRepository, never()).deleteById(anyLong());
  }
}
