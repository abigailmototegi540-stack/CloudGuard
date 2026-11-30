package bw.cloudguard.service;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Service
public class BackupNotification {
 private final ObjectProvider<JavaMailSender> sender;
 private final String recipient,from;
 public BackupNotification(ObjectProvider<JavaMailSender> sender,@Value("${CLOUDGUARD_ALERT_TO:}") String recipient,@Value("${CLOUDGUARD_ALERT_FROM:}") String from){this.sender=sender;this.recipient=recipient;this.from=from;}
 public void report(int success,int failed,boolean databaseOk){
  if(recipient.isBlank()||from.isBlank())return;
  try{
   JavaMailSender mail=sender.getIfAvailable();if(mail==null)return;
   SimpleMailMessage message=new SimpleMailMessage();message.setTo(recipient);message.setFrom(from);
   message.setSubject("CloudGuard scheduled backup report");
   message.setText("File backups succeeded: "+success+"\nFile backups failed: "+failed+"\nDatabase backup: "+(databaseOk?"Succeeded":"Failed or unavailable"));
   mail.send(message);
  }catch(RuntimeException e){org.slf4j.LoggerFactory.getLogger(BackupNotification.class).warn("Backup notification delivery failed");}
 }
}
