package vn.edu.doanhnguyen.securedocs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.doanhnguyen.securedocs.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByUsername(String username);
    Optional<User> findByUsername(String username);
}
