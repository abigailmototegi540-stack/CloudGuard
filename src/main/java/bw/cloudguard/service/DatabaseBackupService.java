package bw.cloudguard.service;
import java.nio.file.*;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
public class DatabaseBackupService {
 private final FileStorageService storage;
 private final OffsiteStorage remote;
 private final String defaultsFile,host,database;
 public DatabaseBackupService(FileStorageService storage,OffsiteStorage remote,
 @Value("${CLOUDGUARD_MYSQL_DEFAULTS_FILE:}") String defaultsFile,
 @Value("${CLOUDGUARD_MYSQL_HOST:localhost}") String host,
 @Value("${CLOUDGUARD_MYSQL_DATABASE:cloudguard}") String database){
 this.storage=storage;this.remote=remote;this.defaultsFile=defaultsFile;this.host=host;this.database=database;
 }
 public synchronized String backup() throws Exception {
  if(!remote.enabled()||defaultsFile.isBlank())throw new IllegalStateException("Configure offsite storage and MySQL backup credentials");
  if(!database.matches("[A-Za-z0-9_]+")||!host.matches("[A-Za-z0-9.:-]+"))throw new IllegalStateException("Invalid database configuration");
  Path temp=Files.createTempDirectory("cloudguard-db-");
  Path dump=temp.resolve("dump.sql"),err=temp.resolve("error.log");
  Process process=null;
  try {
   process=new ProcessBuilder("mysqldump","--defaults-extra-file="+Path.of(defaultsFile).toAbsolutePath(),"--host="+host,"--single-transaction","--no-tablespaces","--set-gtid-purged=OFF","--databases",database).redirectOutput(dump.toFile()).redirectError(err.toFile()).start();
   if(!process.waitFor(120,TimeUnit.SECONDS)){process.destroyForcibly().waitFor();throw new IllegalStateException("Database backup timed out");}
   if(process.exitValue()!=0||Files.size(dump)==0||Files.size(dump)>50L*1024*1024)throw new IllegalStateException("Database dump failed or exceeds 50 MiB");
   String key="database/"+Instant.now().toEpochMilli()+"-"+UUID.randomUUID()+".enc";
   remote.put(key,storage.encrypt(Files.readAllBytes(dump)));return key;
  } finally {if(process!=null&&process.isAlive())process.destroyForcibly().waitFor();Files.deleteIfExists(dump);Files.deleteIfExists(err);Files.deleteIfExists(temp);}
 }
}
