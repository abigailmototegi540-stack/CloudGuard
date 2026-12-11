package bw.cloudguard.controller;
import jakarta.servlet.http.*;
import java.security.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
@RequestMapping("/verify-admin")
public class AdminVerification {
 private static final SecureRandom RNG=new SecureRandom();
 private static long lastSend=0;
 private static int failures=0;
 private static long lockedUntil=0;
 private static final byte[] KEY=new byte[32];
 static {RNG.nextBytes(KEY);}
 private static byte[] digest(String code) throws Exception {
  var mac=javax.crypto.Mac.getInstance("HmacSHA256");
  mac.init(new javax.crypto.spec.SecretKeySpec(KEY,"HmacSHA256"));
  return mac.doFinal(code.getBytes(StandardCharsets.UTF_8));
 }
 private boolean admin(Authentication a){return a!=null && a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN"));}
 @GetMapping public String page(Authentication a,HttpSession s){
  if(!admin(a)) return "redirect:/client/dashboard";
  if(a.getName().equals(s.getAttribute("adminVerified"))) return "redirect:/admin/dashboard";
  return "verify-admin";
 }
 @PostMapping("/send") public String send(Authentication a,HttpSession s,Model m){
  if(!admin(a)) return "redirect:/client/dashboard";
  if(a.getName().equals(s.getAttribute("adminVerified"))) return "redirect:/admin/dashboard";
  synchronized(AdminVerification.class){
   long now=System.currentTimeMillis();
   if(now<lockedUntil || now-lastSend<60000){m.addAttribute("message","Please wait before requesting another code.");return "verify-admin";}
   lastSend=now;
  }
  s.removeAttribute("otpHash");
  try {
   String code=String.format(Locale.ROOT,"%06d",RNG.nextInt(1000000));
   String sender=Objects.requireNonNull(System.getenv("BREVO_SENDER_EMAIL"));
   String key=Objects.requireNonNull(System.getenv("BREVO_API_KEY"));
   String body=new ObjectMapper().writeValueAsString(Map.of("sender",Map.of("name","CloudGuard BW Security","email",sender),"to",List.of(Map.of("email",a.getName())),"subject","CloudGuard administrator verification","textContent","Your CloudGuard verification code is "+code+". It expires in five minutes. Do not share it."));
   var req=HttpRequest.newBuilder(URI.create("https://api.brevo.com/v3/smtp/email")).timeout(Duration.ofSeconds(15)).header("api-key",key).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();
   var res=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build().send(req,HttpResponse.BodyHandlers.discarding());
   if(res.statusCode()/100!=2) throw new IllegalStateException("Delivery failed");
   s.setAttribute("otpHash",digest(code));s.setAttribute("otpExpiry",System.currentTimeMillis()+300000);s.setAttribute("otpAttempts",0);s.setAttribute("otpUser",a.getName());
   m.addAttribute("message","Code sent. Check your email.");
  } catch(Exception e){m.addAttribute("message","Unable to send code. Try again later.");}
  return "verify-admin";
 }
 @PostMapping public String verify(Authentication a,HttpSession s,HttpServletRequest request,@RequestParam String code,Model m) throws Exception {
  if(!admin(a)) return "redirect:/client/dashboard";
  synchronized(AdminVerification.class){
   long now=System.currentTimeMillis();
   if(now<lockedUntil){m.addAttribute("message","Too many attempts. Try again later.");return "verify-admin";}
   if(lockedUntil!=0){lockedUntil=0;failures=0;}
   Object expiry=s.getAttribute("otpExpiry");
   byte[] hash=(byte[])s.getAttribute("otpHash");
   if(hash==null || !(expiry instanceof Long) || now>(Long)expiry || !a.getName().equals(s.getAttribute("otpUser"))){m.addAttribute("message","Request a new code.");return "verify-admin";}
   int attempts=(Integer)s.getAttribute("otpAttempts")+1;
   s.setAttribute("otpAttempts",attempts);
   if(code.matches("[0-9]{6}") && MessageDigest.isEqual(hash,digest(code))){
    s.removeAttribute("otpHash");s.removeAttribute("otpExpiry");s.removeAttribute("otpUser");s.removeAttribute("otpAttempts");
    failures=0;request.changeSessionId();s.setAttribute("adminVerified",a.getName());s.setMaxInactiveInterval(900);return "redirect:/admin/dashboard";
   }
   if(++failures>=9){lockedUntil=now+900000;s.removeAttribute("otpHash");}
   if(attempts>=3)s.removeAttribute("otpHash");
   m.addAttribute("message","Invalid code. Request a new code after three failed attempts.");return "verify-admin";
  }
 }
}
