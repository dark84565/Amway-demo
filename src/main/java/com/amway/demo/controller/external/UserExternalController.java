package com.amway.demo.controller.external;

import static com.amway.demo.constant.AuthConst.ROLE;
import static com.amway.demo.constant.AuthConst.UID;
import static java.lang.String.format;

import com.amway.demo.enums.UserRole;
import com.amway.demo.util.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.HashMap;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/user")
@Tag(name = "前台用戶 API")
public class UserExternalController {

    @Value("${private_key}")
    private String privateKey;

    /**
     * 登入
     *
     * @return jwt
     */
    @SneakyThrows
    @PostMapping
    @Operation(summary = "用戶登入")
    public ResponseEntity<String> login() {

        var claims = new HashMap<String, Object>();
        claims.put(UID, 12345678L);
        claims.put(ROLE, UserRole.USER);

        String jwt = JwtUtils.generateJwt(privateKey, claims);

        return ResponseEntity.ok(format("Bearer %s", jwt));
    }
}
