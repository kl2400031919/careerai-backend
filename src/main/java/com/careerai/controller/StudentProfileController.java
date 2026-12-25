
package com.careerai.controller;

import org.springframework.web.bind.annotation.*;

import com.careerai.entity.StudentProfile;
import com.careerai.dto.StudentProfileResponse;
import com.careerai.service.StudentProfileService;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "http://localhost:5173")
public class StudentProfileController {

    private final StudentProfileService profileService;

    public StudentProfileController(
            StudentProfileService profileService) {
        this.profileService = profileService;
    }

    // Create student profile
    @PostMapping("/{userId}")
    public StudentProfileResponse createProfile(
            @PathVariable Long userId,
            @RequestBody StudentProfile profile) {

        StudentProfile savedProfile =
                profileService.createProfile(userId, profile);

        return new StudentProfileResponse(savedProfile);
    }

    // Get student profile
    @GetMapping("/{userId}")
    public StudentProfileResponse getProfile(
            @PathVariable Long userId) {

        StudentProfile profile =
                profileService.getProfile(userId);

        return new StudentProfileResponse(profile);
    }

    // Update student profile
    @PutMapping("/{userId}")
    public StudentProfileResponse updateProfile(
            @PathVariable Long userId,
            @RequestBody StudentProfile profile) {

        StudentProfile updatedProfile =
                profileService.updateProfile(userId, profile);

        return new StudentProfileResponse(updatedProfile);
    }

    // Delete student profile
    @DeleteMapping("/{userId}")
    public String deleteProfile(@PathVariable Long userId) {
        return profileService.deleteProfile(userId);
    }
}
