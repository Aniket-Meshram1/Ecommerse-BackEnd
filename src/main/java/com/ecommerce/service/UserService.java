package com.ecommerce.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecommerce.dto.LoginRequest;
import com.ecommerce.dto.UserRequest;
import com.ecommerce.dto.UserResponse;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;

@Service
public class UserService {

	final private UserRepository userRepo;
	final private PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepo, PasswordEncoder passwordEncoder) {
		super();
		this.userRepo = userRepo;
		this.passwordEncoder = passwordEncoder;
	}

	public UserResponse register(UserRequest request) {
		userRepo.findByEmail(request.getEmail()).ifPresent(User -> {
			throw new ResourceNotFoundException("Email already registered");
		});

		User user = new User();

		user.setName(request.getName());
		user.setEmail(request.getEmail());

		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setRole("User");

		User saved = userRepo.save(user);
		return new UserResponse(saved.getId(), saved.getName(), saved.getEmail());
	}

	public UserResponse login(LoginRequest request) {
		User user = userRepo.findByEmail(request.getEmail())
				.orElseThrow(() -> new RuntimeException("Invalid email or password"));

		if (!passwordEncoder.matches( request.getPassword(),user.getPassword())) {
			throw new RuntimeException("Invalid email or password");
		}
		return new UserResponse(user.getId(), user.getName(), user.getEmail());
	}

}
