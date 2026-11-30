package bw.cloudguard.service;

import java.io.IOException;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class FileStorageService {
 private final Path root;
 private final String encodedKey;
 private final SecureRandom random = new SecureRandom();
 public FileStorageService(@Value("${cloudguard.storage.root:./cloudguard-data}") String root,
 @Value("${CLOUDGUARD_STORAGE_KEY:}") String key) {
  this.root=Path.of(root).toAbsolutePath().normalize(); this.encodedKey=key;
 }
 private Path path(UUID id, boolean backup) throws IOException {
  Path dir=root.resolve(backup?"backup":"primary"); Files.createDirectories(dir);
  return dir.resolve(id+".enc");
 }
 private Cipher cipher(int mode, byte[] nonce) throws GeneralSecurityException {
  byte[] key;
  try {key=Base64.getDecoder().decode(encodedKey);} catch(IllegalArgumentException e){throw new GeneralSecurityException("Invalid storage key",e);}
  if(key.length!=32) throw new GeneralSecurityException("Configure a 32-byte Base64 storage key");
  Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
  c.init(mode,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,nonce));return c;
 }
 public String digest(byte[] data) throws GeneralSecurityException {
  return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
 }
 public void write(UUID id, byte[] data, boolean backup) throws IOException,GeneralSecurityException {
  byte[] nonce=new byte[12];random.nextBytes(nonce);
  byte[] encrypted=cipher(Cipher.ENCRYPT_MODE,nonce).doFinal(data);
  byte[] packed=new byte[nonce.length+encrypted.length];
  System.arraycopy(nonce,0,packed,0,12);System.arraycopy(encrypted,0,packed,12,encrypted.length);
  Path target=path(id,backup), temp=Files.createTempFile(target.getParent(),"upload-",".tmp");
  try {Files.write(temp,packed);Files.move(temp,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
  finally {Files.deleteIfExists(temp);}
 }
 public byte[] read(UUID id,boolean backup,String expected) throws IOException,GeneralSecurityException {
  Path p=path(id,backup);
  if(Files.size(p)>10*1024*1024+28) throw new IOException("Invalid stored size");
  byte[] packed=Files.readAllBytes(p);
  if(packed.length<28) throw new IOException("Invalid encrypted file");
  byte[] data=cipher(Cipher.DECRYPT_MODE,Arrays.copyOf(packed,12)).doFinal(Arrays.copyOfRange(packed,12,packed.length));
  if(!digest(data).equals(expected)) throw new GeneralSecurityException("Integrity check failed");
  return data;
 }
 public void remove(UUID id,boolean backup) throws IOException {Files.deleteIfExists(path(id,backup));}
}
