package bw.cloudguard.service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
@Service
public class AuditService {
 private final JdbcTemplate db;
 public AuditService(JdbcTemplate db){this.db=db;}
 public void record(String actor,String action,String target,String outcome){
  db.update("INSERT INTO audit_events(actor,action,target,outcome) VALUES (?,?,?,?)",actor,action,target,outcome);
 }
}
