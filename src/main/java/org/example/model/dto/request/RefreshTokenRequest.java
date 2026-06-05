package org.example.model.dto.request;

import lombok.Data;
import org.example.model.entity.User;

import java.util.Date;

@Data
public class RefreshTokenRequest {
    private String refreshToken;
    private Date expireAt;
    private User user;
    private boolean revoke;
}
