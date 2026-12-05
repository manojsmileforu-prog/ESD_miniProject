package com.esd.placement.web;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
public class MeController {
  @GetMapping("/api/me") public Map<String,Object> me(@AuthenticationPrincipal OidcUser u, Authentication a){
    if (u==null) return Map.of("loggedIn",false);
    boolean admin=a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN"));
    boolean user=a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_USER"));
    return Map.of("loggedIn",true,"email",u.getEmail(),"name",u.getFullName()==null?"":u.getFullName(),"role",admin?"ADMIN":user?"USER":"NONE");
  }
}
