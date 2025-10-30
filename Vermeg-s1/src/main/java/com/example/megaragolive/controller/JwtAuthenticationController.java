package com.example.megaragolive.controller;

import com.example.megaragolive.configuration.JwtTokenUtil;
import com.example.megaragolive.entity.JwtResponse;
import com.example.megaragolive.entity.Utilisateur;
import com.example.megaragolive.service.JwtUserDetailsService;
import com.example.megaragolive.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = { "*" })
@RestController
@RequestMapping("/logins")
public class JwtAuthenticationController {
	@Autowired
	private PasswordEncoder bcryptEncoder;
	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private JwtUserDetailsService userDetailsService;

	@Autowired
	private UtilisateurService us;

	@RequestMapping(value = "/authenticate", method = RequestMethod.POST)
	public ResponseEntity<?> createAuthenticationToken(@RequestParam("email") String email, @RequestParam("password") String password) throws Exception {

		final UserDetails userDetails = userDetailsService.loadUserByUsername(email);//génére les données du user a travers son email
		if(userDetails!=null) {
			authentifier(email, password);
			final String token = jwtTokenUtil.generateToken(userDetails);//generation du token apres l'authentification

			return ResponseEntity.ok(new JwtResponse(token));
		}
		else{
			throw new Exception("INVALID_CREDENTIALS", null);

		}
	}

	@RequestMapping(value = "/register", method = RequestMethod.POST)
	public ResponseEntity<?> saveUser(@RequestBody Utilisateur user) throws Exception {
		return ResponseEntity.ok(us.ajouterUtilisateur(user));
	}
	private void authentifier(String username, String password) throws Exception {
		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
		} catch (BadCredentialsException e) {
			throw new Exception("INVALID_CREDENTIALS", e);//des données non valide
		}
	}
}
