package by.vladislav.user.entity;

import java.time.Instant;
import java.time.YearMonth;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import by.vladislav.user.converter.YearMonthDateConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cards", indexes = {
    @Index(name = "idx_card_user_id", columnList = "user_id"),
    @Index(name = "idx_card_number", columnList = "number")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentCard {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "card_seq")
  @SequenceGenerator(name = "card_seq", sequenceName = "card_sequence", initialValue = 1, allocationSize = 50)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "user_id")
  private User user;

  @Column(nullable = false)
  private Long number;

  @Column(nullable = false)
  private String holder;

  @Convert(converter = YearMonthDateConverter.class)
  @Column(nullable = false, name = "expiration_date")
  private YearMonth expirationDate;

  @Builder.Default
  @Column(nullable = false, name = "is_active")
  private Boolean isActive = true;

  @CreatedDate
  @Column(name = "created_at", updatable = false)
  private Instant createdAt;

  @LastModifiedDate
  @Column(name = "updated_at")
  private Instant updatedAt;
}
