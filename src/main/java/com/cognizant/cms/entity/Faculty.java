package com.cognizant.cms.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;

/**
 * Entity representing a Faculty member.
 * A Faculty belongs to exactly one College, and OPTIONALLY to one Department
 * (nullable, because a faculty can be added to a college first and assigned
 * to a department later, per the use-case "Assign Faculties in a department").
 */
@Entity
@Table(name = "faculty")
@JacksonXmlRootElement(localName = "Faculty")
public class Faculty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "faculty_id")
    private Long id;

    @NotBlank(message = "Faculty name must not be blank")
    @Column(name = "faculty_name", nullable = false, length = 150)
    private String name;

    @Column(name = "designation", length = 100)
    private String designation;

    @Column(name = "email", length = 150)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "college_id", nullable = false)
    @JsonBackReference(value = "college-faculty")
    private College college;

    /** Nullable: faculty may not yet be assigned to any department. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    @JsonBackReference(value = "department-faculty")
    private Department department;

    public Faculty() {
    }

    public Faculty(String name, String designation, String email) {
        this.name = name;
        this.designation = designation;
        this.email = email;
    }

    // ---- Getters & Setters ----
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

    public College getCollege() {
        return college;
    }

    public void setCollege(College college) {
        this.college = college;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }
}
