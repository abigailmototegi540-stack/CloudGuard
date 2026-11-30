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
  Process process=new ProcessBuilder("mysqldump","--defaults-extra-file="+Path.of(defaultsFile).toAbsolutePath(),"--host="+host,"--single-transaction","--no-tablespaces","--set-gtid-purged=OFF","--databases",database).redirectError(ProcessBuilder.Redirect.DISCARD).start();
  try(var executor=java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()){
   var reader=executor.submit(()->{try(var in=process.getInputStream()){return in.readNBytes(50*1024*1024+1);}});
   try {
    byte[] dump=reader.get(120,TimeUnit.SECONDS);
    try {
     if(dump.length==0||dump.length>50*1024*1024)throw new IllegalStateException("Database dump empty or exceeds 50 MiB");
     if(!process.waitFor(5,TimeUnit.SECONDS)||process.exitValue()!=0)throw new IllegalStateException("Database dump failed");
     String key="database/"+Instant.now().toEpochMilli()+"-"+UUID.randomUUID()+".enc";
     remote.put(key,storage.encrypt(dump));return key;
    }finally{java.util.Arrays.fill(dump,(byte)0);}
   }finally{if(process.isAlive())process.destroyForcibly();reader.cancel(true);}
  }
 }
}
