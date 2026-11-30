package bw.cloudguard.controller;
import bw.cloudguard.service.DatabaseBackupService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Map;
@RestController
@RequestMapping("/admin/database-backups")
public class DatabaseBackupController {
 private final DatabaseBackupService service;
 public DatabaseBackupController(DatabaseBackupService service){this.service=service;}
 @PostMapping public Map<String,String> backup(){
  try{return Map.of("status","SUCCESS","object",service.backup());}
  catch(Exception e){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Database backup failed; check server configuration");}
 }
}
