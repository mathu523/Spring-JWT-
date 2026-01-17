package com.example.jwt.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Homecontroller {
	
	@GetMapping("/")
	public String home() {
		return "Home page";
		
	}
	
	@GetMapping("/store")
	public String store() {
		return "Store page"; 
	}

}
