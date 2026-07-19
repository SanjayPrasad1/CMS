package com.cognizant.cms.service.impl;

import com.cognizant.cms.dto.CollegeDTO;
import com.cognizant.cms.entity.College;
import com.cognizant.cms.exception.ResourceNotFoundException;
import com.cognizant.cms.repository.CollegeRepository;
import com.cognizant.cms.service.CollegeService;
import com.cognizant.cms.util.AppProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Service -> marks this as a Spring-managed Service-layer bean. Semantically
 * signals "business logic lives here" (as opposed to @Component/@Repository).
 *
 * @Transactional -> wraps each public method in a DB transaction managed by
 * Spring; on an unchecked exception the transaction auto-rolls-back.
 */
@Service
public class CollegeServiceImpl implements CollegeService {

    private final CollegeRepository collegeRepository;
    private final AppProperties appProperties;

    /**
     * Constructor injection (preferred over field @Autowired):
     * makes dependencies explicit, final, and easy to unit test with mocks.
     */
    @Autowired
    public CollegeServiceImpl(CollegeRepository collegeRepository, AppProperties appProperties) {
        this.collegeRepository = collegeRepository;
        this.appProperties = appProperties;
    }

    @Override
    @Transactional
    public CollegeDTO addCollege(CollegeDTO collegeDTO) {
        College college = toEntity(collegeDTO);
        College saved = collegeRepository.save(college);
        return toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CollegeDTO> getAllColleges() {
        return collegeRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CollegeDTO getCollegeById(Long id) {
        College college = collegeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(appProperties.collegeNotFoundMessage(id)));
        return toDTO(college);
    }

    @Override
    @Transactional(readOnly = true)
    public CollegeDTO getCollegeByName(String name) {
        College college = collegeRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("College not found with name: " + name));
        return toDTO(college);
    }

    @Override
    @Transactional
    public CollegeDTO updateCollegeName(Long id, String newName) {
        College college = collegeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(appProperties.collegeNotFoundMessage(id)));
        college.setName(newName);
        // No explicit save() call needed inside a @Transactional method:
        // Hibernate's dirty-checking auto-flushes the change at commit time.
        return toDTO(college);
    }

    @Override
    @Transactional
    public void deleteCollegeById(Long id) {
        if (!collegeRepository.existsById(id)) {
            throw new ResourceNotFoundException(appProperties.collegeNotFoundMessage(id));
        }
        collegeRepository.deleteById(id);
    }

    // ---- Entity <-> DTO mapping helpers ----

    private College toEntity(CollegeDTO dto) {
        College college = new College();
        college.setName(dto.getName());
        college.setAddress(dto.getAddress());
        college.setCity(dto.getCity());
        return college;
    }

    private CollegeDTO toDTO(College college) {
        return new CollegeDTO(college.getId(), college.getName(), college.getAddress(), college.getCity());
    }
}
