package bw.cloudguard.controller;
import bw.cloudguard.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/admin/recovery")
public class RecoveryController {
 private final OffsiteStorage remote;private final FileStorageService storage;private final AuditService audit;
 public RecoveryController(OffsiteStorage remote,FileStorageService storage,AuditService audit){this.remote=remote;this.storage=storage;this.audit=audit;}
 @PostMapping("/database") public ResponseEntity<byte[]> recover(@RequestParam String object,java.security.Principal user)throws Exception{
  if(!object.matches("database/[0-9]+-[0-9a-f-]{36}\\.enc"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  byte[] dump=storage.decrypt(remote.get(object,50*1024*1024+28));
  audit.record(user.getName(),"DATABASE_EXPORT_RECOVERY",object,"SUCCESS");
  return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM).header("Content-Disposition","attachment; filename=\"recovery.sql\"").header("Cache-Control","no-store").body(dump);
 }
}
