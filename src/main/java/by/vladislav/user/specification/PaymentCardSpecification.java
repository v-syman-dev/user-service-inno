package by.vladislav.user.specification;

import org.springframework.data.jpa.domain.Specification;

import by.vladislav.user.entity.PaymentCard;
import by.vladislav.user.entity.User;

public class PaymentCardSpecification {
  public static Specification<PaymentCard> hasUserId(User user) {
    return (root, query, cb) -> user != null ? cb.equal(root.get("user"), user)
        : cb.conjunction();
  }
}
