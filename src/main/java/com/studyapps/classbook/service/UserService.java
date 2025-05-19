package com.studyapps.classbook.service;

public interface UserService {
    Boolean checkUsernameExists(String username);

    Boolean checkEmailExists(String email);
}
