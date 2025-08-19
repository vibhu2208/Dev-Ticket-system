package com.ticketing.repository;

import com.ticketing.model.Role;
import com.ticketing.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByRole(Role role);
    List<User> findByRoleAndActiveTrue(Role role);
    List<User> findByActiveTrue();
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    long countByRole(Role role);
    long countByActiveTrue();
    long countByActiveFalse();
    
    @Query("SELECT u FROM User u WHERE " +
           "(:search IS NULL OR :search = '' OR " +
           "  u.username LIKE CONCAT('%', :search, '%') OR " +
           "  u.fullName LIKE CONCAT('%', :search, '%') OR " +
           "  UPPER(u.username) LIKE UPPER(CONCAT('%', :search, '%')) OR " +
           "  UPPER(u.fullName) LIKE UPPER(CONCAT('%', :search, '%'))" +
           ") AND " +
           "(:role IS NULL OR u.role = :role) AND " +
           "(:active IS NULL OR u.active = :active)")
    Page<User> searchUsers(@Param("search") String search,
                          @Param("role") Role role,
                          @Param("active") Boolean active,
                          Pageable pageable);
}