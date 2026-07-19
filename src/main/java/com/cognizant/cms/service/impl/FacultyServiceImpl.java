package com.cognizant.cms.service.impl;

import com.cognizant.cms.dto.FacultyDTO;
import com.cognizant.cms.entity.College;
import com.cognizant.cms.entity.Department;
import com.cognizant.cms.entity.Faculty;
import com.cognizant.cms.exception.ResourceNotFoundException;
import com.cognizant.cms.repository.CollegeRepository;
import com.cognizant.cms.repository.DepartmentRepository;
import com.cognizant.cms.repository.FacultyRepository;
import com.cognizant.cms.service.FacultyService;
import com.cognizant.cms.util.AppProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FacultyServiceImpl implements FacultyService {

    private final FacultyRepository facultyRepository;
    private final CollegeRepository collegeRepository;
    private final DepartmentRepository departmentRepository;
    private final AppProperties appProperties;

    @Autowired
    public FacultyServiceImpl(FacultyRepository facultyRepository,
                               CollegeRepository collegeRepository,
                               DepartmentRepository departmentRepository,
                               AppProperties appProperties) {
        this.facultyRepository = facultyRepository;
        this.collegeRepository = collegeRepository;
        this.departmentRepository = departmentRepository;
        this.appProperties = appProperties;
    }

    @Override
    @Transactional
    public FacultyDTO addFacultyToCollege(Long collegeId, FacultyDTO facultyDTO) {
        College college = collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResourceNotFoundException(appProperties.collegeNotFoundMessage(collegeId)));

        Faculty faculty = new Faculty();
        faculty.setName(facultyDTO.getName());
        faculty.setEmail(facultyDTO.getEmail());
        // Falls back to the @Value-driven default designation
        faculty.setDesignation(facultyDTO.getDesignation() != null
                ? facultyDTO.getDesignation()
                : appProperties.getFacultyDefaultDesignation());

        college.addFaculty(faculty);

        Faculty saved = facultyRepository.save(faculty);
        return toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacultyDTO> getFacultiesByCollege(Long collegeId) {
        if (!collegeRepository.existsById(collegeId)) {
            throw new ResourceNotFoundException(appProperties.collegeNotFoundMessage(collegeId));
        }
        return facultyRepository.findByCollege_Id(collegeId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public FacultyDTO assignFacultyToDepartment(Long departmentId, Long facultyId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException(appProperties.departmentNotFoundMessage(departmentId)));
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException(appProperties.facultyNotFoundMessage(facultyId)));

        faculty.setDepartment(department);
        Faculty saved = facultyRepository.save(faculty);
        return toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacultyDTO> getFacultiesByDepartmentName(String departmentName) {
        List<Faculty> faculties = facultyRepository.findByDepartment_Name(departmentName);
        if (faculties.isEmpty()) {
            throw new ResourceNotFoundException("No faculties found for department name: " + departmentName);
        }
        return faculties.stream().map(this::toDTO).collect(Collectors.toList());
    }

    private FacultyDTO toDTO(Faculty faculty) {
        return new FacultyDTO(
                faculty.getId(),
                faculty.getName(),
                faculty.getDesignation(),
                faculty.getEmail(),
                faculty.getCollege() != null ? faculty.getCollege().getId() : null,
                faculty.getDepartment() != null ? faculty.getDepartment().getId() : null
        );
    }
}
