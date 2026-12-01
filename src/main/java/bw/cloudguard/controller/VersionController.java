package bw.cloudguard.controller;
import bw.cloudguard.service.*;
import java.util.*;
import java.security.Principal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Controller
@RequestMapping("/files/{id}/versions")
public class VersionController {
 private final JdbcTemplate db; private final FileStorageService storage; private final AuditService audit;
 public VersionController(JdbcTemplate db,FileStorageService storage,AuditService audit){this.db=db;this.storage=storage;this.audit=audit;}
 private void check(UUID id,Principal user){if(db.queryForObject("SELECT COUNT(*) FROM stored_files WHERE id=? AND owner_username=?",Long.class,id.toString(),user.getName())==0)throw new ResponseStatusException(HttpStatus.NOT_FOUND);}
 @GetMapping public String list(@PathVariable UUID id,Principal user,Model model){check(id,user);model.addAttribute("id",id);model.addAttribute("versions",db.queryForList("SELECT id,size_bytes,created_at FROM file_versions WHERE file_id=? ORDER BY created_at DESC",id.toString()));return "versions";}
 @PostMapping public String add(@PathVariable UUID id,@RequestParam MultipartFile file,Principal user)throws Exception{
  check(id,user);if(file.isEmpty()||file.getSize()>10485760)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  UUID version=UUID.randomUUID();byte[] data=file.getBytes();String hash=storage.digest(data);
  storage.write(version,data,true);
  db.update("INSERT INTO file_versions(id,file_id,sha256,size_bytes) VALUES (?,?,?,?)",version.toString(),id.toString(),hash,data.length);
  audit.record(user.getName(),"VERSION_CREATED",version.toString(),"SUCCESS");return "redirect:/files/"+id+"/versions";
 }
 @GetMapping("/{version}/download") public org.springframework.http.ResponseEntity<byte[]> download(@PathVariable UUID id,@PathVariable UUID version,Principal user)throws Exception{
  check(id,user);var hashes=db.query("SELECT sha256 FROM file_versions WHERE id=? AND file_id=?",(rs,n)->rs.getString(1),version.toString(),id.toString());
  if(hashes.isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND);
  return org.springframework.http.ResponseEntity.ok().contentType(org.springframework.http.MediaType.APPLICATION_OCTET_STREAM).header("Content-Disposition","attachment; filename=\"version-"+version+".bin\"").header("Cache-Control","no-store").body(storage.read(version,true,hashes.getFirst()));
 }
}
