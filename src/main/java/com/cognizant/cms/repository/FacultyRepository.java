package com.cognizant.cms.repository;

import com.cognizant.cms.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacultyRepository extends JpaRepository<Faculty, Long> {

    List<Faculty> findByCollege_Id(Long collegeId);

    List<Faculty> findByDepartment_Name(String departmentName);
}
