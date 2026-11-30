package bw.cloudguard.config;
import bw.cloudguard.service.AuditService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.stereotype.Component;
@Component
public class LoginAudit {
 private final AuditService audit;
 public LoginAudit(AuditService audit){this.audit=audit;}
 @EventListener public void success(AuthenticationSuccessEvent e){record(e.getAuthentication().getName(),"SUCCESS");}
 @EventListener public void failure(AbstractAuthenticationFailureEvent e){record(e.getAuthentication().getName(),"FAILED");}
 private void record(String name,String result){try{audit.record(name.substring(0,Math.min(254,name.length())),"LOGIN",null,result);}catch(RuntimeException e){org.slf4j.LoggerFactory.getLogger(LoginAudit.class).warn("Unable to record login audit event");}}
}
