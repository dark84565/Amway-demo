package com.amway.demo.aspect;

import static java.util.Objects.isNull;

import com.amway.demo.annotation.Authentication;
import com.amway.demo.context.UserContext;
import com.amway.demo.context.UserContext.User;
import com.amway.demo.enums.UserRole;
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

        HttpServletRequest request = ((ServletRequestAttributes) Objects.requireNonNull(
            RequestContextHolder.getRequestAttributes())).getRequest();

        String token = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (isNull(token)) {
            throw new RuntimeException();
        }

        Claims claims = JwtUtils.parseRS256Jwt(token, publicKey);

        UserRole role = Optional.ofNullable(claims.get("role", String.class))
            .map(UserRole::valueOf)
            .orElseThrow(RuntimeException::new); // TODO

        if (role.isEqualOrHigherThan(authentication.requiredRole())) {
            UserContext.setInfo(new User(claims.get("uid", String.class)));
            return joinPoint.proceed();
        }

        throw new RuntimeException();
    }
}