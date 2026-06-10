package cy.ac.ucy.cs.epl425.LMS.security;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {
    AuthenticationManager authenticationManager;

    // For testing using temporary password.
    // @Bean
    // public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    // http
    // .csrf(csrf -> csrf.disable())
    // .authorizeHttpRequests(auth -> auth
    // .requestMatchers(HttpMethod.GET, "/**").permitAll()
    // .anyRequest().authenticated())
    // .formLogin(Customizer.withDefaults())
    // .httpBasic(Customizer.withDefaults())
    // .cors(cors -> cors.configurationSource(corsConfigurationSource()));
    // return http.build();
    // }

    // In Memory Users.
    @Bean
    public InMemoryUserDetailsManager userDetailsManager() {
        List<UserDetails> userDetailsList = new ArrayList<>();
        userDetailsList.add(User
                .withUsername("jsmith")
                .password(passwordEncoder().encode("epl42$"))
                .roles("EMPLOYEE")
                .build());

        userDetailsList.add(User
                .withUsername("atrevor")
                .password(passwordEncoder().encode("letmein"))
                .roles("EMPLOYEE", "MANAGER")
                .build());

        userDetailsList.add(User
                .withUsername("dalves")
                .password(passwordEncoder().encode("secure"))
                .roles("MANAGER")
                .build());
        return new InMemoryUserDetailsManager(userDetailsList);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Authentication.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder = http
                .getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.userDetailsService(userDetailsManager());
        authenticationManager = authenticationManagerBuilder.build();
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .httpBasic(Customizer.withDefaults()) // Returns 401 if user not found.
                // .formLogin(Customizer.withDefaults()) // Not required for Rest API.
                .authorizeHttpRequests(authorize -> authorize
                        // Only managers can create employees.
                        .requestMatchers(HttpMethod.POST,
                                "/api/employees/**")
                        .hasAnyRole("MANAGER")

                        // Only managers can update employees.
                        .requestMatchers(HttpMethod.PUT,
                                "/api/employees/**")
                        .hasAnyRole("MANAGER")

                        // Only managers can delete anything.
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/**")
                        .hasAnyRole("MANAGER")

                        // Employees and managers can create leaves.
                        .requestMatchers(HttpMethod.POST,
                                "/api/leaves/**")
                        .hasAnyRole("MANAGER", "EMPLOYEE")

                        // Employees and managers can update leaves.
                        .requestMatchers(HttpMethod.PUT,
                                "/api/leaves/**")
                        .hasAnyRole("MANAGER", "EMPLOYEE")
                        
                        // Everyone can make a GET request (even without authentication).
                        .requestMatchers(HttpMethod.GET, "/api/**").permitAll()
                        .anyRequest().authenticated()) // Any other endpoints require authentication.                                                       
                .authenticationManager(authenticationManager);
        return http.build();
    }

    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowCredentials(true);
        configuration.setAllowedOrigins(Arrays.asList("http://localhost"));
        configuration.setAllowedMethods(Arrays.asList(CorsConfiguration.ALL)); 
        configuration.setAllowedHeaders(Arrays.asList(CorsConfiguration.ALL));
        // configuration.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
