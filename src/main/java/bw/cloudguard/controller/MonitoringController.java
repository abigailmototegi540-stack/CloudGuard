package bw.cloudguard.controller;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class MonitoringController {
 private final JdbcTemplate db;
 public MonitoringController(JdbcTemplate db){this.db=db;}
 @GetMapping("/admin/monitoring") public String monitoring(Model model){
  model.addAttribute("users",db.queryForObject("SELECT COUNT(*) FROM users",Long.class));
  model.addAttribute("files",db.queryForObject("SELECT COUNT(*) FROM stored_files",Long.class));
  model.addAttribute("backed",db.queryForObject("SELECT COUNT(*) FROM stored_files WHERE backed_up=TRUE",Long.class));
  model.addAttribute("events",db.queryForList("SELECT actor,action,target,outcome,occurred_at FROM audit_events ORDER BY id DESC LIMIT 100"));
  return "monitoring";
 }
}
