package bw.cloudguard.config;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
@org.springframework.core.annotation.Order(org.springframework.boot.autoconfigure.security.SecurityProperties.DEFAULT_FILTER_ORDER - 1)
public class LoginThrottle extends OncePerRequestFilter {
 private record Window(long start,int count){}
 private final Map<String,Window> attempts=new HashMap<>();
 private synchronized boolean allow(String ip){
  long now=System.currentTimeMillis();
  attempts.entrySet().removeIf(e->now-e.getValue().start()>=60000);
  Window w=attempts.get(ip);
  if(w==null){if(attempts.size()>=10000)return false;attempts.put(ip,new Window(now,1));return true;}
  if(w.count()>=10)return false;
  attempts.put(ip,new Window(w.start(),w.count()+1));return true;
 }
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{
  if("POST".equals(req.getMethod())&&"/login".equals(req.getServletPath())&&!allow(req.getRemoteAddr())){
   res.setHeader("Retry-After","60");res.sendError(429,"Too many login requests");return;
  }
  chain.doFilter(req,res);
 }
}
