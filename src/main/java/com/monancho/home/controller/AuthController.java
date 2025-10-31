package com.monancho.home.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.monancho.home.entity.User;
import com.monancho.home.jwt.JwtUtil;
import com.monancho.home.repository.UserRepository;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	@Value("${spring.cloud.aws.s3.bucket}")
	private String bucketName;
	
	@Autowired
	private AuthenticationManager authenticationManager;

	@PostMapping("/signup")
	public Map<String, String> signup(@RequestBody Map<String, String> body) {
		System.out.println("회원가입 작동");
		String username = body.get("username");
		String password = passwordEncoder.encode(body.get("password"));
		User user = new User();
		user.setUsername(username);
		user.setPassword(password);
		userRepository.save(user);
		
		return Map.of("message", "회원가입 성공");
	}
	
	@PostMapping("/login")
	public Map<String, String> login(@RequestBody Map<String, String> body) {
		String username = body.get("username");
		String password = body.get("password");
		
		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
		String token = jwtUtil.genrateToken(username);
		return Map.of("token", token);
	}
	
	@GetMapping("/me")
	public Map<String, String> me(@RequestHeader("Authorization") String authHeader) {
		String token = authHeader.replace("Bearer", "");
		String username = jwtUtil.extractUsername(token);
		return Map.of("username", username);
	}
}