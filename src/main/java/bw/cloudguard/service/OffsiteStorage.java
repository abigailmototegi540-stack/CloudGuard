package bw.cloudguard.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.model.*;
import java.io.IOException;
@Service
public class OffsiteStorage {
 private final String bucket,region;
 public OffsiteStorage(@Value("${CLOUDGUARD_S3_BUCKET:}") String bucket,@Value("${CLOUDGUARD_AWS_REGION:af-south-1}") String region){this.bucket=bucket;this.region=region;}
 public boolean enabled(){return !bucket.isBlank();}
 private S3Client client(){return S3Client.builder().region(Region.of(region)).build();}
 public void put(String key,byte[] bytes){
  try(var s3=client()){s3.putObject(PutObjectRequest.builder().bucket(bucket).key(key).serverSideEncryption(ServerSideEncryption.AES256).build(),RequestBody.fromBytes(bytes));}
 }
 public byte[] get(String key,int max) throws IOException {
  try(var s3=client();var in=s3.getObject(GetObjectRequest.builder().bucket(bucket).key(key).build())){
   byte[] data=in.readNBytes(max+1);if(data.length>max)throw new IOException("Remote object exceeds limit");return data;
  }
 }
}
