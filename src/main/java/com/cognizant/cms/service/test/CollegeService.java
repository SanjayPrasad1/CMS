package com.cognizant.cms.service.test;

import com.cognizant.cms.dto.CollegeDTO;

import java.util.List;

/**
 * Service layer contract for College operations.
 * Programming to an interface lets Controllers depend on abstraction, not
 * implementation - improves testability (can mock this interface) and
 * allows swapping implementations without touching callers.
 */
public interface CollegeService {

    CollegeDTO addCollege(CollegeDTO collegeDTO);

    List<CollegeDTO> getAllColleges();

    CollegeDTO getCollegeById(Long id);

    CollegeDTO getCollegeByName(String name);

    CollegeDTO updateCollegeName(Long id, String newName);

    void deleteCollegeById(Long id);
}
