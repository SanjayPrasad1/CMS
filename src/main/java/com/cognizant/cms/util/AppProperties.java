package com.cognizant.cms.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Utility/Helper class that centralizes every hard-coded value pulled from
 * application.properties via @Value. Rather than sprinkling @Value across
 * every Service, we inject this single bean wherever those constants are needed -
 * this keeps property access in one place (single responsibility) and makes
 * the values easy to find/change/test.
 *
 * @Value("${property.key}")          -> injects a plain property
 * @Value("${property.key:default}")  -> injects a property with a fallback default
 */
@Component
public class AppProperties {

    @Value("${app.name}")
    private String appName;

    @Value("${app.version}")
    private String appVersion;

    @Value("${app.default.page.size:10}")
    private int defaultPageSize;

    @Value("${app.college.min-name-length:3}")
    private int collegeMinNameLength;

    @Value("${app.department.default-status:ACTIVE}")
    private String departmentDefaultStatus;

    @Value("${app.faculty.default-designation:Assistant Professor}")
    private String facultyDefaultDesignation;

    @Value("${app.messages.college-not-found}")
    private String collegeNotFoundTemplate;

    @Value("${app.messages.department-not-found}")
    private String departmentNotFoundTemplate;

    @Value("${app.messages.faculty-not-found}")
    private String facultyNotFoundTemplate;

    public String collegeNotFoundMessage(Long id) {
        return String.format(collegeNotFoundTemplate, id);
    }

    public String departmentNotFoundMessage(Long id) {
        return String.format(departmentNotFoundTemplate, id);
    }

    public String facultyNotFoundMessage(Long id) {
        return String.format(facultyNotFoundTemplate, id);
    }

    public String getAppName() {
        return appName;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public int getDefaultPageSize() {
        return defaultPageSize;
    }

    public int getCollegeMinNameLength() {
        return collegeMinNameLength;
    }

    public String getDepartmentDefaultStatus() {
        return departmentDefaultStatus;
    }

    public String getFacultyDefaultDesignation() {
        return facultyDefaultDesignation;
    }
}
