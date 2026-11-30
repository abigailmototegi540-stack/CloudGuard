package bw.cloudguard;
import bw.cloudguard.config.LoginThrottle;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.*;
import static org.junit.jupiter.api.Assertions.*;
class LoginThrottleTest {
 @Test void limitsRepeatedLoginPosts() throws Exception {
  var filter=new LoginThrottle();
  for(int i=0;i<11;i++){
   var req=new MockHttpServletRequest("POST","/login");req.setServletPath("/login");req.setRemoteAddr("192.0.2.1");
   var res=new MockHttpServletResponse();
   filter.doFilter(req,res,new MockFilterChain());
   assertEquals(i<10?200:429,res.getStatus());
  }
 }
}
