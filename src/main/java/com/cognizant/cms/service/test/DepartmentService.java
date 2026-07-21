package com.cognizant.cms.service.test;

import com.cognizant.cms.dto.DepartmentDTO;

import java.util.List;

public interface DepartmentService {

    DepartmentDTO addDepartmentToCollege(Long collegeId, DepartmentDTO departmentDTO);

    List<DepartmentDTO> getDepartmentsByCollegeName(String collegeName);

    DepartmentDTO assignHod(Long departmentId, Long facultyId);

    String getHodNameByDepartmentName(String departmentName);
}
