package com.cognizant.cms.service.test;

import com.cognizant.cms.FacultyServiceImpl;
import com.cognizant.cms.dto.FacultyDTO;
import com.cognizant.cms.entity.College;
import com.cognizant.cms.entity.Department;
import com.cognizant.cms.entity.Faculty;
import com.cognizant.cms.exception.ResourceNotFoundException;
import com.cognizant.cms.repository.CollegeRepository;
import com.cognizant.cms.repository.DepartmentRepository;
import com.cognizant.cms.repository.FacultyRepository;
import com.cognizant.cms.util.AppProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FacultyServiceImplTest {

    @Mock
    private FacultyRepository facultyRepository;
    @Mock
    private CollegeRepository collegeRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private AppProperties appProperties;

    @InjectMocks
    private FacultyServiceImpl facultyService;

    private College college;
    private Department department;
    private Faculty faculty;

    @BeforeEach
    void setUp() {
        college = new College("St. Xavier College", "123 MG Road", "Kolkata");
        college.setId(1L);

        department = new Department("Computer Science", "ACTIVE");
        department.setId(10L);
        department.setCollege(college);

        faculty = new Faculty("Dr. A. Sharma", "Professor", "a.sharma@sxc.edu");
        faculty.setId(100L);
        faculty.setCollege(college);
    }

    @Test
    void addFacultyToCollege_shouldLinkToCollegeAndSave() {
        when(collegeRepository.findById(1L)).thenReturn(Optional.of(college));
        when(facultyRepository.save(any(Faculty.class))).thenAnswer(inv -> inv.getArgument(0));

        FacultyDTO dto = new FacultyDTO(null, "Ms. P. Das", null, "p.das@sxc.edu", null, null);
        FacultyDTO result = facultyService.addFacultyToCollege(1L, dto);

        assertEquals("Ms. P. Das", result.getName());
        assertEquals(1L, result.getCollegeId());
    }

    @Test
    void addFacultyToCollege_whenCollegeMissing_shouldThrow() {
        when(collegeRepository.findById(99L)).thenReturn(Optional.empty());
        when(appProperties.collegeNotFoundMessage(99L)).thenReturn("College not found with id: 99");

        FacultyDTO dto = new FacultyDTO(null, "Ms. P. Das", null, "p.das@sxc.edu", null, null);

        assertThrows(ResourceNotFoundException.class,
                () -> facultyService.addFacultyToCollege(99L, dto));
    }

    @Test
    void getFacultiesByCollege_whenCollegeExists_shouldReturnList() {
        when(collegeRepository.existsById(1L)).thenReturn(true);
        when(facultyRepository.findByCollege_Id(1L)).thenReturn(Arrays.asList(faculty));

        List<FacultyDTO> result = facultyService.getFacultiesByCollege(1L);

        assertEquals(1, result.size());
        assertEquals("Dr. A. Sharma", result.get(0).getName());
    }

    @Test
    void getFacultiesByCollege_whenCollegeMissing_shouldThrow() {
        when(collegeRepository.existsById(99L)).thenReturn(false);
        when(appProperties.collegeNotFoundMessage(99L)).thenReturn("College not found with id: 99");

        assertThrows(ResourceNotFoundException.class,
                () -> facultyService.getFacultiesByCollege(99L));
    }

    @Test
    void assignFacultyToDepartment_whenBothExist_shouldLinkAndSave() {
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department));
        when(facultyRepository.findById(100L)).thenReturn(Optional.of(faculty));
        when(facultyRepository.save(faculty)).thenReturn(faculty);

        FacultyDTO result = facultyService.assignFacultyToDepartment(10L, 100L);

        assertEquals(10L, result.getDepartmentId());
        assertEquals(department, faculty.getDepartment());
    }

    @Test
    void assignFacultyToDepartment_whenDepartmentMissing_shouldThrow() {
        when(departmentRepository.findById(999L)).thenReturn(Optional.empty());
        when(appProperties.departmentNotFoundMessage(999L)).thenReturn("Department not found with id: 999");

        assertThrows(ResourceNotFoundException.class,
                () -> facultyService.assignFacultyToDepartment(999L, 100L));
    }

    @Test
    void assignFacultyToDepartment_whenFacultyMissing_shouldThrow() {
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department));
        when(facultyRepository.findById(999L)).thenReturn(Optional.empty());
        when(appProperties.facultyNotFoundMessage(999L)).thenReturn("Faculty not found with id: 999");

        assertThrows(ResourceNotFoundException.class,
                () -> facultyService.assignFacultyToDepartment(10L, 999L));
    }

    @Test
    void getFacultiesByDepartmentName_whenFound_shouldReturnList() {
        when(facultyRepository.findByDepartment_Name("Computer Science")).thenReturn(Arrays.asList(faculty));

        List<FacultyDTO> result = facultyService.getFacultiesByDepartmentName("Computer Science");

        assertEquals(1, result.size());
        assertEquals("Dr. A. Sharma", result.get(0).getName());
    }

    @Test
    void getFacultiesByDepartmentName_whenEmpty_shouldThrow() {
        when(facultyRepository.findByDepartment_Name("Unknown Dept")).thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class,
                () -> facultyService.getFacultiesByDepartmentName("Unknown Dept"));
    }
}