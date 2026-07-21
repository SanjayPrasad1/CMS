package com.cognizant.cms.repository.test;

import com.cognizant.cms.entity.College;
import com.cognizant.cms.entity.Department;
import com.cognizant.cms.repository.CollegeRepository;
import com.cognizant.cms.repository.DepartmentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class DepartmentRepositoryTest {

    @Autowired
    private CollegeRepository collegeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    void addDepartment_shouldPersistWithCollegeForeignKey() {
        College college = collegeRepository.save(new College("St. Xavier College", "Addr", "Kolkata"));

        Department department = new Department("Computer Science", "ACTIVE");
        college.addDepartment(department);

        Department saved = departmentRepository.save(department);

        assertNotNull(saved.getId());
        assertEquals(college.getId(), saved.getCollege().getId());
    }

    @Test
    void findByCollegeName_shouldReturnAllDepartmentsUnderThatCollege() {
        College college = collegeRepository.save(new College("IIT Kharagpur", "Addr", "Kharagpur"));

        Department dept1 = new Department("Mechanical Engineering", "ACTIVE");
        Department dept2 = new Department("Civil Engineering", "ACTIVE");
        college.addDepartment(dept1);
        college.addDepartment(dept2);
        departmentRepository.save(dept1);
        departmentRepository.save(dept2);

        List<Department> result = departmentRepository.findByCollege_Name("IIT Kharagpur");

        assertEquals(2, result.size());
    }

    @Test
    void findByCollegeName_whenNoDepartments_shouldReturnEmptyList() {
        collegeRepository.save(new College("Empty College", "Addr", "City"));

        List<Department> result = departmentRepository.findByCollege_Name("Empty College");

        assertTrue(result.isEmpty());
    }

    @Test
    void findByName_shouldReturnDepartment() {
        College college = collegeRepository.save(new College("Presidency College", "Addr", "Kolkata"));
        Department department = new Department("Physics", "ACTIVE");
        college.addDepartment(department);
        departmentRepository.save(department);

        Optional<Department> result = departmentRepository.findByName("Physics");

        assertTrue(result.isPresent());
        assertEquals("Presidency College", result.get().getCollege().getName());
    }
}