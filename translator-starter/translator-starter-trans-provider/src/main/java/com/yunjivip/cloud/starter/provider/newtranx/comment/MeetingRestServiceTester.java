package com.yunjivip.cloud.starter.provider.newtranx.comment;

import com.yunjivip.cloud.starter.provider.newtranx.base.RestResult;
import com.yunjivip.cloud.starter.provider.newtranx.dto.ClientHead;
import com.yunjivip.cloud.starter.provider.newtranx.dto.Figure;
import com.yunjivip.cloud.starter.provider.newtranx.dto.Meeting;
import com.yunjivip.cloud.starter.provider.newtranx.dto.MeetingCreateVo;
import com.yunjivip.cloud.starter.provider.newtranx.dto.RepairConfigDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import java.io.IOException;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * ${DESCRIPTION}
 *
 * @author wangweibin
 * @create 2019-05-05 4:46 PM
 **/
@Path("/api/v1/meeting")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "会议Restful", description = "会议Restful")
public interface MeetingRestServiceTester {

    @GET
    @Path("/me")
    @ApiOperation(value = "获取当前用户创建的会议", notes = "若用户创建的会议有未结束的, 则直接加入会议")
    public RestResult<List<Meeting>> meetingme(@HeaderParam("X-OAUTH-TOKEN") String token);

/*    @GET
    @Path("/participating")
    @ApiOperation(value = "获取用户正在参与的会议", notes = "获取用户正在参与的会议")
    public RestResult<MeetingRegressVo> meetingparticipating(@HeaderParam("X-OAUTH-TOKEN") String token);*/

    @GET
    @Path("/{code}/qrcode")
    @ApiOperation(value = "生成二维码", notes = "会议编码转换为二维码, 二维码格式为: png, 高度: 500, 宽度 500")
    @Produces("image/png")
    public Response createMeetingQrcode(@ApiParam("会议编码") @PathParam("code") String code);

//    @POST
//    @Path("/qrcode")
//    @ApiOperation(value = "识别二维码", notes = "识别上传图片中的二维码, 返回会议编码")
//    @Consumes(MediaType.MULTIPART_FORM_DATA)
//    public RestResult<String> parseMeetingQrcode(@FormDataParam("file") InputStream inputStream,
//                                                 @FormDataParam("file") FormDataContentDisposition disposition);

    @GET
    @Path("/{code}/synthesis/{fragmentId}/{segment}/mp3")
    @ApiOperation(value = "播放合成的语音", notes = "播放合成的语音")
    @Produces("audio/mp3")
    public Response playMeetingSynthesis(@ApiParam("会议编码") @PathParam("code") String code,
                                         @ApiParam("fragmentId") @PathParam("fragmentId") Integer fragmentId,
                                         @ApiParam("segment") @PathParam("segment") Integer segment);

    @GET
    @Path("/{code}/client")
    @ApiOperation(value = "获取当前用户的客户端信息")
    public RestResult<ClientHead> findMeetingClient(@HeaderParam("X-OAUTH-TOKEN") String token,
                                                    @ApiParam("会议编码") @PathParam("code") String code);

    @POST
    @Transactional
    @Path("/{code}/name/{name}/clone")
    @ApiOperation(value = "复制会议", notes = "复制后的会议配置（字幕配置、校正配置、角色和语种、识别热词、替换词对等），将完全沿用之前会议的的配置")
    public RestResult<Meeting> cloneMeetingWithCreate(@HeaderParam("X-OAUTH-TOKEN") String token,
                                                      @ApiParam("会议编码") @PathParam("code") String code,
                                                      @ApiParam("会议名称") @PathParam("name") String name);

    @POST
    @Path("/")
    @ApiOperation(value = "创建会议")
    @Transactional
    public RestResult<Meeting> createMeeting(@HeaderParam("X-OAUTH-TOKEN") String token,
                                             MeetingCreateVo meetingVo);

//    @GET
//    @Path("/configure")
//    @ApiOperation(value = "获取全局设置信息")
//    public RestResult<Configure> configure() {
//        return RestResult.SUCCESS(Constant.ResultCode.SUCCESS,this.configureService.findOne(), "操作");
//    }

    /**
     * 保存校正配置
     *
     * @return
     * @date 2016年9月29日 下午6:59:46
     */
    @PUT
    @Transactional
    @Path("/{code}/repair/config")
    @ApiOperation(value = "保存校正配置")
    public RestResult<Meeting> updateMeetingRepairConfig(@ApiParam("会议编码") @PathParam("code") String code,
                                                         RepairConfigDto repairConfigDto);

/*    @POST
    @Path("/page")
    @ApiOperation(value = "分页查询会议列表记录")
    public RestResult<Page<Meeting>> findMeetingPage(@HeaderParam("X-OAUTH-TOKEN") String token,
                                                     PageFilterVo<MeetingFilterVo> pageVo);*/


