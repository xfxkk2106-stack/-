package com.monitor.utils;

import com.monitor.config.MinioConfig;
import io.minio.*;
import io.minio.errors.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * @author qxk
 * @create 2022-05-06-14:05
 */
@Component
public class MinioUtils {
    @Autowired
    private MinioClient minioClient;

    @Autowired
    private MinioConfig minioConfig;

    @Value("${minio.bucketName}")
    private String bucketName;


    /*
        判断bucket是否存在,不存在则创建
     */
    public void existBucket(String name) {
        try {
            boolean b = minioClient.bucketExists(BucketExistsArgs.builder().bucket(name).build());
            if (!b) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(name).build());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 创建存储 bucket
     */
    public Boolean makeBucket(String bucketName) {
        try {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    /**
     * 删除存储bucket
     */
    public Boolean removeBucket(String bucketName) {
        try {
            minioClient.removeBucket(RemoveBucketArgs.builder().bucket(bucketName).build());
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    /**
     * 上传多个文件
     */
    public String upload(MultipartFile file) {

        if (file == null)
            return null;

        try {
            String fileName = file.getOriginalFilename();

            //如果用户没有上传图片
            if (("").equals(fileName.trim()))
                return null;

            /**
             * 切割时间 方便管理
             */
            String[] split = new SimpleDateFormat("yyyy-MM-dd").format(new Date()).split("-");

            /**
             文件存储
             */
            String s = UUID.randomUUID().toString();


            //uuid 防止重复
            PutObjectArgs objectArgs = PutObjectArgs.builder().
                    object("r" + split[0] + "/" + split[1] + "/" + split[2] + "/" + s + fileName)
                    .bucket("fzdz")
                    .contentType(file.getContentType())
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .build();
            minioClient.putObject(objectArgs);

            /*
            获取路径
             */
            String path = minioConfig.getEndpoint() + "/" + bucketName + "/r" + split[0] + "/" + split[1] + "/" + split[2] + "/" + s + fileName;

            return path;

        } catch (IOException | ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException | InvalidResponseException | NoSuchAlgorithmException | XmlParserException e) {
            e.printStackTrace();
            return null;
        } catch (ServerException e) {
            e.printStackTrace();
            return null;
        }

    }

    public ObjectWriteResponse uploadFile(String fileName, InputStream inputStream) throws IOException, ServerException, InsufficientDataException, InternalException, InvalidResponseException, InvalidKeyException, NoSuchAlgorithmException, XmlParserException, ErrorResponseException {
        String[] split = new SimpleDateFormat("yyyy-MM-dd").format(new Date()).split("-");
        return minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket("fzdz")
                        .object("r" + split[0] + "/" + split[1] + "/" + split[2] + "/" + UUID.randomUUID().toString()+ fileName)
                        .stream(inputStream, inputStream.available(), -1)
                        .build());
    }

    public ObjectWriteResponse uploadFile(String objectName, String fileName) throws IOException, ServerException, InsufficientDataException, InternalException, InvalidResponseException, InvalidKeyException, NoSuchAlgorithmException, XmlParserException, ErrorResponseException {
        return minioClient.uploadObject(
                UploadObjectArgs.builder()
                        .bucket("fzdz")
                        .object(objectName)
                        .filename(fileName)
                        .build());
    }


}
