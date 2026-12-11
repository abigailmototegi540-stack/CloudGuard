package bw.cloudguard.config;
import javax.sql.DataSource;
import org.springframework.context.annotation.*;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.userdetails.User;
import org.springframework.jdbc.core.JdbcTemplate;
@Configuration
public class UserConfig {
 @Bean UserDetailsService users(DataSource source){
  JdbcTemplate db=new JdbcTemplate(source);
  return username -> { String normalized=username.trim().toLowerCase(java.util.Locale.ROOT); String reserved=System.getenv().getOrDefault("CLOUDGUARD_ADMIN_EMAIL","").trim(); return db.query("SELECT username,password,enabled,role FROM users WHERE username=?", (rs,n)->User.withUsername(rs.getString("username")).password(rs.getString("password")).disabled(!rs.getBoolean("enabled")).roles(rs.getString("role")).build(),normalized)
   .stream().filter(u -> !normalized.equalsIgnoreCase(reserved) || u.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))).findFirst().orElseThrow(()->new UsernameNotFoundException("User not found")); };
 }
}
