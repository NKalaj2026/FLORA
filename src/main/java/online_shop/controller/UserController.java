package online_shop.controller;

import jakarta.validation.Valid;
import online_shop.Entity.UserEntity;
import online_shop.dto.LoginRequest;
import online_shop.dto.LoginResponse;
import online_shop.dto.UserResponseDto;
import online_shop.service.JwtService;
import online_shop.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    public UserController(
            UserService userService,
            JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    // 1. GET ALL USERS
    // GET http://localhost:4000/users
    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        List<UserResponseDto> users = userService.getAllUsers().stream()
                .map(UserResponseDto::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(users);
    }

    // 2. GET USER BY ID
    // GET http://localhost:4000/users/1
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable long id) {
        return userService.getUserById(id)
                .map(UserResponseDto::fromEntity) // تبدیل موجودیت به DTO
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 3. REGISTER USER
    // POST http://localhost:4000/users/register
    @PostMapping("/register")
    public ResponseEntity<UserEntity> registerUser(
            @Valid @RequestBody UserEntity user) {
        UserEntity savedUser = userService.registerUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }

    // 4. LOGIN AND GENERATE JWT
    // POST http://localhost:4000/users/login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        UserEntity user = userService.loginUser(request.getUsername(), request.getPassword());
        String token = jwtService.generateToken(user.getUsername());

        return ResponseEntity.ok(new LoginResponse(token, "Bearer"));
    }
}