    /**
     * 查询用户所有正在进行的会议
     *
     * @return
     * @date 2016年9月29日 下午6:59:46
     */
    @POST
    @Path("/findAll")
    @ApiOperation(value = "查询所有正在进行的会议")
    public RestResult<List<Meeting>> findMeetingRuningAll();

//    @GET
//    @Path("/{code}/info")
//    @ApiOperation(value = "会议相关设置")
//    public RestResult<Meeting> findInfo(@HeaderParam("X-OAUTH-TOKEN") String token,
//                                              @ApiParam("会议编码") @PathParam("code") String code) {
//
////        MeetingInfoVo meeting = Converter.copyProperties(new MeetingInfoVo(), this.meetingService.findByCode(code));
////
////        Room room = this.roomEngine.getRoom(code);
////
////        Collection<CacheData<ClientHead>> values = room.getNamespace().values();
////
////        ClientStats clientStats = new ClientStats();
////        clientStats.setSize(values.size());
////
////        Map<String, Integer> languages = new HashMap<>();
////        Map<String, Integer> userAgents = new HashMap<>();
////        Map<String, Integer> consumes = new HashMap<>();
////
////        for (CacheData<ClientHead> data : values) {
////            ClientHead clientHead = data.getData();
////
////            // 语种
////            Integer languageSize = languages.get(clientHead.getLanguage());
////
////            if (languageSize == null) {
////                languages.put(clientHead.getLanguage(), languageSize = new Integer(0));
////            }
////
////            languageSize++;
////
////            // 客户端类型
////            Integer userAgentSize = userAgents.get(clientHead.getUserAgent().getDesc());
////
////            if (userAgentSize == null) {
////                userAgents.put(clientHead.getUserAgent().getDesc(), userAgentSize = new Integer(0));
////            }
////
////            userAgentSize++;
////
////            // 功能
////            String key = "字幕";
////
////            if (clientHead.getAudio() == Constant.AudioType.machine || clientHead.getAudio() == Constant.AudioType.manual) {
////                key = "字幕+译音";
////            }
////
////            Integer consumeSize = consumes.get(key);
////            if (consumeSize == null) {
////                consumes.put(key, consumeSize = new Integer(0));
////            }
////            consumeSize++;
////        }
////
////        clientStats.setConsumes(consumes);
////        clientStats.setLanguages(languages);
////        clientStats.setUserAgents(userAgents);
////
////        meeting.setClientStats(clientStats);
////
//        return RestResult.SUCCESS(Constant.ResultCode.SUCCESS,this.meetingService.findByCode(code), "操作");
//    }

    @GET
    @Path("/code/{code}")
    @ApiOperation("根据会议编码查询会议详细信息")
    public RestResult<Meeting> findMeetingDetailByCode(@ApiParam("会议编码") @PathParam("code") String code);

    @GET
    @Path("/{id}")
    @ApiOperation("根据会议ID查询会议详细信息")
    public RestResult<Meeting> findMeetingDetail(@ApiParam("id") @PathParam("id") String id);

    @GET
    @Path("/{code}/clients")
    @ApiOperation("观众列表")
    public RestResult<List<ClientHead>> findMeetingClients(@ApiParam("会议编码") @PathParam("code") String code);

//    @POST
//    @Path("/{code}/clients")
//    @ApiOperation("观众列表")
//    public RestResult<Page<ClientHead>> findClients(@ApiParam("会议编码") @PathParam("code") String code,
//                                                    AutomaticSearch filter) {
//
//        Meeting meeting = this.meetingService.findByCode(code);
//
//        List<ClientHead> clients = new ArrayList<>();
//
//        Room room = this.roomEngine.getRoomQuiet(code);
//
//        filter.fields("nickname", "userName", "roleName", "language")
//                .conditionBuilder()
//                .eq("meetingId", meeting.getId());
//
//        Page<Client> page = this.clientService.page(filter);
//
//        page.getContent().stream().forEach(client -> {
//            ClientHead clientHead = Utils.copy(new ClientHead(), client);
//            ClientHead roomClientHead = room == null ? null : room.getClientHeadByUserId(client.getUserId());
//            clientHead.setParticipate(roomClientHead == null ? Constant.ParticipateStatus.retreat : roomClientHead.getParticipate());
//            clients.add(clientHead);
//        });
//
//        Page<ClientHead> page2 = new PageImpl(clients, page.getPageable(), page.getTotalElements());
//
////        if (room != null) {
////            for (CacheData<ClientHead> clientHead : room.getNamespace().getData().values()) {
////                clients.add(clientHead.getData());
////            }
////        } else {
////            Meeting meeting = this.meetingService.findByCode(code);
////
////            List<Client> values = this.clientService.findByMeetingId(meeting.getId());
////        }
//
//        return RestResult.SUCCESS(Constant.ResultCode.SUCCESS,page2, "操作");
//    }

