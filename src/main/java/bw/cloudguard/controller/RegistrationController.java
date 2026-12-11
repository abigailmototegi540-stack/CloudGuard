package bw.cloudguard.controller;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class RegistrationController {
 private final JdbcTemplate db;
 private final PasswordEncoder encoder;
 public RegistrationController(JdbcTemplate db, PasswordEncoder encoder){this.db=db;this.encoder=encoder;}
 @GetMapping("/login") public String login(){return "login";}
 @GetMapping("/register") public String form(){return "register";}
 @PostMapping("/register") public String register(@RequestParam String email,@RequestParam String password,Model model){
  email=email.trim().toLowerCase(Locale.ROOT);
  if(email.equalsIgnoreCase(System.getenv().getOrDefault("CLOUDGUARD_ADMIN_EMAIL","").trim())){model.addAttribute("error","Registration unavailable for this email.");return "register";}
  if(email.length()>254 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || password.length()<12 || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72){
   model.addAttribute("error","Enter a valid email and a password of at least 12 characters and at most 72 UTF-8 bytes.");return "register";
  }
  try {db.update("INSERT INTO users(username,password,enabled) VALUES (?,?,TRUE)",email,encoder.encode(password));}
  catch(DuplicateKeyException e){model.addAttribute("error","Registration unavailable for this email.");return "register";}
  return "redirect:/login";
 }
}
