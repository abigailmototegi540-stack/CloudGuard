package bw.cloudguard.service;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
@Service
public class BackupScheduler {
 private final JdbcTemplate db; private final FileStorageService storage; private final DatabaseBackupService database; private final AuditService audit; private final boolean enabled;
 public BackupScheduler(JdbcTemplate db,FileStorageService storage,DatabaseBackupService database,AuditService audit,@Value("${cloudguard.schedule.enabled:false}") boolean enabled){this.db=db;this.storage=storage;this.database=database;this.audit=audit;this.enabled=enabled;}
 @Scheduled(cron="${cloudguard.schedule.cron:0 0 2 * * *}",zone="Africa/Gaborone")
 public void run(){
  if(!enabled)return;
  for(var row:db.queryForList("SELECT id,sha256 FROM stored_files")){
   String id=row.get("id").toString();
   try{UUID uuid=UUID.fromString(id);storage.write(uuid,storage.read(uuid,false,row.get("sha256").toString()),true);db.update("UPDATE stored_files SET backed_up=TRUE WHERE id=?",id);audit.record("SYSTEM","FILE_BACKUP",id,"SUCCESS");}
   catch(Exception e){audit.record("SYSTEM","FILE_BACKUP",id,"FAILED");}
  }
  try{String key=database.backup();audit.record("SYSTEM","DATABASE_BACKUP",key,"SUCCESS");}
  catch(Exception e){audit.record("SYSTEM","DATABASE_BACKUP",null,"FAILED");}
 }
}
