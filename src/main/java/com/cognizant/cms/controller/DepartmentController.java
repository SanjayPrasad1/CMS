package com.cognizant.cms.controller;

import com.cognizant.cms.dto.DepartmentDTO;
import com.cognizant.cms.service.test.DepartmentService;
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

@Api(tags = "Department Management APIs")
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    @Autowired
    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @ApiOperation(value = "Add a Department to a College")
    @PostMapping(
            value = "/college/{collegeId}",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<DepartmentDTO> addDepartment(
            @PathVariable Long collegeId,
            @Valid @RequestBody DepartmentDTO departmentDTO) {
        DepartmentDTO created = departmentService.addDepartmentToCollege(collegeId, departmentDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @ApiOperation(value = "Get list of Departments by College name")
    @GetMapping(value = "/college-name/{collegeName}",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<DepartmentDTO>> getDepartmentsByCollegeName(@PathVariable String collegeName) {
        return ResponseEntity.ok(departmentService.getDepartmentsByCollegeName(collegeName));
    }

    @ApiOperation(value = "Assign the HOD (Head Of Department) using a Faculty ID")
    @PutMapping(value = "/{departmentId}/hod/{facultyId}",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<DepartmentDTO> assignHod(
            @ApiParam(value = "Department ID", required = true) @PathVariable Long departmentId,
            @ApiParam(value = "Faculty ID to make HOD", required = true) @PathVariable Long facultyId) {
        return ResponseEntity.ok(departmentService.assignHod(departmentId, facultyId));
    }

    @ApiOperation(value = "Get the HOD name of a Department by Department name")
    @GetMapping(value = "/name/{departmentName}/hod",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<String> getHodName(@PathVariable String departmentName) {
        return ResponseEntity.ok(departmentService.getHodNameByDepartmentName(departmentName));
    }
}
