package bw.cloudguard.config;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class StagingAdmin {
 @Bean ApplicationRunner provisionAdmin(JdbcTemplate db, PasswordEncoder encoder) {
  return args -> {
   String email=System.getenv("CLOUDGUARD_ADMIN_EMAIL");
   String password=System.getenv("CLOUDGUARD_ADMIN_PASSWORD");
   if(email==null || email.isBlank()) return;
   if(password==null || password.length()<16 || password.getBytes(StandardCharsets.UTF_8).length>72) throw new IllegalStateException("Administrator password must contain 16 to 72 UTF-8 bytes");
   email=email.trim().toLowerCase(Locale.ROOT);
   String hash=encoder.encode(password);
   int updated=db.update("UPDATE users SET password=?,enabled=TRUE,role='ADMIN' WHERE username=?",hash,email);
   if(updated==0) db.update("INSERT INTO users(username,password,enabled,role) VALUES (?,?,TRUE,'ADMIN')",email,hash);
  };
 }
}
