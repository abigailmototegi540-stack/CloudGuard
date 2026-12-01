package bw.cloudguard.controller;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
public class AdminController {
 @GetMapping("/admin/status") public Map<String,String> status(){return Map.of("access","ADMIN");}
}
