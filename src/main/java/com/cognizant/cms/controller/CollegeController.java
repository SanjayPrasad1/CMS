package com.cognizant.cms.controller;

import com.cognizant.cms.dto.CollegeDTO;
import com.cognizant.cms.service.test.CollegeService;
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

/**
 * @RestController = @Controller + @ResponseBody -> every method return value is
 * written directly to the HTTP response body (as JSON or XML), not resolved
 * to a view name.
 *
 * @RequestMapping("/api/colleges") -> base path shared by every endpoint in this class.
 *
 * produces/consumes MediaType.APPLICATION_JSON_VALUE + APPLICATION_XML_VALUE on every
 * mapping is what satisfies the "produce and consume both XML and JSON" requirement:
 * Spring picks JSON or XML based on the client's Accept / Content-Type header
 * (or the `?mediaType=xml` query param, per our content-negotiation config).
 */
@Api(tags = "College Management APIs")
@RestController
@RequestMapping("/api/colleges")
public class CollegeController {

    private final CollegeService collegeService;

    @Autowired
    public CollegeController(CollegeService collegeService) {
        this.collegeService = collegeService;
    }

    @ApiOperation(value = "Add a new College")
    @PostMapping(
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<CollegeDTO> addCollege(@Valid @RequestBody CollegeDTO collegeDTO) {
        CollegeDTO created = collegeService.addCollege(collegeDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @ApiOperation(value = "Retrieve list of all Colleges")
    @GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<List<CollegeDTO>> getAllColleges() {
        return ResponseEntity.ok(collegeService.getAllColleges());
    }

    @ApiOperation(value = "Retrieve a College by its ID")
    @GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<CollegeDTO> getCollegeById(
            @ApiParam(value = "College ID", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(collegeService.getCollegeById(id));
    }

    @ApiOperation(value = "Retrieve a College by its Name")
    @GetMapping(value = "/name/{name}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<CollegeDTO> getCollegeByName(
            @ApiParam(value = "College Name", required = true) @PathVariable String name) {
        return ResponseEntity.ok(collegeService.getCollegeByName(name));
    }

    @ApiOperation(value = "Update a College's name")
    @PutMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public ResponseEntity<CollegeDTO> updateCollegeName(
            @PathVariable Long id,
            @ApiParam(value = "New college name", required = true) @RequestParam String name) {
        return ResponseEntity.ok(collegeService.updateCollegeName(id, name));
    }

    @ApiOperation(value = "Delete a College by its ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCollege(@PathVariable Long id) {
        collegeService.deleteCollegeById(id);
        return ResponseEntity.noContent().build();
    }
}
