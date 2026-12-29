package com.sigap.backend.Auth.Service.Impl;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sigap.backend.Auth.Exception.EmailAlreadyExistsException;
import com.sigap.backend.Auth.Service.interfaces.AuthService;
import com.sigap.backend.Auth.dto.request.RegisterRequest;
import com.sigap.backend.Auth.dto.response.RegisterResponse;
import com.sigap.backend.Student.Entity.Student;
import com.sigap.backend.Student.Repository.StudentRepository;
import com.sigap.backend.Users.Entity.Role;
import com.sigap.backend.Users.Entity.User;
import com.sigap.backend.Users.Repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException();
        }

        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ALUMNO);
        userRepository.save(user);

        Student student = new Student();
        student.setUser(user);
        studentRepository.save(student);

        return new RegisterResponse(user.getId(), user.getEmail(), "Registro exitoso");
    }
}