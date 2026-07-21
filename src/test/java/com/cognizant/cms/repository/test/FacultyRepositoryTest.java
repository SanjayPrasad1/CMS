package com.cognizant.cms.repository.test;

import com.cognizant.cms.entity.College;
import com.cognizant.cms.entity.Department;
import com.cognizant.cms.entity.Faculty;
import com.cognizant.cms.repository.CollegeRepository;
import com.cognizant.cms.repository.DepartmentRepository;
import com.cognizant.cms.repository.FacultyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class FacultyRepositoryTest {

    @Autowired
    private CollegeRepository collegeRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private FacultyRepository facultyRepository;

    @Test
    void addFaculty_withoutDepartment_shouldPersistWithNullDepartmentId() {
        College college = collegeRepository.save(new College("St. Xavier College", "Addr", "Kolkata"));

        Faculty faculty = new Faculty("Dr. A. Sharma", "Professor", "a.sharma@sxc.edu");
        college.addFaculty(faculty);
        Faculty saved = facultyRepository.save(faculty);

        assertNotNull(saved.getId());
        assertEquals(college.getId(), saved.getCollege().getId());
        assertNull(saved.getDepartment());
    }

    @Test
    void findByCollegeId_shouldReturnAllFacultiesInThatCollege() {
        College college = collegeRepository.save(new College("IIT Kharagpur", "Addr", "Kharagpur"));

        Faculty f1 = new Faculty("Dr. S. Iyer", "Professor", "s.iyer@iitkgp.edu");
        Faculty f2 = new Faculty("Dr. N. Rao", "Associate Professor", "n.rao@iitkgp.edu");
        college.addFaculty(f1);
        college.addFaculty(f2);
        facultyRepository.save(f1);
        facultyRepository.save(f2);

        List<Faculty> result = facultyRepository.findByCollege_Id(college.getId());

        assertEquals(2, result.size());
    }

    @Test
    void findByDepartmentName_shouldReturnOnlyAssignedFaculties() {
        College college = collegeRepository.save(new College("Presidency College", "Addr", "Kolkata"));
        Department department = new Department("Physics", "ACTIVE");
        college.addDepartment(department);
        departmentRepository.save(department);

        Faculty assigned = new Faculty("Dr. K. Ghosh", "Professor", "k.ghosh@pc.edu");
        college.addFaculty(assigned);
        assigned.setDepartment(department);
        facultyRepository.save(assigned);

        Faculty unassigned = new Faculty("Ms. T. Roy", "Assistant Professor", "t.roy@pc.edu");
        college.addFaculty(unassigned);
        facultyRepository.save(unassigned);

        List<Faculty> result = facultyRepository.findByDepartment_Name("Physics");

        assertEquals(1, result.size());
        assertEquals("Dr. K. Ghosh", result.get(0).getName());
    }
}