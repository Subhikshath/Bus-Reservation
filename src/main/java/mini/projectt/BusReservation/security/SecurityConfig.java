

package mini.projectt.BusReservation.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity

@EnableMethodSecurity(prePostEnabled = true) // enables @PreAuthorize
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }


    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .authenticationProvider(authenticationProvider())
                .build();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
            "/auth/login",
            "/auth/register",
            "/auth/send-otp",      // ✅ ADD THIS
            "/auth/verify-otp"     // ✅ ADD THIS
        ).permitAll()
                        .requestMatchers("/api/trips","/api/trips/**").permitAll() // ✅ Public access for trips
                        .requestMatchers("/api/user/**").hasAuthority("ROLE_USER")
                        .requestMatchers("/auth/register-admin").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/admin/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/users/me","/api/users/me/**").authenticated()
                        .requestMatchers("/api/seats/**").authenticated()
                         .requestMatchers("/api/owner-requests").authenticated()
                         .requestMatchers("/api/owner-requests/**").hasAnyAuthority("ROLE_ADMIN")
                        // OWNER → submit bus update request

 /* ================= BUS UPDATE REQUESTS ================= */

                // ✅ ADMIN → approve update
                .requestMatchers(HttpMethod.POST, "/api/bus-update-requests/*/approve")
                    .hasAuthority("ROLE_ADMIN")

                // ✅ ADMIN → deny update
                .requestMatchers(HttpMethod.POST, "/api/bus-update-requests/*/deny")
                    .hasAuthority("ROLE_ADMIN")

                // ✅ ADMIN → view update requests
                .requestMatchers(HttpMethod.GET, "/api/bus-update-requests/**")
                    .hasAuthority("ROLE_ADMIN")

                // ✅ OWNER → submit update request
                .requestMatchers(HttpMethod.POST, "/api/bus-update-requests/**")
                    .hasAuthority("ROLE_OWNER")


  .requestMatchers("/api/trip-requests/**").authenticated()
//  .requestMatchers("/api/trip-requests/**")
//                 .hasAnyAuthority("ROLE_OWNER", "ROLE_ADMIN")


                      // OWNER → submit bus request
.requestMatchers(HttpMethod.POST, "/api/bus-requests")
.hasAuthority("ROLE_OWNER")

// ADMIN → view all bus requests
.requestMatchers(HttpMethod.GET, "/api/bus-requests")
.hasAuthority("ROLE_ADMIN")

// ADMIN → approve / deny
.requestMatchers(HttpMethod.POST, "/api/bus-requests/**")
.hasAuthority("ROLE_ADMIN")
   .requestMatchers("/api/owner/**").hasAuthority("ROLE_OWNER")
                        .requestMatchers("/api/buses/**").permitAll() // allow all users

                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}







































// package mini.projectt.BusReservation.jwt;

// import mini.projectt.BusReservation.service.CustomUserDetailsService;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.http.HttpMethod;
// import org.springframework.security.authentication.AuthenticationManager;
// import org.springframework.security.authentication.AuthenticationProvider;
// import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
// import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
// import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// import org.springframework.security.config.http.SessionCreationPolicy;
// import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.security.web.SecurityFilterChain;
// import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// @Configuration
// @EnableWebSecurity
// @EnableMethodSecurity(prePostEnabled = true)
// public class SecurityConfig {

//     private final JwtFilter jwtFilter;
//     private final CustomUserDetailsService customUserDetailsService;

//     public SecurityConfig(
//             JwtFilter jwtFilter,
//             CustomUserDetailsService customUserDetailsService) {
//         this.jwtFilter = jwtFilter;
//         this.customUserDetailsService = customUserDetailsService;
//     }

//     /* ================= PASSWORD ================= */

//     @Bean
//     public PasswordEncoder passwordEncoder() {
//         return new BCryptPasswordEncoder();
//     }

//     /* ================= AUTH PROVIDER ================= */

//     @Bean
//     public AuthenticationProvider authenticationProvider() {
//         DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
//         provider.setUserDetailsService(customUserDetailsService);
//         provider.setPasswordEncoder(passwordEncoder());
//         return provider;
//     }

//     /* ================= AUTH MANAGER ================= */

//     @Bean
//     public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
//         return http.getSharedObject(AuthenticationManagerBuilder.class)
//                 .authenticationProvider(authenticationProvider())
//                 .build();
//     }

//     /* ================= SECURITY FILTER ================= */

//     @Bean
//     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

//         http
//             .csrf(csrf -> csrf.disable())

//             .sessionManagement(session ->
//                 session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
//             )

//             .authorizeHttpRequests(auth -> auth

//                 /* ================= PUBLIC ================= */
//                 .requestMatchers("/auth/login", "/auth/register").permitAll()
//                 .requestMatchers(HttpMethod.GET, "/api/trips/**").permitAll()
//                 .requestMatchers(HttpMethod.GET, "/api/buses/**").permitAll()

//                 /* ================= USER ================= */
//                 .requestMatchers("/api/users/me/**").authenticated()
//                 .requestMatchers("/api/seats/**").authenticated()

//                 /* ================= OWNER REQUESTS ================= */
//                 .requestMatchers(HttpMethod.POST, "/api/owner-requests/**")
//                     .hasAuthority("ROLE_USER")

//                 /* ================= BUS UPDATE REQUESTS ================= */

//                 // ✅ ADMIN → approve update
//                 .requestMatchers(HttpMethod.POST, "/api/bus-update-requests/*/approve")
//                     .hasAuthority("ROLE_ADMIN")

//                 // ✅ ADMIN → deny update
//                 .requestMatchers(HttpMethod.POST, "/api/bus-update-requests/*/deny")
//                     .hasAuthority("ROLE_ADMIN")

//                 // ✅ ADMIN → view update requests
//                 .requestMatchers(HttpMethod.GET, "/api/bus-update-requests/**")
//                     .hasAuthority("ROLE_ADMIN")

//                 // ✅ OWNER → submit update request
//                 .requestMatchers(HttpMethod.POST, "/api/bus-update-requests/*")
//                     .hasAuthority("ROLE_OWNER")

//                 /* ================= BUS REQUESTS ================= */

//                 // OWNER → submit bus request
//                 .requestMatchers(HttpMethod.POST, "/api/bus-requests")
//                     .hasAuthority("ROLE_OWNER")

//                 // ADMIN → view bus requests
//                 .requestMatchers(HttpMethod.GET, "/api/bus-requests/**")
//                     .hasAuthority("ROLE_ADMIN")

//                 // ADMIN → approve / deny bus request
//                 .requestMatchers(HttpMethod.POST, "/api/bus-requests/*/approve")
//                     .hasAuthority("ROLE_ADMIN")
//                 .requestMatchers(HttpMethod.POST, "/api/bus-requests/*/deny")
//                     .hasAuthority("ROLE_ADMIN")

//                 /* ================= TRIP REQUESTS ================= */
//                 .requestMatchers("/api/trip-requests/**")
//                     .authenticated()

//                 /* ================= FALLBACK ================= */
//                 .anyRequest().authenticated()
//             )

//             .authenticationProvider(authenticationProvider())
//             .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

//         return http.build();
//     }
// }
