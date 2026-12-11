package bw.cloudguard.controller;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class MonitoringController {
 private final JdbcTemplate db;
 public MonitoringController(JdbcTemplate db){this.db=db;}
 @GetMapping({"/admin/monitoring","/admin/dashboard"}) public String monitoring(Model model,java.security.Principal principal){
  model.addAttribute("username",principal.getName());
  model.addAttribute("users",db.queryForObject("SELECT COUNT(*) FROM users",Long.class));
  model.addAttribute("files",db.queryForObject("SELECT COUNT(*) FROM stored_files",Long.class));
  model.addAttribute("backed",db.queryForObject("SELECT COUNT(*) FROM stored_files WHERE backed_up=TRUE",Long.class));
  model.addAttribute("events",db.queryForList("SELECT actor,action,target,outcome,occurred_at FROM audit_events ORDER BY id DESC LIMIT 100"));
  long total=db.queryForObject("SELECT COUNT(*) FROM stored_files",Long.class);
  long backed=db.queryForObject("SELECT COUNT(*) FROM stored_files WHERE backed_up=TRUE",Long.class);
  model.addAttribute("coverage",total==0?"No files":String.format(java.util.Locale.ROOT,"%.1f%%",100.0*backed/total));
  model.addAttribute("bytes",db.queryForObject("SELECT COALESCE(SUM(size_bytes),0) FROM stored_files",Long.class));
  model.addAttribute("revisions",db.queryForObject("SELECT COUNT(*) FROM file_versions",Long.class));
  model.addAttribute("failures",db.queryForObject("SELECT COUNT(*) FROM audit_events WHERE outcome='FAILED'",Long.class));
  model.addAttribute("lastDatabaseBackup",db.queryForObject("SELECT MAX(occurred_at) FROM audit_events WHERE action='DATABASE_BACKUP' AND outcome='SUCCESS'",java.sql.Timestamp.class));
  return "monitoring";
 }
}
