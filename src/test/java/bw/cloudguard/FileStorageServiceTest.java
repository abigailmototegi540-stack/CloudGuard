package bw.cloudguard;
import bw.cloudguard.service.FileStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class FileStorageServiceTest {
 @TempDir Path root;
 @Test void backupRestoresAndTamperingFails() throws Exception {
  byte[] key=new byte[32];new java.security.SecureRandom().nextBytes(key);
  var service=new FileStorageService(root.toString(),Base64.getEncoder().encodeToString(key),new bw.cloudguard.service.OffsiteStorage("","af-south-1"));
  UUID id=UUID.randomUUID();byte[] data="test document".getBytes();String hash=service.digest(data);
  service.write(id,data,false);service.write(id,service.read(id,false,hash),true);
  service.remove(id,false);service.write(id,service.read(id,true,hash),false);
  assertArrayEquals(data,service.read(id,false,hash));
  Path p=root.resolve("primary").resolve(id+".enc");byte[] packed=Files.readAllBytes(p);packed[packed.length-1]^=1;Files.write(p,packed);
  assertThrows(java.security.GeneralSecurityException.class,()->service.read(id,false,hash));
 }
}
