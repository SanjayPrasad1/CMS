package com.cognizant.cms.repository;

import com.cognizant.cms.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    // Derived query traversing the association: Department.college.name
    List<Department> findByCollege_Name(String collegeName);

    Optional<Department> findByName(String name);

    boolean existsByNameAndCollege_Id(String name, Long collegeId);
}
