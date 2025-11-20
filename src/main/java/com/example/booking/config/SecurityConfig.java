    package com.example.booking.config;

    import com.example.booking.security.JwtAuthFilter;
    import org.springframework.context.annotation.Bean;
    import org.springframework.context.annotation.Configuration;
    import org.springframework.security.config.annotation.web.builders.HttpSecurity;
    import org.springframework.security.web.SecurityFilterChain;
    import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

    @Configuration
    public class SecurityConfig {

        private final JwtAuthFilter jwtAuthFilter;

        public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
            this.jwtAuthFilter = jwtAuthFilter;
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

            http.csrf(csrf -> csrf.disable())
                    .cors(cors -> {})
                    .authorizeHttpRequests(auth -> auth

                            // PUBLIC ROUTES
                            .requestMatchers("/auth/**").permitAll()
                            .requestMatchers("/movies/**").permitAll()
                            .requestMatchers("/shows/**").permitAll()
                            .requestMatchers("/admin/**").permitAll()

                            // 🔥 REQUIRED: PAYMENT ENDPOINTS
                            .requestMatchers("/payment/createOrder").authenticated()
                            .requestMatchers("/payment/pay").authenticated()

                            // Anything else → login required
                            .anyRequest().authenticated()
                    )
                    .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

            return http.build();
        }
    }
