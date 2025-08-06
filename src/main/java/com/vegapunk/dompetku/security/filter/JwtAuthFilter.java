package com.vegapunk.dompetku.security.filter;

import com.vegapunk.dompetku.security.util.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final HandlerExceptionResolver handlerExceptionResolver;

    @Override
    protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain)
        throws ServletException, IOException {
       try {
           var authHeader = request.getHeader("Authorization");
           if(StringUtils.isEmpty(authHeader) || !authHeader.startsWith("Bearer ")) {
               filterChain.doFilter(request, response);
               return;
           }
           var jwt = authHeader.substring(7);
           var userId = jwtService.extractSubject(jwt);

           if(StringUtils.isNotEmpty(userId) && Objects.isNull(SecurityContextHolder.getContext().getAuthentication())){
               var userDetails = this.userDetailsService.loadUserByUsername(userId);

               if(jwtService.isTokenValid(jwt, userDetails)){
                   var authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                   authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                   SecurityContextHolder.getContext().setAuthentication(authToken);
               }
           }
           filterChain.doFilter(request, response);
       } catch (Exception e) {
           handlerExceptionResolver.resolveException(request, response, null, e);
       }
    }
}
