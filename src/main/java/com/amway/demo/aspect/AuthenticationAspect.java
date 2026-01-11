package com.amway.demo.aspect;

import static com.amway.demo.constant.AuthConst.ROLE;
import static com.amway.demo.constant.AuthConst.UID;
import static java.util.Objects.isNull;

import com.amway.demo.annotation.Authentication;
import com.amway.demo.context.UserContext;
import com.amway.demo.context.UserContext.User;
import com.amway.demo.enums.UserRole;
import com.amway.demo.exception.AuthenticationFailedException;
import com.amway.demo.util.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Objects;
import java.util.Optional;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class AuthenticationAspect {

    @Value("${public_key}")
    private String publicKey;

    @Around("@annotation(authentication)")
    public Object excute(ProceedingJoinPoint joinPoint, Authentication authentication)
        throws Throwable {

        if (authentication.requiredRole() == UserRole.GUEST) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = ((ServletRequestAttributes) Objects.requireNonNull(
            RequestContextHolder.getRequestAttributes())).getRequest();

        String token = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (isNull(token)) {
            throw new AuthenticationFailedException();
        }

        try {
            Claims claims = JwtUtils.parseRS256Jwt(token, publicKey);
            UserRole role = Optional.ofNullable(claims.get(ROLE, String.class))
                .map(UserRole::valueOf).orElseThrow(AuthenticationFailedException::new);
            Long uid = claims.get(UID, Long.class);

            if (role.isEqualOrHigherThan(authentication.requiredRole())) {
                UserContext.setInfo(new User(uid));
            }
        } catch (Exception e) {
            throw new AuthenticationFailedException();
        }

        return joinPoint.proceed();
    }
}