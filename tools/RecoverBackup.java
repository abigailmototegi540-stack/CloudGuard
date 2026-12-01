import java.nio.file.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;
public class RecoverBackup {
 public static void main(String[] args)throws Exception{
  if(args.length!=2)throw new IllegalArgumentException("Usage: java RecoverBackup.java encrypted-file new-output-file");
  byte[] key=Base64.getDecoder().decode(Objects.requireNonNull(System.getenv("CLOUDGUARD_STORAGE_KEY"),"Missing key"));
  if(key.length!=32)throw new IllegalArgumentException("Invalid key length");
  Path input=Path.of(args[0]),output=Path.of(args[1]);
  if(Files.size(input)>50L*1024*1024+28)throw new IllegalArgumentException("Backup exceeds limit");
  byte[] packed=Files.readAllBytes(input);
  if(packed.length<28)throw new IllegalArgumentException("Invalid backup");
  Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
  cipher.init(Cipher.DECRYPT_MODE,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,Arrays.copyOf(packed,12)));
  byte[] plain=cipher.doFinal(Arrays.copyOfRange(packed,12,packed.length));
  Files.write(output,plain,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);
  System.out.println("Authenticated backup recovered to new file.");
 }
}
