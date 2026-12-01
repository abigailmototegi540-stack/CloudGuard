package bw.cloudguard.controller;
import bw.cloudguard.service.DatabaseBackupService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Map;
@RestController
@RequestMapping("/admin/database-backups")
public class DatabaseBackupController {
 private final DatabaseBackupService service; private final bw.cloudguard.service.AuditService audit;
 public DatabaseBackupController(DatabaseBackupService service,bw.cloudguard.service.AuditService audit){this.service=service;this.audit=audit;}
 @PostMapping public Map<String,String> backup(java.security.Principal user){
  try{String key=service.backup();audit.record(user.getName(),"DATABASE_BACKUP",key,"SUCCESS");return Map.of("status","SUCCESS","object",key);}
  catch(Exception e){audit.record(user.getName(),"DATABASE_BACKUP",null,"FAILED");throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Database backup failed; check server configuration");}
 }
}
