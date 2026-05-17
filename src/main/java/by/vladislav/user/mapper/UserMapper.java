package by.vladislav.user.mapper;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import by.vladislav.user.entity.PaymentCard;
import by.vladislav.user.entity.User;
import by.vladislav.user.entity.dto.PaymentCardDto;
import by.vladislav.user.entity.dto.UserDto;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class UserMapper {
  private final PaymentCardMapper cardMapper;

  public User toEntity(UserDto dto) {
    User user = User.builder()
        .id(dto.id())
        .name(dto.name())
        .surname(dto.surname())
        .email(dto.email())
        .birthDate(dto.birthDate())
        .build();

    if (dto.cards() != null) {
      Set<PaymentCard> cards = dto.cards().stream()
          .map(cardDto -> {
            PaymentCard card = cardMapper.toEntity(cardDto);
            card.setUser(user);
            return card;
          })
          .collect(Collectors.toSet());
      user.setCards(cards);
    }

    return user;
  }

  public User updateEntity(UserDto dto, User entity) {
    if (dto == null || entity == null)
      throw new NullPointerException("UserDto or User entity are null");

    entity.setName(dto.name());
    entity.setSurname(dto.surname());
    entity.setEmail(dto.email());
    entity.setBirthDate(dto.birthDate());
    entity.setIsActive(dto.isActive());

    if (dto.cards() != null) {
      entity.getCards().clear();

      for (PaymentCardDto cardDto : dto.cards()) {
        PaymentCard newCard = cardMapper.toEntity(cardDto);
        newCard.setUser(entity);
        entity.getCards().add(newCard);
      }
    }

    return entity;
  }

  public UserDto toDto(User entity) {
    return new UserDto(
        entity.getId(),
        entity.getName(),
        entity.getSurname(),
        entity.getBirthDate(),
        entity.getEmail(),
        entity.getIsActive(),
        entity.getCards() != null ? entity.getCards().stream()
            .map(cardMapper::toDto)
            .collect(Collectors.toSet()) : Collections.emptySet(),
        entity.getCreatedAt(),
        entity.getUpdatedAt());
  }
}
