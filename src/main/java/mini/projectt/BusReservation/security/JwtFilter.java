package mini.projectt.BusReservation.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

	@Autowired
	private CustomUserDetailsService customUserDetailsService;

	@Autowired
	private JwtUtil jwtUtil;

	@Override
	protected void doFilterInternal(HttpServletRequest request,
									HttpServletResponse response,
									FilterChain filterChain) throws ServletException, IOException {

		String authHeader = request.getHeader("Authorization");

		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			String token = authHeader.substring(7);

			try {
				String email = jwtUtil.extractEmail(token);

				if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
					UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

					// ✅ Validate token properly
					if (jwtUtil.validateToken(token, userDetails.getUsername())) {

						UsernamePasswordAuthenticationToken authToken =
								new UsernamePasswordAuthenticationToken(
										userDetails,
										null,
										userDetails.getAuthorities()
								);

						// ✅ Attach authentication to security context
						SecurityContextHolder.getContext().setAuthentication(authToken);

						System.out.println("✅ Authenticated " + email + " with roles: " + userDetails.getAuthorities());
					} else {
						System.out.println("❌ Token validation failed for " + email);
					}
				}

			} catch (Exception e) {
				System.out.println("❌ JWT validation failed: " + e.getMessage());
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				response.getWriter().write("Invalid or expired token");
				return; // 🚨 Stop request processing if token is invalid
			}
		}

		// ✅ Continue with filter chain
		filterChain.doFilter(request, response);
	}
}
