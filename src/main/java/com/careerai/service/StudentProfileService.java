
package com.careerai.service;

import org.springframework.stereotype.Service;

import com.careerai.entity.StudentProfile;
import com.careerai.entity.User;
import com.careerai.repository.StudentProfileRepository;
import com.careerai.repository.UserRepository;

@Service
public class StudentProfileService {

    private final StudentProfileRepository profileRepository;
    private final UserRepository userRepository;

    public StudentProfileService(
            StudentProfileRepository profileRepository,
            UserRepository userRepository) {

        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    // Create student profile
    public StudentProfile createProfile(
            Long userId, StudentProfile profile) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new RuntimeException("User not found!"));

        if (profileRepository.existsByUserId(userId)) {
            throw new RuntimeException(
                    "Profile already exists!");
        }

        profile.setUser(user);

        return profileRepository.save(profile);
    }

    // Get student profile
    public StudentProfile getProfile(Long userId) {

        StudentProfile profile =
                profileRepository.findByUserId(userId);

        if (profile == null) {
            throw new RuntimeException(
                    "Student profile not found!");
        }

        return profile;
    }

 // Update student profile
 public StudentProfile updateProfile(
         Long userId, StudentProfile updatedProfile) {

     StudentProfile existingProfile =
             profileRepository.findByUserId(userId);

     if (existingProfile == null) {
         throw new RuntimeException(
                 "Student profile not found!");
     }

     existingProfile.setPhone(updatedProfile.getPhone());
     existingProfile.setLocation(updatedProfile.getLocation());
     existingProfile.setDegree(updatedProfile.getDegree());
     existingProfile.setBranch(updatedProfile.getBranch());
     existingProfile.setCollege(updatedProfile.getCollege());
     existingProfile.setGraduationYear(
             updatedProfile.getGraduationYear());
     existingProfile.setSkills(updatedProfile.getSkills());
     existingProfile.setPreferredJobRole(
             updatedProfile.getPreferredJobRole());

     return profileRepository.save(existingProfile);
 }

//Delete student profile
public String deleteProfile(Long userId) {

  StudentProfile profile =
          profileRepository.findByUserId(userId);

  if (profile == null) {
      throw new RuntimeException(
              "Student profile not found!");
  }

  profileRepository.delete(profile);

  return "Student profile deleted successfully!";
}

}
