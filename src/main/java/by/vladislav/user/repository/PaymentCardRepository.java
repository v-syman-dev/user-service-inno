package by.vladislav.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import by.vladislav.user.entity.PaymentCard;

public interface PaymentCardRepository extends JpaRepository<PaymentCard, Long>, JpaSpecificationExecutor<PaymentCard> {
  @Query("SELECT c FROM PaymentCard c WHERE c.id = :id")
  public Optional<PaymentCard> findById(Long id);
}
