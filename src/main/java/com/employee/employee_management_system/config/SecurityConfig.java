package com.employee.employee_management_system.config;

import com.employee.employee_management_system.repository.UserRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	public UserDetailsService userDetailsService(UserRepository userRepository) {

	    return username -> userRepository.findByUsername(username)
	            .map(user -> org.springframework.security.core.userdetails.User
	                    .withUsername(user.getUsername())
	                    .password(user.getPassword())
	                    .roles(user.getRole())
	                    .build())
	            .orElseThrow(() ->
	                    new UsernameNotFoundException("User not found"));
	}

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
        .authorizeHttpRequests(auth -> auth
        	    .requestMatchers(
        	        "/",
        	        "/login",
        	        "/register",
        	        "/style.css"
        	    ).permitAll()

        	    .requestMatchers(
        	        "/dashboard",
        	        "/employees",
        	        "/employees/**"
        	    ).hasRole("ADMIN")

        	    .requestMatchers("/employee/**")
        	    .hasAnyRole("ADMIN", "EMPLOYEE")

        	    .anyRequest().authenticated()
        	)
        .formLogin(form -> form
        	    .loginPage("/login")
        	    .successHandler((request, response, authentication) -> {

        	        boolean isAdmin = authentication.getAuthorities()
        	                .stream()
        	                .anyMatch(authority ->
        	                        authority.getAuthority().equals("ROLE_ADMIN"));

        	        if (isAdmin) {
        	            response.sendRedirect("/dashboard");
        	        } else {
        	            response.sendRedirect("/employee/dashboard");
        	        }

        	    })
        	    .permitAll()
        	)
            	.httpBasic(basic -> basic.disable())
            	.logout(logout -> logout
            		    .logoutSuccessUrl("/login?logout")
            		    .permitAll()
            		)
            		.exceptionHandling(exception -> exception
            		    .accessDeniedPage("/access-denied")
            		);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}