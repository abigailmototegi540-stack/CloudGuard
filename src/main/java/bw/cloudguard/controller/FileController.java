package bw.cloudguard.controller;

import java.io.IOException;
import java.security.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import bw.cloudguard.service.FileStorageService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/files")
public class FileController {
 private final JdbcTemplate db; private final FileStorageService storage; private final bw.cloudguard.service.AuditService audit;
 public FileController(JdbcTemplate db,FileStorageService storage,bw.cloudguard.service.AuditService audit){this.db=db;this.storage=storage;this.audit=audit;}
 private record Entry(UUID id,String name,String hash){}
 private Entry owned(UUID id,Principal user){
  return db.query("SELECT id,original_name,sha256 FROM stored_files WHERE id=? AND owner_username=?",
   (rs,n)->new Entry(UUID.fromString(rs.getString("id")),rs.getString("original_name"),rs.getString("sha256")),id.toString(),user.getName())
   .stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
 }
 @GetMapping public String list(Principal user,Model model){
  model.addAttribute("files",db.queryForList("SELECT id,original_name,size_bytes,backed_up FROM stored_files WHERE owner_username=? ORDER BY created_at DESC",user.getName()));return "files";
 }
 @PostMapping public String upload(@RequestParam MultipartFile file,Principal user) throws IOException,GeneralSecurityException {
  if(file.isEmpty()||file.getSize()>10*1024*1024) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"File must be 1 byte to 10 MiB");
  String name=Optional.ofNullable(file.getOriginalFilename()).orElse("file").replaceAll("[\\p{Cntrl}/\\\\]","_");
  if(name.isBlank()||name.length()>255) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid filename");
  UUID id=UUID.randomUUID();byte[] data=file.getBytes();String hash=storage.digest(data);
  storage.write(id,data,false);
  try {db.update("INSERT INTO stored_files(id,owner_username,original_name,sha256,size_bytes) VALUES (?,?,?,?,?)",id.toString(),user.getName(),name,hash,data.length);}
  catch(RuntimeException e){try{storage.remove(id,false);}catch(IOException cleanup){e.addSuppressed(cleanup);}throw e;}
  audit.record(user.getName(),"UPLOAD",id.toString(),"SUCCESS");return "redirect:/files";
 }
 @GetMapping("/{id}/download") public ResponseEntity<byte[]> download(@PathVariable UUID id,Principal user) throws IOException,GeneralSecurityException {
  Entry e=owned(id,user);byte[] data=storage.read(id,false,e.hash());
  audit.record(user.getName(),"DOWNLOAD",id.toString(),"SUCCESS");return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
   .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(e.name(),StandardCharsets.UTF_8).build().toString())
   .header(HttpHeaders.CACHE_CONTROL,"no-store").body(data);
 }
 @PostMapping("/{id}/backup") public String backup(@PathVariable UUID id,Principal user) throws IOException,GeneralSecurityException {
  Entry e=owned(id,user);storage.write(id,storage.read(id,false,e.hash()),true);
  db.update("UPDATE stored_files SET backed_up=TRUE WHERE id=? AND owner_username=?",id.toString(),user.getName());audit.record(user.getName(),"FILE_BACKUP",id.toString(),"SUCCESS");return "redirect:/files";
 }
 @PostMapping("/{id}/restore") public String restore(@PathVariable UUID id,Principal user) throws IOException,GeneralSecurityException {
  Entry e=owned(id,user);storage.write(id,storage.read(id,true,e.hash()),false);audit.record(user.getName(),"RESTORE",id.toString(),"SUCCESS");return "redirect:/files";
 }
}
