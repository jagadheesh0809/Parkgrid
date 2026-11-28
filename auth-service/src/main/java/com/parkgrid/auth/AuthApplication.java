
package com.parkgrid.auth;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
public class AuthApplication {
  private static final byte[] KEY = signingKey();

  public static void main(String[] args) { SpringApplication.run(AuthApplication.class, args); }

  @Bean CommandLineRunner seedUsers(UserRepository users) {
    return args -> {
      seedUser(users, System.getenv("PARKGRID_DEMO_DRIVER_USERNAME"), System.getenv("PARKGRID_DEMO_DRIVER_PASSWORD"), "DRIVER");
      seedUser(users, System.getenv("PARKGRID_DEMO_ADMIN_USERNAME"), System.getenv("PARKGRID_DEMO_ADMIN_PASSWORD"), "ADMIN");
    };
  }

  private static void seedUser(UserRepository users, String username, String password, String role) {
    if (username == null || username.isBlank() || password == null || password.length() < 12) return;
    String normalizedUsername = normalize(username);
    if (users.findByUsername(normalizedUsername).isEmpty()) {
      users.save(User.create(normalizedUsername, password, role));
    }
  }

  private static byte[] signingKey() {
    String secret = System.getenv("PARKGRID_JWT_SECRET");
    if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
      throw new IllegalStateException("PARKGRID_JWT_SECRET must be set to at least 32 bytes");
    }
    return secret.getBytes(StandardCharsets.UTF_8);
  }

  @RestController
  static class InfoController {
    @GetMapping("/")
    Map<String, String> info() {
      return Map.of(
        "service", "auth-service",
        "status", "UP",
        "port", "8081",
        "description", "ParkGrid Authentication Service",
        "endpoints", "/api/auth/login, /api/auth/register, /api/auth/me, /api/auth/captcha"
      );
    }
  }

  @RestController @RequestMapping("/api/auth")
  static class AuthController {
    private final UserRepository users;
    private final Map<String, Captcha> captchas = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    AuthController(UserRepository users) { this.users = users; }

    @GetMapping("/captcha") CaptchaResponse captcha() {
      int left = 2 + random.nextInt(8);
      int right = 1 + random.nextInt(8);
      String id = UUID.randomUUID().toString();
      captchas.put(id, new Captcha(left + right, Instant.now().plusSeconds(300)));
      return new CaptchaResponse(id, "What is " + left + " + " + right + "?");
    }

    @PostMapping("/register") AuthResponse register(@RequestBody RegisterRequest request) {
      validateCaptcha(request.captchaId(), request.captchaAnswer());
      String username = normalize(request.username());
      if (username.length() < 3 || request.password() == null || request.password().length() < 8) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username must be 3+ characters and password 8+ characters");
      }
      if (users.findByUsername(username).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
      User user = users.save(User.create(username, request.password(), "DRIVER"));
      return response(user);
    }

    @PostMapping("/login") AuthResponse login(@RequestBody LoginRequest request) {
      validateCaptcha(request.captchaId(), request.captchaAnswer());
      User user = users.findByUsername(normalize(request.username())).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));
      if (!user.passwordHash.equals(hash(request.password()))) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
      return response(user);
    }

    @GetMapping("/me") ProfileResponse profile(@RequestHeader("Authorization") String authorization) {
      String username = subject(authorization);
      User user = users.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
      return new ProfileResponse(user.username, user.role);
    }

    @PostMapping("/password") ProfileResponse changePassword(@RequestHeader("Authorization") String authorization, @RequestBody PasswordRequest request) {
      String username = subject(authorization);
      User user = users.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
      if (request.currentPassword() == null || !user.passwordHash.equals(hash(request.currentPassword()))) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Current password is incorrect");
      if (request.newPassword() == null || request.newPassword().length() < 8) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must be at least 8 characters");
      user.passwordHash = hash(request.newPassword());
      users.save(user);
      return new ProfileResponse(user.username, user.role);
    }

    private String subject(String authorization) {
      try {
        if (authorization == null || !authorization.startsWith("Bearer ")) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login required");
        return Jwts.parser().verifyWith(Keys.hmacShaKeyFor(KEY)).build().parseSignedClaims(authorization.substring(7)).getPayload().getSubject();
      } catch (ResponseStatusException error) { throw error; } catch (Exception error) { throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login required"); }
    }

    private void validateCaptcha(String id, String answer) {
      if (id == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CAPTCHA is required");
      Captcha captcha = captchas.remove(id);
      if (captcha == null || captcha.expiresAt.isBefore(Instant.now()) || answer == null || !answer.trim().equals(String.valueOf(captcha.answer))) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CAPTCHA answer is incorrect or expired");
      }
    }

    private AuthResponse response(User user) {
      String token = Jwts.builder().subject(user.username).claims(Map.of("role", user.role)).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + 3600000)).signWith(Keys.hmacShaKeyFor(KEY)).compact();
      return new AuthResponse(token, user.username, user.role);
    }
  }

  static String normalize(String value) { return value == null ? "" : value.trim().toLowerCase(); }
  static String hash(String value) {
    try { return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
    catch (Exception error) { throw new IllegalStateException(error); }
  }

  record Captcha(int answer, Instant expiresAt) {}
  record CaptchaResponse(String id, String question) {}
  record LoginRequest(String username, String password, String captchaId, String captchaAnswer) {}
  record RegisterRequest(String username, String password, String captchaId, String captchaAnswer) {}
  record AuthResponse(String token, String username, String role) {}
  record ProfileResponse(String username, String role) {}
  record PasswordRequest(String currentPassword, String newPassword) {}
}

@Entity @jakarta.persistence.Table(name = "parkgrid_users") class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
  String username;
  String passwordHash;
  String role;
  protected User() {}
  static User create(String username, String password, String role) { User user = new User(); user.username = username; user.passwordHash = AuthApplication.hash(password); user.role = role; return user; }
}

interface UserRepository extends JpaRepository<User, Long> { java.util.Optional<User> findByUsername(String username); }