    @DELETE
    @Path("/{code}/kickout/{ticket}")
    @ApiOperation(value = "踢出会议")
    public RestResult<String> kickoutMeetingClient(@ApiParam("会议编码") @PathParam("code") String code,
                                                   @ApiParam("用户名") @PathParam("ticket") String ticket);

    @DELETE
    @Path("/{code}/retreat")
    @ApiOperation(value = "退出会议")
    public RestResult<String> retreatMeetingClient(@HeaderParam("X-OAUTH-TOKEN") String token,
                                                   @ApiParam("会议编码") @PathParam("code") String code);

//    @PUT
//    @Path("/{code}/correction/{paragraphId}")
//    @ApiOperation(value = "修正语音识别结果", notes = "语音识别错误时, 修改识别结果, 目前只支持完成识别后的语句的修改, 不涉及中间识别语句")
//    public RestResult<String> updateCorrection(@ApiParam("会议编码") @PathParam("code") String code,
//                                               @ApiParam("语句ID") @PathParam("paragraphId") int paragraphId,
//                                               @ApiParam("修正后内容") CorrectionVo correctionVo) {
//
//        this.roomEngine.correction(code, paragraphId, correctionVo.getText());
//
//        return RestResult.SUCCESS(Constant.ResultCode.SUCCESS,"语句修改成功", "操作");
//    }
//
//    @PUT
//    @Path("/{code}/broadcast/{paragraphId}")
//    @ApiOperation(value = "广播修正后的识别结果", notes = "管理员确定发送修正后的识别结果到所有的参会者")
//    public RestResult<String> dobroadcastcontent(@HeaderParam("X-OAUTH-TOKEN") String token,
//                                                 @ApiParam("会议编码") @PathParam("code") String code,
//                                                 @ApiParam("语句ID") @PathParam("paragraphId") int paragraphId,
//                                                 @ApiParam("修正后内容") CorrectionVo correctionVo) {
//        Subject principal = this.principalService.SubjecttPrincipal(token);
//
//        this.roomEngine.broadcast(code, principal, paragraphId, correctionVo.getText());
//
//        return RestResult.SUCCESS(Constant.ResultCode.SUCCESS,"识别结果广播成功", "操作");
//    }
//
//    @PUT
//    @Path("/{code}/broadcast/{language}/{paragraphId}")
//    @ApiOperation(value = "广播修正后的翻译结果", notes = "管理员确定发送修正后识别结果到所有的参会者")
//    public RestResult<String> dotranslatedcontent(@HeaderParam("X-OAUTH-TOKEN") String token,
//                                                  @ApiParam("会议编码") @PathParam("code") String code,
//                                                  @ApiParam("语句ID") @PathParam("paragraphId") int paragraphId,
//                                                  @ApiParam("译文语种") @PathParam("language") String language,
//                                                  @ApiParam("修正后内容") CorrectionVo correctionVo) {
//        Subject principal = this.principalService.SubjecttPrincipal(token);
//
//        this.roomEngine.broadcast(code, principal, paragraphId, language, correctionVo.getText());
//
//        return RestResult.SUCCESS(Constant.ResultCode.SUCCESS,"译文结果广播成功", "操作");
//    }

    @PUT
    @Path("/{code}/punctuation/{paragraphId}/{segment}/{offset}")
    @ApiOperation(value = "人工断行", notes = "对未机器断行的长文本进行人工(逻辑)断行")
    public RestResult<String> punctuationParagraph(@HeaderParam("X-OAUTH-TOKEN") String token,
                                                   @ApiParam("会议编码") @PathParam("code") String code,
                                                   @ApiParam("语句ID") @PathParam("paragraphId") int paragraphId,
                                                   @ApiParam("分片序号") @PathParam("segment") int segment,
                                                   @ApiParam("从段落开头[offset]个字符分段") @PathParam("offset") int offset);

/*    @PUT
    @Path("/{code}/repair/{paragraphId}")
    @ApiOperation(value = "修正语音识别结果", notes = "语音识别错误时, 修改识别结果, 目前只支持完成识别后的语句的修改, 不涉及中间识别语句")
    public RestResult<String> repaircontentMeeting(@HeaderParam("X-OAUTH-TOKEN") String token,
                                                   @ApiParam("会议编码") @PathParam("code") String code,
                                                   @ApiParam("语句ID") @PathParam("paragraphId") int paragraphId,
                                                   @ApiParam("修正后内容") CorrectionVo correctionVo);*/

