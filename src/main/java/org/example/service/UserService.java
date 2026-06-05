package org.example.service;

import org.example.model.dto.request.RefreshTokenRequest;
import org.example.model.dto.request.UserLoginDTO;
import org.example.model.dto.request.UserRegisterDTO;
import org.example.model.dto.response.JwtResponse;
import org.example.model.entity.RefreshToken;
import org.example.model.entity.User;
import org.example.repository.RefreshTokenRepository;
import org.example.repository.UserRepository;
import org.example.security.jwt.JwtProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleService roleService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    public ResponseEntity<?> register(UserRegisterDTO userRegisterDTO) {
        User user = User
                .builder()
                .username(userRegisterDTO.getUsername())
                .password(passwordEncoder.encode(userRegisterDTO.getPassword()))
                .email(userRegisterDTO.getEmail())
                .phone(userRegisterDTO.getPhone())
                .createdAt(LocalDate.now())
                .role(roleService.findRoleByName("USER"))
                .build();
        return new ResponseEntity<>(userRepository.save(user), HttpStatus.CREATED);
    }

    public ResponseEntity<?> login(UserLoginDTO userLoginDTO) {
        User user = userRepository.findByUsername(userLoginDTO.getUsername()).orElse(null);
        if(user == null || !passwordEncoder.matches(userLoginDTO.getPassword(), user.getPassword())){
            return new ResponseEntity<>("Username or password is incorrect", HttpStatus.UNAUTHORIZED);
        }
        JwtResponse jwtResponse = JwtResponse
                .builder()
                .username(user.getUsername())
                .accessToken(jwtProvider.generateAccessToken(user))
                .refreshToken(jwtProvider.generateRefreshToken(user))
                .build();
        return new ResponseEntity<>(jwtResponse, HttpStatus.OK);
    }

    public JwtResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken oldRefreshToken = refreshTokenRepository.findByToken(request.getRefreshToken());
//
//        if (oldRefreshToken.isRevoked()) {
//            throw new RuntimeException("Token da bi thu hoi");
//        }

        User user= oldRefreshToken.getUser();
        String newAccessToken = jwtProvider.generateAccessToken(user);
        String newRefreshTokenStr = jwtProvider.generateAccessToken(user);

        oldRefreshToken.setRevoked(true);
        refreshTokenRepository.save(oldRefreshToken);

        RefreshToken newRefreshTokenEntity = new RefreshToken(null, newRefreshTokenStr,
                oldRefreshToken.getUser(), false);
        refreshTokenRepository.save(newRefreshTokenEntity);

        return JwtResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshTokenStr)
                .build();
    }

}
