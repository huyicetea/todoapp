package com.web.todoapp.controller;

import com.web.todoapp.config.security.JwtTokenProvider;
import com.web.todoapp.dto.request.UserLoginReq;
import com.web.todoapp.dto.request.UserRegisterReq;
import com.web.todoapp.entity.User;
import com.web.todoapp.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserRegisterReq req) {
        //kiểm tra điều kiện trùng lặp tên đã có
        if(userRepo.existsByUsername(req.getUsername())) {
            return ResponseEntity.badRequest().body("Username's existed");
        }

        User newUser = User.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .email(req.getEmail())
                .role("USER")
                .build();

        userRepo.save(newUser);
        return ResponseEntity.ok(" Registration success");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserLoginReq req) {
        //xác thực username và password
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        req.getUsername(),
                        req.getPassword()
                )
        );
        //Không có ngoại lệ - thông tin hợp lệ -> set thông tin xác thực vào Security Context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        //Trả về token cho người dùng
        String jwt = tokenProvider.generateToken((UserDetails) authentication.getPrincipal());

        return ResponseEntity.ok(jwt);
    }
}
