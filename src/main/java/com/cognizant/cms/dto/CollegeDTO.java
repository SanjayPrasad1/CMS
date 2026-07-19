package com.cognizant.cms.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * DTO layer: never expose JPA Entities directly on the wire.
 * DTOs decouple the persistence model from the API contract, avoid lazy-loading
 * serialization issues, and let us validate incoming request payloads independently.
 *
 * @ApiModel / @ApiModelProperty -> Swagger 2 annotations that describe this model
 * in the generated Swagger UI documentation.
 */
@ApiModel(description = "Represents a College resource exchanged over the API")
@JacksonXmlRootElement(localName = "College")
public class CollegeDTO {

    @ApiModelProperty(notes = "Auto-generated College ID", example = "1")
    private Long id;

    @NotBlank(message = "College name is required")
    @Size(min = 3, message = "College name must be at least 3 characters")
    @ApiModelProperty(notes = "Name of the College", example = "St. Xavier College", required = true)
    private String name;

    @ApiModelProperty(notes = "Postal address of the College", example = "123 MG Road")
    private String address;

    @ApiModelProperty(notes = "City where the College is located", example = "Kolkata")
    private String city;

    public CollegeDTO() {
    }

    public CollegeDTO(Long id, String name, String address, String city) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.city = city;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
