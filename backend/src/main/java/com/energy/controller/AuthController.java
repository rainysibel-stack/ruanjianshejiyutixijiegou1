package com.energy.controller;

import com.energy.common.Result;
import com.energy.dto.LoginRequest;
import com.energy.dto.LoginResponse;
import com.energy.dto.RegisterRequest;
import com.energy.entity.User;
import com.energy.repository.UserRepository;
import com.energy.security.JwtUtil;
import com.energy.service.impl.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public Result<LoginResponse> createAuthenticationToken(@RequestBody LoginRequest loginRequest) throws Exception {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );
        } catch (BadCredentialsException e) {
            return Result.error(401, "Incorrect username or password");
        }

        final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsername());
        final String jwt = jwtUtil.generateToken(userDetails);
        
        String role = userDetails.getAuthorities().stream().findFirst().get().getAuthority();

        return Result.success(new LoginResponse(jwt, userDetails.getUsername(), role));
    }

    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterRequest registerRequest) {
        // Check if username already exists
        if (userRepository.findByUsername(registerRequest.getUsername()).isPresent()) {
            return Result.error(400, "用户名已存在");
        }

        // Validate input
        if (registerRequest.getUsername() == null || registerRequest.getUsername().trim().isEmpty()) {
            return Result.error(400, "用户名不能为空");
        }
        if (registerRequest.getPassword() == null || registerRequest.getPassword().length() < 6) {
            return Result.error(400, "密码长度至少6位");
        }

        // Create new user with USER role (not ADMIN)
        User newUser = new User();
        newUser.setUsername(registerRequest.getUsername().trim());
        newUser.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        newUser.setRole("USER");
        userRepository.save(newUser);

        return Result.success("注册成功");
    }
}
