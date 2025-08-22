package cn.cgs.ymcc.web.controller;

import cn.cgs.ymcc.result.JSONResult;
import com.aliyun.oss.*;
import com.aliyun.oss.common.auth.CredentialsProviderFactory;
import com.aliyun.oss.common.auth.EnvironmentVariableCredentialsProvider;
import com.aliyun.oss.common.comm.SignVersion;
import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.OSSObjectSummary;
import com.aliyun.oss.model.ObjectListing;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

@RestController
@RequestMapping("/oss")
public class OSSController {
    @PostMapping("/uploadFile")
    public JSONResult uploadFile(@RequestParam MultipartFile fileName) {
        //返回值：当前上传地址 String : url
        // Endpoint以华东1（杭州）为例，填写为https://oss-cn-hangzhou.aliyuncs.com，其它Region请按实际情况填写。
        String endpoint = "https://oss-cn-hangzhou.aliyuncs.com";
        String bucketName = ("sanqi-ymccs");
        // 填写Bucket所在地域。以华东1（杭州）为例，Region填写为cn-hangzhou。
        String region = "cn-hangzhou";

        // 从环境变量中获取访问凭证。运行本代码示例之前，请先配置环境变量
        /*EnvironmentVariableCredentialsProvider credentialsProvider =
                CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();
*/
        // 创建OSSClient实例。
        // 当OSSClient实例不再使用时，调用shutdown方法以释放资源。
        ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
        // 显式声明使用 V4 签名算法
        clientBuilderConfiguration.setSignatureVersion(SignVersion.V4);
        OSS ossClient = new OSSClientBuilder()
                .build(endpoint, "LTAI5t9SnCAxvFr1d7uhFKrF",
                        "TSBXc9GUL3dkZQ4g9DpkJTcDQiMk5J");
        try {
            // 2. 上传文件
            String format = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            //获取后缀
            String substring = fileName.getOriginalFilename().substring(fileName.getOriginalFilename().lastIndexOf("."));
            String objectName = format + "/" + System.currentTimeMillis() + substring;
            ossClient.putObject(bucketName, objectName, fileName.getInputStream());
            System.out.println("文件 " + objectName + " 上传成功。");

            //https://sanqi-ymccs.oss-cn-hangzhou.aliyuncs.com/2025/08/18/1755498063551.jpg
            return JSONResult.success("https://sanqi-ymccs.oss-cn-hangzhou.aliyuncs.com/" + objectName);


        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
        return JSONResult.error("文件上传失败");
    }

}
