package com.example.jwt.Controller;

import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.jwt.Repository.AppuserRepository;
import com.example.jwt.models.Appuser;
import com.example.jwt.models.LoginDto;
import com.example.jwt.models.RegisterDto;
import com.example.jwt.service.JwtService;


import jakarta.validation.Valid;

@RestController
@RequestMapping("/account")
public class AccountController {
	
	@Autowired
	private AppuserRepository appUserRepository;
	
	@Autowired
	private JwtService jwtservice;
	
	@Autowired
	private AuthenticationManager authenticationManager;
	
	
	@GetMapping("/profile")
	public ResponseEntity<Object> profile(Authentication auth){
		var response = new HashMap<String, Object>();
		response.put("Username",auth.getName());
		response.put("Authorities", auth.getAuthorities());
		
		var appUser = appUserRepository.findByEmail(auth.getName());
		response.put("User", appUser);
		
		return ResponseEntity.ok(response);
	}
	
	
//	@PostMapping("/register")
//	public ResponseEntity <Object> register(
//			@Valid @RequestBody RegisterDto registerDto ,
//			BindingResult result) {
//		
//		if(result.hasErrors()) {
//			var errorsList = result.getAllErrors();
//			var errorsMap = new HashMap<String, String>();
//			
//			for(int i = 0; i< errorsList.size(); i++) {
//				var error = (FieldError) errorsList.get(i);
//				errorsMap.put(error.getField(), error.getDefaultMessage());
//				
//			}
//			return  ResponseEntity.badRequest().body(errorsMap);
//			
//		}
//		
//		Appuser appuser = new Appuser ();
//		appuser.setFirstName(registerDto.getFirstName());
//		appuser.setLastName(registerDto.getLastName());
//		appuser.setEmail(registerDto.getEmail());
//		appuser.setPhone(registerDto.getPhone());
//		appuser.setAddress(registerDto.getAddress());
//		appuser.setRole("CLIENT");
//
//		var bCrptEncoder = new BCryptPasswordEncoder();
//		appuser.setPassword(bCrptEncoder.encode(registerDto.getPassword()));
//		
//		try {
//
//		    var otherUser = appUserRepository.findByEmail(registerDto.getEmail());
//		    if (otherUser != null) {
//		        return ResponseEntity.badRequest().body("Email address already used");
//		    }
//
//		}
//		catch (Exception ex) {
//		    System.out.println("There is an Exception :");
//		    ex.printStackTrace();
//		}
//
//		
//		
//		return ResponseEntity.badRequest().body("Error");
//		
//	}
	
	@PostMapping("/register")
	public ResponseEntity<Object> register(
	        @Valid @RequestBody RegisterDto registerDto,
	        BindingResult result) {

	    // Validation errors
	    if (result.hasErrors()) {
	        var errorsMap = new HashMap<String, String>();
	        for (var error : result.getFieldErrors()) {
	            errorsMap.put(error.getField(), error.getDefaultMessage());
	        }
	        return ResponseEntity.badRequest().body(errorsMap);
	    }

	    // Check email already exists
	    if (appUserRepository.findByEmail(registerDto.getEmail()) != null) {
	        return ResponseEntity.badRequest().body("Email already exists");
	    }

	    // Create user
	    Appuser appuser = new Appuser();
	    appuser.setFirstName(registerDto.getFirstName());
	    appuser.setLastName(registerDto.getLastName());
	    appuser.setEmail(registerDto.getEmail());
	    appuser.setPhone(registerDto.getPhone());
	    appuser.setAddress(registerDto.getAddress());
	    appuser.setRole("CLIENT");

	    appuser.setPassword(
	        new BCryptPasswordEncoder().encode(registerDto.getPassword())
	    );

	    // Save user
	    appUserRepository.save(appuser);

	    return ResponseEntity.ok("User registered successfully");
	}

	@PostMapping("/login")
	public ResponseEntity<Object> login(
			@Valid @RequestBody LoginDto loginDto
			, BindingResult result){
		
		if (result.hasErrors()) {
			var errorsList = result.getAllErrors();
			var errorsMap = new HashMap<String, String>();
			
			for(int i =0; i<errorsList.size();i++) {
				var error = (FieldError) errorsList.get(i);
				errorsMap.put(error.getField(), error.getDefaultMessage());
			}
			return ResponseEntity.badRequest().body(errorsMap);
		}
		
		
		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(
							loginDto.getEmail(),
							loginDto.getPassword()
							)
					);
			
			Appuser appuser = appUserRepository.findByEmail(loginDto.getEmail());
			
			String jwtToken = jwtservice.createJwtToken(appuser);
			
			var response = new HashMap<String, Object>();
			response.put("token", jwtToken);
			response.put("user", appuser);
			
			return ResponseEntity.ok(response);
				
		}
		catch (Exception ex) {
			System.out.println("There is an Exception :");
			ex.printStackTrace();
		}
		
		return ResponseEntity.badRequest().body("Bad username or password");
	}
	
}








