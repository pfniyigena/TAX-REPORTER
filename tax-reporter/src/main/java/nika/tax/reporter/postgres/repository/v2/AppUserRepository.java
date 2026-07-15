package nika.tax.reporter.postgres.repository.v2;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import nika.tax.reporter.postgres.domain.v2.AppUser;


public interface AppUserRepository extends JpaRepository<AppUser, UUID>, JpaSpecificationExecutor<AppUser>  {
    Optional<AppUser> findByUsername(String username);
    boolean existsByUsername(String username);
    @Query("select u from AppUser u left join fetch u.accessibleCustomers where u.id = :id")
    Optional<AppUser> findByIdWithAccessibleCustomers(UUID id);
    
}