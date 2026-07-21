package com.cognizant.cms.controller.test;

import com.cognizant.cms.controller.CollegeController;
import com.cognizant.cms.dto.CollegeDTO;
import com.cognizant.cms.exception.ResourceNotFoundException;
import com.cognizant.cms.service.test.CollegeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CollegeController.class)
class CollegeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CollegeService collegeService;

    @Test
    void addCollege_withValidBody_shouldReturn201() throws Exception {
        CollegeDTO requestDto = new CollegeDTO(null, "St. Xavier College", "123 MG Road", "Kolkata");
        CollegeDTO responseDto = new CollegeDTO(1L, "St. Xavier College", "123 MG Road", "Kolkata");
        when(collegeService.addCollege(any(CollegeDTO.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/colleges")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("St. Xavier College"));
    }

    @Test
    void addCollege_withBlankName_shouldReturn400() throws Exception {
        CollegeDTO invalidDto = new CollegeDTO(null, "", "123 MG Road", "Kolkata");

        mockMvc.perform(post("/api/colleges")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllColleges_shouldReturn200WithList() throws Exception {
        when(collegeService.getAllColleges()).thenReturn(Arrays.asList(
                new CollegeDTO(1L, "St. Xavier College", "Addr", "Kolkata"),
                new CollegeDTO(2L, "IIT Kharagpur", "Addr", "Kharagpur")
        ));

        mockMvc.perform(get("/api/colleges"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("St. Xavier College"));
    }

    @Test
    void getCollegeById_whenExists_shouldReturn200() throws Exception {
        when(collegeService.getCollegeById(1L))
                .thenReturn(new CollegeDTO(1L, "St. Xavier College", "Addr", "Kolkata"));

        mockMvc.perform(get("/api/colleges/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getCollegeById_whenMissing_shouldReturn404() throws Exception {
        when(collegeService.getCollegeById(99L))
                .thenThrow(new ResourceNotFoundException("College not found with id: 99"));

        mockMvc.perform(get("/api/colleges/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("College not found with id: 99"));
    }

    @Test
    void updateCollegeName_shouldReturn200WithUpdatedName() throws Exception {
        when(collegeService.updateCollegeName(1L, "Renamed College"))
                .thenReturn(new CollegeDTO(1L, "Renamed College", "Addr", "Kolkata"));

        mockMvc.perform(put("/api/colleges/1").param("name", "Renamed College"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Renamed College"));
    }

    @Test
    void deleteCollege_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/colleges/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteCollege_whenMissing_shouldReturn404() throws Exception {
        org.mockito.Mockito.doThrow(new ResourceNotFoundException("College not found with id: 99"))
                .when(collegeService).deleteCollegeById(99L);

        mockMvc.perform(delete("/api/colleges/99"))
                .andExpect(status().isNotFound());
    }
}