package com.quizduel.controller;


import com.quizduel.controller.security.JwtTokenUtils;
import com.quizduel.model.User;
import com.quizduel.model.UserDto;
import com.quizduel.repository.VerificationPinRepository;
import com.quizduel.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/account")
public class AuthController {

    private final UserService userService;
    private final JwtTokenUtils jwtTokenUtils;
    private final AuthenticationManager authenticationManager;
    private final VerificationPinRepository pinRepository;

    @Autowired
    public AuthController(UserService userService, JwtTokenUtils jwtTokenUtils, AuthenticationManager authenticationManager,
                          VerificationPinRepository pinRepository) {
        this.userService = userService;
        this.jwtTokenUtils = jwtTokenUtils;
        this.authenticationManager = authenticationManager;
        this.pinRepository = pinRepository;
    }

    @PostMapping("/auth")
    public ResponseEntity<?> createAuthToken(@RequestBody UserDto userDto) {
        User optionalUser = userService.getUserByEmail(userDto.getEmail());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(userDto.getEmail(), userDto.getPassword())
            );

//            if (!pinRepository.findVerificationPinByEmail(userDto.getEmail()).get().isUsed()) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                        .body("Customer isn't verified");
//            }


            UserDetails userDetails = userService.loadUserByUsername(userDto.getEmail());
            String token = jwtTokenUtils.generateToken(userDetails);

            return ResponseEntity.ok(token);

        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }
    }


    @GetMapping("/profile/logout")
    public ResponseEntity<String> logout(HttpServletRequest request, HttpServletResponse response) {
        // Clear the token from client side (usually in frontend)
        SecurityContextHolder.clearContext(); // Clear authentication from security context
        return new ResponseEntity<>("Logged out successfully", HttpStatus.OK);
    }

}