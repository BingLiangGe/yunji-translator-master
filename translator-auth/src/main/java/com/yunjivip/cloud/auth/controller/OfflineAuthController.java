package com.yunjivip.cloud.auth.controller;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.auth.dto.OfflineAuthDTO;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.model.DeviceVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.RsaUtil;
import com.yunjivip.cloud.dubbo.dto.CloudAppInfoDTO;
import com.yunjivip.cloud.dubbo.dto.CloudOfflineCertACtiveDTO;
import com.yunjivip.cloud.dubbo.po.user.CloudAppInfoPO;
import com.yunjivip.cloud.dubbo.service.DeviceDubboService;
import com.yunjivip.cloud.dubbo.service.admin.CloudAppInfoDubboService;
import com.yunjivip.cloud.dubbo.service.admin.CloudOfflineCertActiveDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.time.LocalDateTime;

/**
 * 离线鉴权
 *
 * @author John
 * @since 2021/11/25 9:27
 */
@Slf4j
@RestController
@RequestMapping("/offline/auth/")
public class OfflineAuthController {


    @DubboReference
    private CloudAppInfoDubboService cloudAppInfoDubboService;

    @DubboReference
    private CloudOfflineCertActiveDubboService cloudOfflineCertActiveDubboService;

    @DubboReference
    private DeviceDubboService deviceDubboService;

