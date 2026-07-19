package com.cognizant.cms.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@ApiModel(description = "Represents a Faculty resource exchanged over the API")
@JacksonXmlRootElement(localName = "Faculty")
public class FacultyDTO {

    @ApiModelProperty(notes = "Auto-generated Faculty ID", example = "1")
    private Long id;

    @NotBlank(message = "Faculty name is required")
    @ApiModelProperty(notes = "Full name of the Faculty", example = "Dr. A. Sharma", required = true)
    private String name;

    @ApiModelProperty(notes = "Designation, e.g. Professor / Assistant Professor", example = "Professor")
    private String designation;

    @Email(message = "Email should be valid")
    @ApiModelProperty(notes = "Official email address", example = "a.sharma@college.edu")
    private String email;

    @ApiModelProperty(notes = "ID of the College this Faculty belongs to", example = "1")
    private Long collegeId;

    @ApiModelProperty(notes = "ID of the Department this Faculty is assigned to (nullable)", example = "1")
    private Long departmentId;

    public FacultyDTO() {
    }

    public FacultyDTO(Long id, String name, String designation, String email, Long collegeId, Long departmentId) {
        this.id = id;
        this.name = name;
        this.designation = designation;
        this.email = email;
        this.collegeId = collegeId;
        this.departmentId = departmentId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getCollegeId() {
        return collegeId;
    }

    public void setCollegeId(Long collegeId) {
        this.collegeId = collegeId;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }
}
