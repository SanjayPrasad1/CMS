package com.cognizant.cms.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;

@ApiModel(description = "Represents a Department resource exchanged over the API")
@JacksonXmlRootElement(localName = "Department")
public class DepartmentDTO {

    @ApiModelProperty(notes = "Auto-generated Department ID", example = "1")
    private Long id;

    @NotBlank(message = "Department name is required")
    @ApiModelProperty(notes = "Name of the Department", example = "Computer Science", required = true)
    private String name;

    @ApiModelProperty(notes = "Status of the Department (ACTIVE/INACTIVE)", example = "ACTIVE")
    private String status;

    @ApiModelProperty(notes = "ID of the College this Department belongs to", example = "1")
    private Long collegeId;

    @ApiModelProperty(notes = "Name of the Head Of Department, if assigned", example = "Dr. A. Sharma")
    private String hodName;

    public DepartmentDTO() {
    }

    public DepartmentDTO(Long id, String name, String status, Long collegeId, String hodName) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.collegeId = collegeId;
        this.hodName = hodName;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCollegeId() {
        return collegeId;
    }

    public void setCollegeId(Long collegeId) {
        this.collegeId = collegeId;
    }

    public String getHodName() {
        return hodName;
    }

    public void setHodName(String hodName) {
        this.hodName = hodName;
    }
}
