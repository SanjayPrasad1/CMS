package com.cognizant.cms.controller.test;

import com.cognizant.cms.controller.FacultyController;
import com.cognizant.cms.dto.FacultyDTO;
import com.cognizant.cms.exception.ResourceNotFoundException;
import com.cognizant.cms.service.test.FacultyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FacultyController.class)
class FacultyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FacultyService facultyService;

    @Test
    void addFaculty_withValidBody_shouldReturn201() throws Exception {
        FacultyDTO requestDto = new FacultyDTO(null, "Dr. A. Sharma", "Professor", "a.sharma@sxc.edu", null, null);
        FacultyDTO responseDto = new FacultyDTO(100L, "Dr. A. Sharma", "Professor", "a.sharma@sxc.edu", 1L, null);
        when(facultyService.addFacultyToCollege(eq(1L), any(FacultyDTO.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/faculties/college/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.collegeId").value(1));
    }

    @Test
    void addFaculty_withInvalidEmail_shouldReturn400() throws Exception {
        FacultyDTO invalidDto = new FacultyDTO(null, "Dr. A. Sharma", "Professor", "not-an-email", null, null);

        mockMvc.perform(post("/api/faculties/college/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getFacultiesByCollege_shouldReturn200WithList() throws Exception {
        when(facultyService.getFacultiesByCollege(1L)).thenReturn(Arrays.asList(
                new FacultyDTO(100L, "Dr. A. Sharma", "Professor", "a.sharma@sxc.edu", 1L, null)
        ));

        mockMvc.perform(get("/api/faculties/college/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Dr. A. Sharma"));
    }

    @Test
    void assignFacultyToDepartment_shouldReturn200WithDepartmentId() throws Exception {
        when(facultyService.assignFacultyToDepartment(10L, 100L)).thenReturn(
                new FacultyDTO(100L, "Dr. A. Sharma", "Professor", "a.sharma@sxc.edu", 1L, 10L)
        );

        mockMvc.perform(put("/api/faculties/100/department/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departmentId").value(10));
    }

    @Test
    void assignFacultyToDepartment_whenFacultyMissing_shouldReturn404() throws Exception {
        when(facultyService.assignFacultyToDepartment(10L, 999L))
                .thenThrow(new ResourceNotFoundException("Faculty not found with id: 999"));

        mockMvc.perform(put("/api/faculties/999/department/10"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getFacultiesByDepartmentName_shouldReturn200WithList() throws Exception {
        when(facultyService.getFacultiesByDepartmentName("Computer Science")).thenReturn(Arrays.asList(
                new FacultyDTO(100L, "Dr. A. Sharma", "Professor", "a.sharma@sxc.edu", 1L, 10L)
        ));

        mockMvc.perform(get("/api/faculties/department-name/Computer Science"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].departmentId").value(10));
    }

    @Test
    void getFacultiesByDepartmentName_whenEmpty_shouldReturn404() throws Exception {
        when(facultyService.getFacultiesByDepartmentName("Unknown Dept"))
                .thenThrow(new ResourceNotFoundException("No faculties found for department name: Unknown Dept"));

        mockMvc.perform(get("/api/faculties/department-name/Unknown Dept"))
                .andExpect(status().isNotFound());
    }
}