 /*   @PUT
    @Path("/{code}/repair/{language}/{paragraphId}")
    @ApiOperation(value = "修正机翻结果", notes = "修改指定语种的译文结果")
    public RestResult<String> repairtranslatedMeeting(@HeaderParam("X-OAUTH-TOKEN") String token,
                                                      @ApiParam("会议编码") @PathParam("code") String code,
                                                      @ApiParam("语句ID") @PathParam("paragraphId") int paragraphId,
                                                      @ApiParam("译文语种") @PathParam("language") String language,
                                                      @ApiParam("修正后内容") CorrectionVo correctionVo);*/

    @PUT
    @Path("/{code}/toggle/figure/{id}")
    @ApiOperation(value = "切换角色")
    public RestResult<Figure> toggleMeetingFigure(@HeaderParam("X-OAUTH-TOKEN") String token,
                                                  @ApiParam("会议编码") @PathParam("code") String code,
                                                  @ApiParam("角色 ID") @PathParam("id") String id);

    @PUT
    @Path("/{code}/toggle/language/{language}")
    @ApiOperation(value = "切换主讲语种")
    public RestResult<String> toggleMeetingLanguage(@HeaderParam("X-OAUTH-TOKEN") String token,
                                                    @ApiParam("会议编码") @PathParam("code") String code,
                                                    @ApiParam("使用的语言") @PathParam("language") String language);

//    @PUT
//    @Path("/{code}/language/{languageId}")
//    @ApiOperation(value = "修改会议使用的语言对", notes = "修改语言对, 并返回会议使用的所有语言对, 不能修改原文语言")
//    public RestResult<List<Language>> updateMeetingLanguage(@ApiParam("会议编码") @PathParam("code") String code,
//                                                            @ApiParam("删除的语言对ID") @PathParam("languageId") String languageId,
//                                                            Language language) {
//
//        List<Language> languages = this.meetingService.updateLanguage(code, language);
//
//        Room room = this.roomEngine.getRoom(code);
//
//        languages.stream()
//                .forEach(lang -> {
//                    room.getLanguages().put(lang.getOriginal(), lang);
//                });
//
////        this.roomEngine.updateMasterLanguage(code, language);
//
//        return RestResult.SUCCESS(Constant.ResultCode.SUCCESS,languages, "操作");
//    }

//    @DELETE
//    @Path("/{code}/language/{languageId}")
//    @ApiOperation(value = "删除会议使用的语言对", notes = "标记状态business=false")
//    public RestResult<List<Language>> dellanguage(@ApiParam("会议编码") @PathParam("code") String code,
//                                                  @ApiParam("删除的语言对ID") @PathParam("languageId") String languageId) {
//
//        List<Language> languages = this.meetingService.deleteLanguage(code, languageId);
//
//        return RestResult.SUCCESS(Constant.ResultCode.SUCCESS,languages, "操作");
//    }

    @PUT
    @Path("/{code}/toggle/audio/{audio}")
    @ApiOperation(value = "收听音频设置")
    public RestResult<String> updateMeetingAudio(@HeaderParam("X-OAUTH-TOKEN") String token,
                                                 @ApiParam("会议编码") @PathParam("code") String code,
                                                 @ApiParam("收听的音频") @PathParam("audio") String audio);

    @GET
    @Path("/{code}/mute")
    @ApiOperation(value = "静音", notes = "静音后不后端不再接收语音流")
    public RestResult<String> putmuteMeeting(@ApiParam("会议编码") @PathParam("code") String code);

    @GET
    @Path("/{code}/cancel/mute")
    @ApiOperation(value = "取消静音", notes = "取消静音设置")
    public RestResult<String> putcancelMuteMeeting(@ApiParam("会议编码") @PathParam("code") String code);

    @DELETE
    @Path("/{code}/close")
    @ApiOperation("结束会议")
    public RestResult<String> closeMeeting(@HeaderParam("X-OAUTH-TOKEN") String token,
                                           @ApiParam("会议编码") @PathParam("code") String code);

//    @POST
//    @Path("/{code}/upload")
//    @ApiOperation(value = "上传客户端本地配置文件", notes = "用于复制会议时还原本地环境")
//    @Consumes(MediaType.MULTIPART_FORM_DATA + ";charset=utf-8")
//    public RestResult<String> handleFileUploadMeeting(@ApiParam("会议编码") @PathParam("code") String code,
//                                                      @FormDataParam("file") InputStream inputStream,
//                                                      @FormDataParam("file") FormDataContentDisposition fileMetaData);

    @POST
    @Path("/{code}/config/file")
    @ApiOperation(value = "下载客户端本地配置文件", notes = "下载客户端上传的配置文件")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response downloaConfigFileMeeting(@ApiParam("会议编码") @PathParam("code") String code) throws IOException;

}