    /**
     * 离线证书颁发
     */
    @PostMapping("cert")
    public Response<Object> cert(@RequestBody @Valid OfflineAuthDTO offlineAuthDTO) {
        log.info("离线证书颁发==>requestParam:{}", JSON.toJSONString(offlineAuthDTO));
        try {
            String appId = offlineAuthDTO.getAppId();
            //第一步，验证APP 是否存在
            CloudAppInfoPO cloudAppInfoPO = cloudAppInfoDubboService.cert(appId);
            if (cloudAppInfoPO == null) {
                return Response.fail(ResponseStatus.APP_INFO_NOT_FOUND);
            }
            //验证app授权过期时间
            if (cloudAppInfoPO.getExpireTime() != null && cloudAppInfoPO.getExpireTime().isBefore(LocalDateTime.now())) {
                return Response.fail(ResponseStatus.APPLICATION_AUTHORIZATION_EXPIRE);
            }
            //已存在鉴权，已鉴权
            CloudOfflineCertACtiveDTO certDTO = cloudOfflineCertActiveDubboService.getCert(appId, offlineAuthDTO.getTag());
            if (certDTO != null) {
                return Response.ok(certDTO);
            }
            //第二步，验证颁发证书
            Integer count = cloudOfflineCertActiveDubboService.count(appId);
            //第三步，验证是否支持离线证书颁发
            Integer supportCertNum = cloudAppInfoPO.getSupportCertNum();
            if (supportCertNum == null) {
                return Response.fail(ResponseStatus.APPLICATION_OFFLINE_CERT_UNSUPPORTED);
            }
            if ((count + 1) > supportCertNum) {
                log.info("离线证书颁发超出数量==>总配置的数量 supportCertNum:{}，已配置的量count：{}", supportCertNum, count);
                return Response.fail(ResponseStatus.APPLICATION_OFFLINE_CERT_OVER_LIMIT);
            }
            StringBuilder sb = new StringBuilder();
            sb.append(offlineAuthDTO.getTag()).append(offlineAuthDTO.getAppId()).append(offlineAuthDTO.getTimestamp());
            String decrypt = RsaUtil.decrypt(offlineAuthDTO.getSign(), cloudAppInfoPO.getApiSecretKey());
            //第四步，验证签名
            if (!StrUtil.equals(decrypt, sb.toString())) {
                log.error("离线鉴权接口失败,用户签名:{}, 解密信息:{}", offlineAuthDTO.getSign(), decrypt);
                return Response.fail(ResponseStatus.ILLEGAL_REQUEST);
            }
            //第五步，验证设备是否存在激活可使用
            DeviceVo deviceVo = deviceDubboService.getByDeviceTag(offlineAuthDTO.getTag());
            if (deviceVo == null || !deviceVo.isActiveUse()) {
                return Response.fail(ResponseStatus.DEVICE_NOT_ACTIVATED);
            }
            String cert = RsaUtil.sign(sb.toString(), cloudAppInfoPO.getApiSecretKey());
            //保存鉴权证书
            return Response.ok(saveCert(offlineAuthDTO, cert));
        } catch (BusinessException e) {
            return Response.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.info("离线鉴权接口异常:{}", offlineAuthDTO, e);
            return Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 颁发证书记录
     *
     * @return
     */
    private CloudOfflineCertACtiveDTO saveCert(OfflineAuthDTO authDTO, String cert) {
        CloudOfflineCertACtiveDTO cloudOfflineCertACtiveDTO = CloudOfflineCertACtiveDTO.builder()
                .cert(cert)
                .tag(authDTO.getTag())
                .appId(Long.valueOf(authDTO.getAppId()))
                .timestamp(Long.valueOf(authDTO.getTimestamp()))
                .build();
        cloudOfflineCertActiveDubboService.saveCert(cloudOfflineCertACtiveDTO);
        return cloudOfflineCertACtiveDTO;
    }

    /**
     * 添加应用appid
     *
     * @param cloudAppInfoDTO
     * @return
     */
    @PostMapping("addAppInfo")
    public Response<CloudAppInfoPO> addAppInfo(@RequestBody @Valid CloudAppInfoDTO cloudAppInfoDTO) {
        CloudAppInfoPO cloudAppInfoPO = cloudAppInfoDubboService.addAppInfo(cloudAppInfoDTO);
        return Response.ok(cloudAppInfoPO);
    }

    public static void main(String[] args) {
        String publicKey = "MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAJAudWCI//ufiN99KUdEU7U3oDJmrQxVviIvB2R50t+A1MaEZeTaBkmtrCBCTyQ+ewLU9/QKuFur1J7dy1dwqL0CAwEAAQ==";
        String privateKey = "MIIBUwIBADANBgkqhkiG9w0BAQEFAASCAT0wggE5AgEAAkEAkC51YIj/+5+I330pR0RTtTegMmatDFW+Ii8HZHnS34DUxoRl5NoGSa2sIEJPJD57AtT39Aq4W6vUnt3LV3CovQIDAQABAkAkrs1KTFDkkghe5Bc2fJnXh1mIuTrZ4o7HX7O/yobuOhUllm5xXC1Sa0KI3UgUpVqP2ID6FE6M0MB25ky+hY5BAiEAwPYhKi4wS4ylgnkKb6eKGjoyZsddcBoGmS0o0TJSITUCIQC/SLubJwoLlFY8Ez8a753xm5pbF2iFUHzFqNA4IPgiaQIgD3mt3zwlE2oMPBKJC7tcEA5qzGNg0wTDUrWUeHKYs6ECIHByU0br9i3Eb8U1Ez3EarbjYCP4aMsl+5M+n9i/GN8xAiAHV2fgTy1lZQf3q0Kf4WDytqMBDozxkmqWC5WR5ZbFfg==";
        //加密
        StringBuffer sb = new StringBuffer();
        sb.append("123456").append("393999735259660288").append("1637818760268");
        String encrypt = RsaUtil.encrypt(sb.toString(), publicKey);
        //tag+timestam+appid
        String decryptS = RsaUtil.decrypt(encrypt, privateKey);
        System.out.println(encrypt);
//        System.out.println(decryptS);
        //签名 返回给前端
        String sign = RsaUtil.sign(sb.toString(), privateKey);

        //public key 验签
        String STR = RsaUtil.decrypt(encrypt, privateKey);

        System.out.println(STR);
    }
}
