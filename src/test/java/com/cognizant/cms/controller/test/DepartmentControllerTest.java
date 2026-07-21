package com.cognizant.cms.controller.test;

import com.cognizant.cms.controller.DepartmentController;
import com.cognizant.cms.dto.DepartmentDTO;
import com.cognizant.cms.exception.ResourceNotFoundException;
import com.cognizant.cms.service.test.DepartmentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DepartmentController.class)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DepartmentService departmentService;

    @Test
    void addDepartment_shouldReturn201() throws Exception {
        DepartmentDTO requestDto = new DepartmentDTO(null, "Computer Science", null, null, null);
        DepartmentDTO responseDto = new DepartmentDTO(10L, "Computer Science", "ACTIVE", 1L, null);
        when(departmentService.addDepartmentToCollege(eq(1L), any(DepartmentDTO.class)))
                .thenReturn(responseDto);

        mockMvc.perform(post("/api/departments/college/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void addDepartment_whenCollegeMissing_shouldReturn404() throws Exception {
        DepartmentDTO requestDto = new DepartmentDTO(null, "Computer Science", null, null, null);
        when(departmentService.addDepartmentToCollege(eq(99L), any(DepartmentDTO.class)))
                .thenThrow(new ResourceNotFoundException("College not found with id: 99"));

        mockMvc.perform(post("/api/departments/college/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void getDepartmentsByCollegeName_shouldReturn200WithList() throws Exception {
        when(departmentService.getDepartmentsByCollegeName("St. Xavier College"))
                .thenReturn(Arrays.asList(new DepartmentDTO(10L, "Computer Science", "ACTIVE", 1L, null)));

        mockMvc.perform(get("/api/departments/college-name/St. Xavier College"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Computer Science"));
    }

    @Test
    void assignHod_shouldReturn200WithHodName() throws Exception {
        when(departmentService.assignHod(10L, 100L))
                .thenReturn(new DepartmentDTO(10L, "Computer Science", "ACTIVE", 1L, "Dr. A. Sharma"));

        mockMvc.perform(put("/api/departments/10/hod/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hodName").value("Dr. A. Sharma"));
    }

    @Test
    void getHodName_whenAssigned_shouldReturn200() throws Exception {
        when(departmentService.getHodNameByDepartmentName("Computer Science"))
                .thenReturn("Dr. A. Sharma");

        mockMvc.perform(get("/api/departments/name/Computer Science/hod"))
                .andExpect(status().isOk())
                .andExpect(content().string("\"Dr. A. Sharma\""));
    }

    @Test
    void getHodName_whenNoneAssigned_shouldReturn404() throws Exception {
        when(departmentService.getHodNameByDepartmentName("Computer Science"))
                .thenThrow(new ResourceNotFoundException("No HOD assigned yet for department: Computer Science"));

        mockMvc.perform(get("/api/departments/name/Computer Science/hod"))
                .andExpect(status().isNotFound());
    }
}