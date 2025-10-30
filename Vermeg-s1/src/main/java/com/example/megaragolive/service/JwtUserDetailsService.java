package com.example.megaragolive.service;

import com.example.megaragolive.entity.Utilisateur;

import com.example.megaragolive.repository.UtilisateurJPA;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class JwtUserDetailsService implements UserDetailsService {
	@Autowired
	private UtilisateurJPA userD;

	@Autowired
	private PasswordEncoder bcryptEncoder;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

		Utilisateur user = userD.getOne(email);//récupérer un utilisateur à partir de l'email
		if (user == null) {
			throw new UsernameNotFoundException("User not found with email: " + email);
		}
		//retourner les details de l'utilisateur
		return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(), new ArrayList<>());
	}


}