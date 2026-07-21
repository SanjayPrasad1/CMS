package com.cognizant.cms.service.test;

import com.cognizant.cms.dto.FacultyDTO;

import java.util.List;

public interface FacultyService {

    FacultyDTO addFacultyToCollege(Long collegeId, FacultyDTO facultyDTO);

    List<FacultyDTO> getFacultiesByCollege(Long collegeId);

    FacultyDTO assignFacultyToDepartment(Long departmentId, Long facultyId);

    List<FacultyDTO> getFacultiesByDepartmentName(String departmentName);
}
