package com.cognizant.cms.service.impl;

import com.cognizant.cms.dto.DepartmentDTO;
import com.cognizant.cms.entity.College;
import com.cognizant.cms.entity.Department;
import com.cognizant.cms.entity.Faculty;
import com.cognizant.cms.exception.ResourceNotFoundException;
import com.cognizant.cms.repository.CollegeRepository;
import com.cognizant.cms.repository.DepartmentRepository;
import com.cognizant.cms.repository.FacultyRepository;
import com.cognizant.cms.service.DepartmentService;
import com.cognizant.cms.util.AppProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final CollegeRepository collegeRepository;
    private final FacultyRepository facultyRepository;
    private final AppProperties appProperties;

    @Autowired
    public DepartmentServiceImpl(DepartmentRepository departmentRepository,
                                  CollegeRepository collegeRepository,
                                  FacultyRepository facultyRepository,
                                  AppProperties appProperties) {
        this.departmentRepository = departmentRepository;
        this.collegeRepository = collegeRepository;
        this.facultyRepository = facultyRepository;
        this.appProperties = appProperties;
    }

    @Override
    @Transactional
    public DepartmentDTO addDepartmentToCollege(Long collegeId, DepartmentDTO departmentDTO) {
        College college = collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResourceNotFoundException(appProperties.collegeNotFoundMessage(collegeId)));

        Department department = new Department();
        department.setName(departmentDTO.getName());
        // Falls back to the @Value-driven default status when the caller doesn't specify one
        department.setStatus(departmentDTO.getStatus() != null
                ? departmentDTO.getStatus()
                : appProperties.getDepartmentDefaultStatus());

        // Helper method keeps both sides of the bidirectional association in sync
        college.addDepartment(department);

        Department saved = departmentRepository.save(department);
        return toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentDTO> getDepartmentsByCollegeName(String collegeName) {
        List<Department> departments = departmentRepository.findByCollege_Name(collegeName);
        if (departments.isEmpty()) {
            throw new ResourceNotFoundException("No departments found for college name: " + collegeName);
        }
        return departments.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DepartmentDTO assignHod(Long departmentId, Long facultyId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException(appProperties.departmentNotFoundMessage(departmentId)));
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException(appProperties.facultyNotFoundMessage(facultyId)));

        department.setHod(faculty);
        return toDTO(department);
    }

    @Override
    @Transactional(readOnly = true)
    public String getHodNameByDepartmentName(String departmentName) {
        Department department = departmentRepository.findByName(departmentName)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with name: " + departmentName));
        if (department.getHod() == null) {
            throw new ResourceNotFoundException("No HOD assigned yet for department: " + departmentName);
        }
        return department.getHod().getName();
    }

    private DepartmentDTO toDTO(Department department) {
        return new DepartmentDTO(
                department.getId(),
                department.getName(),
                department.getStatus(),
                department.getCollege() != null ? department.getCollege().getId() : null,
                department.getHod() != null ? department.getHod().getName() : null
        );
    }
}
