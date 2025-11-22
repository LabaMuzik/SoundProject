package com.streaming.web;

import com.streaming.model.User;
import com.streaming.repository.UserRepository;
import com.streaming.service.SmsService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final SmsService smsService;

    @Value("${app.jwtSecret}")
    private String jwtSecret;

    @Value("${app.jwtExpirationMs}")
    private long jwtExpirationMs;

    public AuthController(UserRepository userRepository, SmsService smsService) {
        this.userRepository = userRepository;
        this.smsService = smsService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String,String> body){
        String phone = body.get("phone");
        String password = body.get("password");
        if(phone==null || password==null) return ResponseEntity.badRequest().body(Map.of("error","phone+password required"));
        if(userRepository.findByPhone(phone).isPresent()) return ResponseEntity.badRequest().body(Map.of("error","exists"));
        User u = new User();
        u.setPhone(phone);
        u.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt()));
        userRepository.save(u);
        return ResponseEntity.ok(Map.of("status","ok"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String,String> body, HttpServletRequest req){
        String phone = body.get("phone"); String password = body.get("password");
        var userOpt = userRepository.findByPhone(phone);
        if(userOpt.isEmpty()) return ResponseEntity.status(401).body(Map.of("error","invalid"));
        User u = userOpt.get();
        if(u.getPasswordHash()==null || !BCrypt.checkpw(password, u.getPasswordHash())) return ResponseEntity.status(401).body(Map.of("error","invalid"));
        String token = buildToken(u.getId().toString());
        return ResponseEntity.ok(Map.of("accessToken", token));
    }

    @PostMapping("/login-sms")
    public ResponseEntity<?> loginSms(@RequestBody Map<String,String> body){
        String phone = body.get("phone");
        if(phone==null) return ResponseEntity.badRequest().body(Map.of("error","phone required"));
        smsService.sendCode(phone);
        return ResponseEntity.ok(Map.of("status","code_sent"));
    }

    @PostMapping("/verify-sms")
    public ResponseEntity<?> verifySms(@RequestBody Map<String,String> body){
        String phone = body.get("phone"); String code = body.get("code");
        if(phone==null || code==null) return ResponseEntity.badRequest().body(Map.of("error","phone+code required"));
        if(smsService.verifyCode(phone, code)){
            var userOpt = userRepository.findByPhone(phone);
            User u = userOpt.orElseGet(()->{ User nu = new User(); nu.setPhone(phone); return userRepository.save(nu); });
            String token = buildToken(u.getId().toString());
            return ResponseEntity.ok(Map.of("accessToken", token));
        }
        return ResponseEntity.status(401).body(Map.of("error","invalid_code"));
    }

    private String buildToken(String subject){
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setSubject(subject)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + jwtExpirationMs))
                .signWith(SignatureAlgorithm.HS256, jwtSecret.getBytes())
                .compact();
    }
}
