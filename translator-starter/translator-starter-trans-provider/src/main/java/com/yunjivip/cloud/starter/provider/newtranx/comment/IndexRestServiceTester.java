package com.yunjivip.cloud.starter.provider.newtranx.comment;


import com.yunjivip.cloud.starter.provider.newtranx.base.RestResult;
import com.yunjivip.cloud.starter.provider.newtranx.dto.LicenseKey;
import com.yunjivip.cloud.starter.provider.newtranx.dto.VoucherAnonymous;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import org.springframework.stereotype.Component;

/**
 * Created by andy on 5/12/15.
 */
@Path("/api/v1")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "默认首页面", description = "默认首页面")
public interface IndexRestServiceTester {


    @POST
    @Path("/authorization/license-key")
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation("用户授权码绑定验证")
    RestResult<String> licenseKey(LicenseKey licenseKey);

    @POST
    @Path("/authorization/access-token")
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation("用户(注册)获取Token")
    RestResult<String> accessToken(Voucher voucher);

    @POST
    @Path("/anonymous/access-token")
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation("用户(匿名)获取Token")
    RestResult<String> accessAnonymousToken(VoucherAnonymous voucher);
}
