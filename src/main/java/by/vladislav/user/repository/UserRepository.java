package by.vladislav.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import by.vladislav.user.entity.User;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
  @Query(value = "SELECT * FROM users WHERE id = :id", nativeQuery = true)
  public Optional<User> findById(Long id);

}
