package by.vladislav.user.specification;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import by.vladislav.user.entity.User;

public class UserSpecification {
  public static Specification<User> hasFirstName(String name) {
    return (root, query, cb) -> StringUtils.hasText(name) ? cb.equal(root.get("name"), name) : cb.conjunction();
  }

  public static Specification<User> hasSurname(String surname) {
    return (root, query, cb) -> StringUtils.hasText(surname) ? cb.equal(root.get("surname"), surname)
        : cb.conjunction();
  }
}
