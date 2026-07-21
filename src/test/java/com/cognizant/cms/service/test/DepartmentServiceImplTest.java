package com.cognizant.cms.service.test;

import com.cognizant.cms.DepartmentServiceImpl;
import com.cognizant.cms.dto.DepartmentDTO;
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
class DepartmentServiceImplTest {

    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private CollegeRepository collegeRepository;
    @Mock
    private FacultyRepository facultyRepository;
    @Mock
    private AppProperties appProperties;

    @InjectMocks
    private DepartmentServiceImpl departmentService;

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
    void addDepartmentToCollege_shouldLinkToCollegeAndSave() {
        when(collegeRepository.findById(1L)).thenReturn(Optional.of(college));
        when(departmentRepository.save(any(Department.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DepartmentDTO dto = new DepartmentDTO(null, "Electronics", null, null, null);
        DepartmentDTO result = departmentService.addDepartmentToCollege(1L, dto);

        assertEquals("Electronics", result.getName());
        assertEquals(1, college.getDepartments().size());
        assertEquals("Electronics", college.getDepartments().get(0).getName());
    }

    @Test
    void addDepartmentToCollege_whenCollegeMissing_shouldThrow() {
        when(collegeRepository.findById(99L)).thenReturn(Optional.empty());
        when(appProperties.collegeNotFoundMessage(99L)).thenReturn("College not found with id: 99");

        DepartmentDTO dto = new DepartmentDTO(null, "Electronics", null, null, null);

        assertThrows(ResourceNotFoundException.class,
                () -> departmentService.addDepartmentToCollege(99L, dto));
    }

    @Test
    void getDepartmentsByCollegeName_whenFound_shouldReturnList() {
        when(departmentRepository.findByCollege_Name("St. Xavier College"))
                .thenReturn(Arrays.asList(department));

        List<DepartmentDTO> result = departmentService.getDepartmentsByCollegeName("St. Xavier College");

        assertEquals(1, result.size());
        assertEquals("Computer Science", result.get(0).getName());
    }

    @Test
    void getDepartmentsByCollegeName_whenEmpty_shouldThrow() {
        when(departmentRepository.findByCollege_Name("Unknown College"))
                .thenReturn(Collections.emptyList());

        assertThrows(ResourceNotFoundException.class,
                () -> departmentService.getDepartmentsByCollegeName("Unknown College"));
    }

    @Test
    void assignHod_whenBothExist_shouldSetHodAndReturnDTO() {
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department));
        when(facultyRepository.findById(100L)).thenReturn(Optional.of(faculty));

        DepartmentDTO result = departmentService.assignHod(10L, 100L);

        assertEquals("Dr. A. Sharma", result.getHodName());
        assertEquals(faculty, department.getHod());
    }

    @Test
    void assignHod_whenDepartmentMissing_shouldThrow() {
        when(departmentRepository.findById(999L)).thenReturn(Optional.empty());
        when(appProperties.departmentNotFoundMessage(999L)).thenReturn("Department not found with id: 999");

        assertThrows(ResourceNotFoundException.class,
                () -> departmentService.assignHod(999L, 100L));
    }

    @Test
    void assignHod_whenFacultyMissing_shouldThrow() {
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department));
        when(facultyRepository.findById(999L)).thenReturn(Optional.empty());
        when(appProperties.facultyNotFoundMessage(999L)).thenReturn("Faculty not found with id: 999");

        assertThrows(ResourceNotFoundException.class,
                () -> departmentService.assignHod(10L, 999L));
    }

    @Test
    void getHodNameByDepartmentName_whenHodAssigned_shouldReturnName() {
        department.setHod(faculty);
        when(departmentRepository.findByName("Computer Science")).thenReturn(Optional.of(department));

        String hodName = departmentService.getHodNameByDepartmentName("Computer Science");

        assertEquals("Dr. A. Sharma", hodName);
    }

    @Test
    void getHodNameByDepartmentName_whenNoHodYet_shouldThrow() {
        when(departmentRepository.findByName("Computer Science")).thenReturn(Optional.of(department));

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> departmentService.getHodNameByDepartmentName("Computer Science"));
        assertTrue(ex.getMessage().contains("No HOD assigned"));
    }

    @Test
    void getHodNameByDepartmentName_whenDepartmentMissing_shouldThrow() {
        when(departmentRepository.findByName("Unknown Dept")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> departmentService.getHodNameByDepartmentName("Unknown Dept"));
    }
}