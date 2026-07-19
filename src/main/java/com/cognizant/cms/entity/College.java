package com.cognizant.cms.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity class representing a College.
 *
 * @Entity          -> tells Hibernate/JPA that this class maps to a database table.
 * @Table           -> explicitly names the table (best practice: don't rely on default class-name mapping).
 * @JacksonXmlRootElement -> names the root element when this object is serialized to XML
 *                           (e.g. <College>...</College>). Without it Jackson XML uses a default name.
 *
 * ONE-TO-MANY ASSOCIATION:
 * A College has MANY Departments and MANY Faculties.
 * This is the "One" side, so it owns the mappedBy relationship (inverse side).
 */
@Entity
@Table(name = "college")
@JacksonXmlRootElement(localName = "College")
public class College {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-increment primary key, delegated to MySQL
    @Column(name = "college_id")
    private Long id;

    @NotBlank(message = "College name must not be blank")
    @Column(name = "college_name", nullable = false, unique = true, length = 150)
    private String name;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "city", length = 100)
    private String city;

    /**
     * mappedBy = "college" -> Department entity owns the foreign key (college_id column
     * in the department table). This side is the INVERSE side; it does not create a
     * join column of its own.
     *
     * cascade = CascadeType.ALL -> saving/deleting a College cascades to its Departments.
     * orphanRemoval = true      -> removing a Department from this list deletes it from DB.
     * fetch = FetchType.LAZY    -> departments are NOT loaded from DB until accessed
     *                              (best practice for collections, avoids N+1 / huge payloads).
     *
     * @JsonManagedReference + @JsonIgnoreProperties on the child side together prevent
     * infinite recursion (College -> Department -> College -> ...) during JSON/XML serialization.
     */
    @OneToMany(mappedBy = "college", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "college-department")
    @JacksonXmlElementWrapper(localName = "departments")
    @JacksonXmlProperty(localName = "department")
    private List<Department> departments = new ArrayList<>();

    @OneToMany(mappedBy = "college", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "college-faculty")
    @JacksonXmlElementWrapper(localName = "faculties")
    @JacksonXmlProperty(localName = "faculty")
    private List<Faculty> faculties = new ArrayList<>();

    // ---- Constructors ----
    public College() {
        // JPA requires a no-arg constructor
    }

    public College(String name, String address, String city) {
        this.name = name;
        this.address = address;
        this.city = city;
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

    public List<Department> getDepartments() {
        return departments;
    }

    public void setDepartments(List<Department> departments) {
        this.departments = departments;
    }

    public List<Faculty> getFaculties() {
        return faculties;
    }

    public void setFaculties(List<Faculty> faculties) {
        this.faculties = faculties;
    }

    /** Helper method to keep both sides of the association in sync. */
    public void addDepartment(Department department) {
        departments.add(department);
        department.setCollege(this);
    }

    public void addFaculty(Faculty faculty) {
        faculties.add(faculty);
        faculty.setCollege(this);
    }
}
