package com.cognizant.cms.service.test;

import com.cognizant.cms.CollegeServiceImpl;
import com.cognizant.cms.dto.CollegeDTO;
import com.cognizant.cms.entity.College;
import com.cognizant.cms.exception.ResourceNotFoundException;
import com.cognizant.cms.repository.CollegeRepository;
import com.cognizant.cms.util.AppProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CollegeServiceImplTest {

    @Mock
    private CollegeRepository collegeRepository;

    @Mock
    private AppProperties appProperties;

    @InjectMocks
    private CollegeServiceImpl collegeService;

    private College college;
    private CollegeDTO collegeDTO;

    @BeforeEach
    void setUp() {
        college = new College("St. Xavier College", "123 MG Road", "Kolkata");
        college.setId(1L);

        collegeDTO = new CollegeDTO(null, "St. Xavier College", "123 MG Road", "Kolkata");
    }

    @Test
    void addCollege_shouldSaveAndReturnDTO() {
        when(collegeRepository.save(any(College.class))).thenReturn(college);

        CollegeDTO result = collegeService.addCollege(collegeDTO);

        assertEquals(1L, result.getId());
        assertEquals("St. Xavier College", result.getName());
        verify(collegeRepository, times(1)).save(any(College.class));
    }

    @Test
    void getAllColleges_shouldReturnMappedList() {
        College college2 = new College("IIT Kharagpur", "Campus Road", "Kharagpur");
        college2.setId(2L);
        when(collegeRepository.findAll()).thenReturn(Arrays.asList(college, college2));

        List<CollegeDTO> result = collegeService.getAllColleges();

        assertEquals(2, result.size());
        assertEquals("St. Xavier College", result.get(0).getName());
        assertEquals("IIT Kharagpur", result.get(1).getName());
    }

    @Test
    void getCollegeById_whenExists_shouldReturnDTO() {
        when(collegeRepository.findById(1L)).thenReturn(Optional.of(college));

        CollegeDTO result = collegeService.getCollegeById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Kolkata", result.getCity());
    }

    @Test
    void getCollegeById_whenMissing_shouldThrowResourceNotFound() {
        when(collegeRepository.findById(99L)).thenReturn(Optional.empty());
        when(appProperties.collegeNotFoundMessage(99L)).thenReturn("College not found with id: 99");

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
                () -> collegeService.getCollegeById(99L));
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void getCollegeByName_whenExists_shouldReturnDTO() {
        when(collegeRepository.findByName("St. Xavier College")).thenReturn(Optional.of(college));

        CollegeDTO result = collegeService.getCollegeByName("St. Xavier College");

        assertEquals("St. Xavier College", result.getName());
    }

    @Test
    void getCollegeByName_whenMissing_shouldThrowResourceNotFound() {
        when(collegeRepository.findByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> collegeService.getCollegeByName("Unknown"));
    }

    @Test
    void updateCollegeName_whenExists_shouldUpdateAndReturnDTO() {
        when(collegeRepository.findById(1L)).thenReturn(Optional.of(college));

        CollegeDTO result = collegeService.updateCollegeName(1L, "Renamed College");

        assertEquals("Renamed College", result.getName());
        assertEquals("Renamed College", college.getName());
        verify(collegeRepository, never()).save(any(College.class));
    }

    @Test
    void updateCollegeName_whenMissing_shouldThrowResourceNotFound() {
        when(collegeRepository.findById(99L)).thenReturn(Optional.empty());
        when(appProperties.collegeNotFoundMessage(99L)).thenReturn("College not found with id: 99");

        assertThrows(ResourceNotFoundException.class,
                () -> collegeService.updateCollegeName(99L, "New Name"));
    }

    @Test
    void deleteCollegeById_whenExists_shouldCallRepositoryDelete() {
        when(collegeRepository.existsById(1L)).thenReturn(true);

        collegeService.deleteCollegeById(1L);

        verify(collegeRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteCollegeById_whenMissing_shouldThrowAndNeverDelete() {
        when(collegeRepository.existsById(99L)).thenReturn(false);
        when(appProperties.collegeNotFoundMessage(99L)).thenReturn("College not found with id: 99");

        assertThrows(ResourceNotFoundException.class,
                () -> collegeService.deleteCollegeById(99L));

        verify(collegeRepository, never()).deleteById(anyLong());
    }
}