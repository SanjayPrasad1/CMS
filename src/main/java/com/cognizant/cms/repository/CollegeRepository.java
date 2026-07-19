package com.cognizant.cms.repository;

import com.cognizant.cms.entity.College;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository layer for College.
 * @Repository marks this as a Spring-managed bean specialized in data access;
 * Spring also translates any JDBC/Hibernate exceptions thrown here into
 * Spring's unified DataAccessException hierarchy.
 *
 * Extending JpaRepository<College, Long> gives us, for free (no implementation needed):
 * save(), findById(), findAll(), deleteById(), etc. Hibernate 5 is the JPA
 * provider working underneath these calls.
 *
 * findByName(...) is a "derived query method" - Spring Data parses the method
 * name and builds the SQL/HQL automatically.
 */
@Repository
public interface CollegeRepository extends JpaRepository<College, Long> {

    Optional<College> findByName(String name);

    boolean existsByName(String name);
}
