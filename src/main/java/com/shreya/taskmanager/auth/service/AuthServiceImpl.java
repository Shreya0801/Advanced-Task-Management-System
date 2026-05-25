package com.shreya.taskmanager.auth.service;

import com.shreya.taskmanager.auth.dto.AuthResponseDto;
import com.shreya.taskmanager.auth.dto.RegisterRequestDto;
import com.shreya.taskmanager.auth.entity.Role;
import com.shreya.taskmanager.auth.entity.User;
import com.shreya.taskmanager.auth.repository.UserRepository;
import com.shreya.taskmanager.config.PasswordConfig;
import com.shreya.taskmanager.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService{

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;

        @Override
        public AuthResponseDto register(RegisterRequestDto registerRequestDto){
                //1. Check if email already exists...
                if(userRepository.findByEmail(registerRequestDto.getEmail()).isPresent()){
                    throw new RuntimeException("Email already exist.");
                }

                //2. Create User.......
                User user = new User();
                user.setUsername(registerRequestDto.getUsername());
                user.setEmail(registerRequestDto.getEmail());

                //3. Hashing the password....
                user.setPassword(passwordEncoder.encode(registerRequestDto.getPassword()));

                user.setRole(Role.USER);
                user.setCreatedAt(LocalDateTime.now());

                userRepository.save(user);

                //4. Generate token
                String token = jwtService.generateToken(user);

                return  new AuthResponseDto(token);
        }


}
