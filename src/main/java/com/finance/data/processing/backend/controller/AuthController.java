package com.finance.data.processing.backend.controller;



import com.finance.data.processing.backend.Entity.User;
import com.finance.data.processing.backend.Repository.UserRepository;
import com.finance.data.processing.backend.dto.request.LoginRequest;
import com.finance.data.processing.backend.dto.request.RegisterRequest;
import com.finance.data.processing.backend.dto.response.AuthResponse;
import com.finance.data.processing.backend.enums.Role;
import com.finance.data.processing.backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest req) {
        User user = new User();
        user.setEmail(req.getEmail());
        user.setHashedPassword(encoder.encode(req.getPassword()));
        user.setRole(Role.ROLE_VIEWER);

        repo.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(jwtUtil.generateToken(user.getEmail())));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        User user = repo.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!encoder.matches(req.getPassword(), user.getHashedPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        return ResponseEntity.ok(new AuthResponse(jwtUtil.generateToken(user.getEmail())));
    }
}