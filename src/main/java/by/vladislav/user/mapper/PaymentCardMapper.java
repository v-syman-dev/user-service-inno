package by.vladislav.user.mapper;

import org.springframework.stereotype.Component;

import by.vladislav.user.entity.PaymentCard;
import by.vladislav.user.entity.dto.PaymentCardDto;

@Component
public class PaymentCardMapper {
  public PaymentCardDto toDto(PaymentCard entity) {
    return new PaymentCardDto(
        entity.getId(),
        entity.getUser().getId(),
        entity.getNumber(),
        entity.getHolder(),
        entity.getExpirationDate(),
        entity.getIsActive(),
        entity.getCreatedAt(),
        entity.getUpdatedAt());
  }

  public PaymentCard toEntity(PaymentCardDto dto) {
    return PaymentCard.builder()
        .id(dto.id())
        .holder(dto.holder())
        .user(null)
        .number(dto.number())
        .expirationDate(dto.expirationDate())
        .build();
  }

  public PaymentCard updateEntity(PaymentCardDto dto, PaymentCard entity) {
    if (dto == null || entity == null)
      throw new RuntimeException("NOTFOUND");

    entity.setNumber(dto.number());
    entity.setHolder(dto.holder());
    entity.setExpirationDate(dto.expirationDate());
    entity.setIsActive(dto.isActive());

    return entity;
  }
}
