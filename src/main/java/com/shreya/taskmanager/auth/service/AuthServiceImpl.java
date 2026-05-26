package com.shreya.taskmanager.auth.service;

import com.shreya.taskmanager.auth.dto.AuthResponseDto;
import com.shreya.taskmanager.auth.dto.LoginRequestDto;
import com.shreya.taskmanager.auth.dto.RegisterRequestDto;
import com.shreya.taskmanager.auth.entity.Role;
import com.shreya.taskmanager.auth.entity.User;
import com.shreya.taskmanager.auth.repository.UserRepository;
import com.shreya.taskmanager.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService{

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;
        private final AuthenticationManager authenticationManager;

        @Override
        public AuthResponseDto register(RegisterRequestDto registerRequestDto){

                String email = registerRequestDto.getEmail().trim().toLowerCase();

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

        @Override
        public AuthResponseDto login(LoginRequestDto loginRequestDto){

                String email = loginRequestDto.getEmail().trim().toLowerCase();

                authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, loginRequestDto.getPassword()));

                User user = userRepository.findByEmail(loginRequestDto.getEmail()).orElseThrow(()-> new RuntimeException("User not found"));

                String token = jwtService.generateToken(user);

                return new AuthResponseDto(token);
        }

}
