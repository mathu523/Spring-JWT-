package com.example.jwt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.jwt.Repository.AppuserRepository;
import com.example.jwt.models.Appuser;

@Service
public class AppuserService implements UserDetailsService {

	@Autowired
	private AppuserRepository repo;
	
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		Appuser user = repo.findByEmail(email);
		
		
		if(user !=null) {
			UserDetails springUser = User.withUsername(user.getEmail())
					.password(user.getPassword())
					.roles(user.getRole())
					.build();
			return springUser;
		}
		return null;
	}

}
