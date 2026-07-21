package com.cognizant.cms.repository.test;

import com.cognizant.cms.entity.College;
import com.cognizant.cms.repository.CollegeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CollegeRepositoryTest {

    @Autowired
    private CollegeRepository collegeRepository;

    @Test
    void save_shouldPersistAndGenerateId() {
        College college = new College("St. Xavier College", "123 MG Road", "Kolkata");

        College saved = collegeRepository.save(college);

        assertNotNull(saved.getId());
        assertEquals("St. Xavier College", saved.getName());
    }

    @Test
    void findByName_whenExists_shouldReturnCollege() {
        collegeRepository.save(new College("IIT Kharagpur", "Campus Road", "Kharagpur"));

        Optional<College> result = collegeRepository.findByName("IIT Kharagpur");

        assertTrue(result.isPresent());
        assertEquals("Kharagpur", result.get().getCity());
    }

    @Test
    void findByName_whenMissing_shouldReturnEmpty() {
        Optional<College> result = collegeRepository.findByName("Does Not Exist");

        assertFalse(result.isPresent());
    }

    @Test
    void existsByName_shouldReflectPersistedState() {
        collegeRepository.save(new College("Presidency College", "College Street", "Kolkata"));

        assertTrue(collegeRepository.existsByName("Presidency College"));
        assertFalse(collegeRepository.existsByName("Some Other College"));
    }

    /**
     * Proves @Column(unique = true) on College.name is enforced at the DB level -
     * this is the exact constraint whose violation caused the "unique index or
     * primary key violation" 500 error.
     */
    @Test
    void save_duplicateName_shouldViolateUniqueConstraint() {
        collegeRepository.saveAndFlush(new College("Duplicate College", "Addr 1", "City 1"));

        assertThrows(DataIntegrityViolationException.class,
                () -> collegeRepository.saveAndFlush(new College("Duplicate College", "Addr 2", "City 2")));
    }

    @Test
    void deleteById_shouldRemoveRecord() {
        College saved = collegeRepository.save(new College("Temp College", "Addr", "City"));
        Long id = saved.getId();

        collegeRepository.deleteById(id);

        assertFalse(collegeRepository.findById(id).isPresent());
    }
}