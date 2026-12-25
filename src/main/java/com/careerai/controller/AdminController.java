
package com.careerai.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.careerai.dto.AdminStudentResponse;
import com.careerai.dto.ResumeResponse;
import com.careerai.service.AdminService;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // View all registered students
    @GetMapping("/students")
    public List<AdminStudentResponse> getAllStudents() {
        return adminService.getAllStudents();
    }

    // View all uploaded resumes
    @GetMapping("/resumes")
    public List<ResumeResponse> getAllResumes() {
        return adminService.getAllResumes();
    }
}
