import java.nio.file.*;
import java.util.*;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.spec.*;
public class RotateBackupKey {
 static byte[] key(String name){byte[] k=Base64.getDecoder().decode(Objects.requireNonNull(System.getenv(name),name));if(k.length!=32)throw new IllegalArgumentException("Expected 32-byte key");return k;}
 static Cipher cipher(int mode,byte[] key,byte[] nonce)throws Exception{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(mode,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,nonce));return c;}
 public static void main(String[] args)throws Exception{
  if(args.length!=2)throw new IllegalArgumentException("Usage: java tools/RotateBackupKey.java old.enc new.enc");
  byte[] old=key("CLOUDGUARD_STORAGE_KEY"),next=key("CLOUDGUARD_NEW_STORAGE_KEY");
  if(Arrays.equals(old,next))throw new IllegalArgumentException("Keys must differ");
  Path input=Path.of(args[0]),output=Path.of(args[1]);
  long size=Files.size(input);if(size<28||size>50L*1024*1024+28)throw new IllegalArgumentException("Invalid backup size");
  byte[] packed=Files.readAllBytes(input);
  byte[] plain=cipher(Cipher.DECRYPT_MODE,old,Arrays.copyOf(packed,12)).doFinal(Arrays.copyOfRange(packed,12,packed.length));
  byte[] nonce=new byte[12];new SecureRandom().nextBytes(nonce);
  byte[] encrypted=cipher(Cipher.ENCRYPT_MODE,next,nonce).doFinal(plain);
  if(!Arrays.equals(plain,cipher(Cipher.DECRYPT_MODE,next,nonce).doFinal(encrypted)))throw new IllegalStateException("Verification failed");
  byte[] result=new byte[12+encrypted.length];System.arraycopy(nonce,0,result,0,12);System.arraycopy(encrypted,0,result,12,encrypted.length);
  Files.write(output,result,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);
  Arrays.fill(plain,(byte)0);Arrays.fill(old,(byte)0);Arrays.fill(next,(byte)0);
  System.out.println("New encrypted copy created; original unchanged.");
 }
}
