package bw.cloudguard.controller;
import java.security.Principal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class ClientDashboard {
 private final JdbcTemplate db;
 public ClientDashboard(JdbcTemplate db){this.db=db;}
 @GetMapping("/client/dashboard") public String dashboard(Principal user,Model model){
 String name=user.getName();
 model.addAttribute("username",name);
 model.addAttribute("count",db.queryForObject("SELECT COUNT(*) FROM stored_files WHERE owner_username=?",Long.class,name));
 model.addAttribute("bytes",db.queryForObject("SELECT COALESCE(SUM(size_bytes),0) FROM stored_files WHERE owner_username=?",Long.class,name));
 model.addAttribute("backed",db.queryForObject("SELECT COUNT(*) FROM stored_files WHERE owner_username=? AND backed_up=TRUE",Long.class,name));
 model.addAttribute("files",db.queryForList("SELECT id,original_name,size_bytes,backed_up FROM stored_files WHERE owner_username=? ORDER BY created_at DESC LIMIT 10",name));
 return "client-dashboard";
 }
}
