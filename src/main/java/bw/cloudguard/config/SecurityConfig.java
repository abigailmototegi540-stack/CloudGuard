package bw.cloudguard.config;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
  return http.authorizeHttpRequests(a -> a.requestMatchers("/register","/login","/style.css","/workspace.css","/workspace.js","/cloudguard.svg","/auth.css","/auth.js","/google86c6337cc6d52482.html").permitAll()
   .requestMatchers("/admin/**").hasRole("ADMIN").requestMatchers("/client/**","/files","/files/**").hasRole("CLIENT").anyRequest().authenticated())
   .addFilterBefore(new org.springframework.web.filter.OncePerRequestFilter(){
    @Override protected void doFilterInternal(jakarta.servlet.http.HttpServletRequest req,jakarta.servlet.http.HttpServletResponse res,jakarta.servlet.FilterChain chain) throws java.io.IOException,jakarta.servlet.ServletException {
     var a=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
     var s=req.getSession(false);
     String path=req.getServletPath();
     if(a!=null && a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN")) && (s==null || !a.getName().equals(s.getAttribute("adminVerified"))) && !java.util.Set.of("/verify-admin","/verify-admin/send","/logout").contains(path)){
      res.sendRedirect(req.getContextPath()+"/verify-admin");return;
     }
     if (a!=null && a.isAuthenticated() && "/".equals(path) && a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN") || x.getAuthority().equals("ROLE_CLIENT"))) {res.sendRedirect(req.getContextPath()+(a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN"))?"/admin/dashboard":"/client/dashboard"));return;}
     chain.doFilter(req,res);
    }
   },org.springframework.security.web.access.intercept.AuthorizationFilter.class)
   .headers(h -> h.contentSecurityPolicy(c -> c.policyDirectives("default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; object-src 'none'; base-uri 'self'; frame-ancestors 'none'; form-action 'self'")))
   .formLogin(f -> f.loginPage("/login").successHandler((req,res,a)->{var s=req.getSession();s.removeAttribute("adminVerified");s.removeAttribute("otpHash");res.sendRedirect(req.getContextPath()+(a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN"))?"/verify-admin":"/client/dashboard"));}).permitAll())
   .logout(l -> l.logoutSuccessUrl("/login")).build();
 }
}
