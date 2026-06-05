package org.example.controller;

import org.example.model.entity.User;
import org.example.repository.UserRepository;
import org.example.security.principal.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/me")
    public ResponseEntity<?> getMe(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        User user = userRepository.findByUsername(userPrincipal.getUsername()).orElse(null);
        return ResponseEntity.ok(user);
    }
}
