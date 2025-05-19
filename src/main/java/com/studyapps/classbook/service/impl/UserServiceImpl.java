package com.studyapps.classbook.service.impl;

import com.studyapps.classbook.repository.UserRepository;
import com.studyapps.classbook.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public Boolean checkUsernameExists(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

    @Override
    public Boolean checkEmailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
}
