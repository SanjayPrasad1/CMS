package com.cognizant.cms.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a Department that belongs to exactly one College
 * and contains many Faculties. Also tracks its Head Of Department (HOD).
 */
@Entity
@Table(name = "department")
@JacksonXmlRootElement(localName = "Department")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "department_id")
    private Long id;

    @NotBlank(message = "Department name must not be blank")
    @Column(name = "department_name", nullable = false, length = 150)
    private String name;

    @Column(name = "status", length = 30)
    private String status;

    /**
     * MANY-TO-ONE side of College <-> Department.
     * @JoinColumn creates the actual foreign-key column "college_id" in the "department" table.
     * This is the OWNING side of the relationship.
     *
     * @JsonBackReference stops Jackson from re-serializing the parent College again
     * (breaks the infinite loop with College's @JsonManagedReference).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "college_id", nullable = false)
    @JsonBackReference(value = "college-department")
    private College college;

    /**
     * ONE-TO-MANY: a Department has many Faculties.
     * mappedBy = "department" refers to the field name in Faculty.java that owns the FK.
     */
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    @JsonManagedReference(value = "department-faculty")
    @JacksonXmlElementWrapper(localName = "faculties")
    @JacksonXmlProperty(localName = "faculty")
    private List<Faculty> faculties = new ArrayList<>();

    /**
     * ONE-TO-ONE: the Head of Department is a single Faculty member.
     * A separate join column (hod_id) is used instead of reusing the department-faculty
     * relationship, since an HOD is a special designation, not a membership fact.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hod_id")
    private Faculty hod;

    public Department() {
    }

    public Department(String name, String status) {
        this.name = name;
        this.status = status;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public College getCollege() {
        return college;
    }

    public void setCollege(College college) {
        this.college = college;
    }

    public List<Faculty> getFaculties() {
        return faculties;
    }

    public void setFaculties(List<Faculty> faculties) {
        this.faculties = faculties;
    }

    public Faculty getHod() {
        return hod;
    }

    public void setHod(Faculty hod) {
        this.hod = hod;
    }
}
