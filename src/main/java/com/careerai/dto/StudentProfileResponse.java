
package com.careerai.dto;

import com.careerai.entity.StudentProfile;

public class StudentProfileResponse {

    private Long id;
    private String phone;
    private String location;
    private String degree;
    private String branch;
    private String college;
    private Integer graduationYear;
    private String skills;
    private String preferredJobRole;

    private Long userId;
    private String userName;
    private String userEmail;

    public StudentProfileResponse(StudentProfile profile) {

        this.id = profile.getId();
        this.phone = profile.getPhone();
        this.location = profile.getLocation();
        this.degree = profile.getDegree();
        this.branch = profile.getBranch();
        this.college = profile.getCollege();
        this.graduationYear = profile.getGraduationYear();
        this.skills = profile.getSkills();
        this.preferredJobRole = profile.getPreferredJobRole();

        this.userId = profile.getUser().getId();
        this.userName = profile.getUser().getName();
        this.userEmail = profile.getUser().getEmail();
    }

    public Long getId() { return id; }
    public String getPhone() { return phone; }
    public String getLocation() { return location; }
    public String getDegree() { return degree; }
    public String getBranch() { return branch; }
    public String getCollege() { return college; }
    public Integer getGraduationYear() { return graduationYear; }
    public String getSkills() { return skills; }
    public String getPreferredJobRole() { return preferredJobRole; }
    public Long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getUserEmail() { return userEmail; }
}
