package com.cognizant.cms.controller;

import com.cognizant.cms.dto.FacultyDTO;
import com.cognizant.cms.service.test.FacultyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = "Faculty Management APIs")
@RestController
@RequestMapping("/api/faculties")
public class FacultyController {

    private final FacultyService facultyService;

    @Autowired
    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @ApiOperation(value = "Add a Faculty to a College")
    @PostMapping(
            value = "/college/{collegeId}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<FacultyDTO> addFaculty(
            @PathVariable Long collegeId,
            @Valid @RequestBody FacultyDTO facultyDTO) {
        FacultyDTO created = facultyService.addFacultyToCollege(collegeId, facultyDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @ApiOperation(value = "Get list of Faculties in a College")
    @GetMapping(value = "/college/{collegeId}",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<FacultyDTO>> getFacultiesByCollege(@PathVariable Long collegeId) {
        return ResponseEntity.ok(facultyService.getFacultiesByCollege(collegeId));
    }

    @ApiOperation(value = "Assign a Faculty to a Department")
    @PutMapping(value = "/{facultyId}/department/{departmentId}",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<FacultyDTO> assignFacultyToDepartment(
            @ApiParam(value = "Faculty ID", required = true) @PathVariable Long facultyId,
            @ApiParam(value = "Department ID", required = true) @PathVariable Long departmentId) {
        return ResponseEntity.ok(facultyService.assignFacultyToDepartment(departmentId, facultyId));
    }

    @ApiOperation(value = "Get list of Faculties by Department name")
    @GetMapping(value = "/department-name/{departmentName}",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<FacultyDTO>> getFacultiesByDepartmentName(@PathVariable String departmentName) {
        return ResponseEntity.ok(facultyService.getFacultiesByDepartmentName(departmentName));
    }
}
