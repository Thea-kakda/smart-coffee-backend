package com.smartcoffee.infrastructure.storage;
import java.io.InputStream; import java.net.URI; import java.time.Duration;
public interface ObjectStorageService { ObjectMetadata upload(String bucket,String key,String contentType,long size,InputStream data); URI signedGetUrl(String bucket,String key,Duration ttl); void delete(String bucket,String key); }
