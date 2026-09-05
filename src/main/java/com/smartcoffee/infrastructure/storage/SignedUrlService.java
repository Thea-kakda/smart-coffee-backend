package com.smartcoffee.infrastructure.storage;
import java.net.URI; import java.time.Duration; import org.springframework.stereotype.Service;
@Service public class SignedUrlService { private final ObjectStorageService storage; public SignedUrlService(ObjectStorageService storage){this.storage=storage;} public URI privateDownload(String bucket,String key){return storage.signedGetUrl(bucket,key,Duration.ofMinutes(10));} }
