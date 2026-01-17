package com.example.jwt.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.jwt.models.Appuser;

public interface AppuserRepository extends JpaRepository <Appuser, Integer> {

	public Appuser findByEmail(String email);
}
