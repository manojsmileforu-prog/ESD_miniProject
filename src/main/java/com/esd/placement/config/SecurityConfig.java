package com.esd.placement.config;
import com.esd.placement.repo.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.*;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.oidc.user.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import java.util.*;
@Configuration
public class SecurityConfig {
  @Value("${app.admin-emails}") List<String> adminEmails;
  @Value("${app.frontend-url}") String frontendUrl;
  /** RBAC: email in app.admin-emails -> ROLE_ADMIN; email registered in Students -> ROLE_USER; else no role. */
  @Bean OAuth2UserService<OidcUserRequest,OidcUser> oidcService(StudentRepository students){
    return req -> {
      OidcUser u = new OidcUserService().loadUser(req);
      String email = u.getEmail()==null?"":u.getEmail().toLowerCase();
      Set<GrantedAuthority> a = new HashSet<>();
      if (adminEmails.stream().anyMatch(x->x.trim().equalsIgnoreCase(email))) a.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
      else if (students.findByEmail(email).isPresent()) a.add(new SimpleGrantedAuthority("ROLE_USER"));
      return new DefaultOidcUser(a,u.getIdToken(),u.getUserInfo());
    };
  }
  @Bean SecurityFilterChain chain(HttpSecurity h, OAuth2UserService<OidcUserRequest,OidcUser> svc) throws Exception {
    h.csrf(c->c.disable())
            .authorizeHttpRequests(a->a
                    .requestMatchers("/","/index.html","/app.js","/api/me","/error").permitAll()
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    .requestMatchers("/api/student/**").hasRole("USER")
                    .anyRequest().denyAll())
            .oauth2Login(o->o.userInfoEndpoint(u->u.oidcUserService(svc)).defaultSuccessUrl(frontendUrl,true))
            .logout(l->l.logoutSuccessUrl(frontendUrl))
            .exceptionHandling(e->e.defaultAuthenticationEntryPointFor(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),new AntPathRequestMatcher("/api/**")));
    return h.build();
  }
}