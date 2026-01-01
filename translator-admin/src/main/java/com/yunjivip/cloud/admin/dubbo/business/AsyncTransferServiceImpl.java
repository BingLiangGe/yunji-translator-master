package com.yunjivip.cloud.admin.dubbo.business;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.business.AsyncTransferMapper;
import com.yunjivip.cloud.admin.model.business.AsyncTransfer;
import com.yunjivip.cloud.core.enums.AsyncTransferStatusEnum;
import com.yunjivip.cloud.core.enums.AsyncTransferTypeEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.service.business.AsyncTransferService;
import com.yunjivip.cloud.dubbo.vo.trans.AsyncTransVO;
import com.yunjivip.cloud.dubbo.vo.trans.AsyncTransferResultVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 录音转写service
 *
 * @author: zsl
 * @date: 2021-07-19
 */
@Slf4j
@DubboService
public class AsyncTransferServiceImpl extends ServiceImpl<AsyncTransferMapper, AsyncTransfer> implements AsyncTransferService {

    private final static long MIN = 1L * 60 * 1000;

    private final static long MAX = 60L * 60 * 1000;

    @Override
    public String createTask(String userId, String ossFile,String fileName, Integer fromId, Integer toId, String appId) {
        String orderNo = SnowFlake.nextStrId();
        AsyncTransfer asyncTransfer = new AsyncTransfer();
        asyncTransfer.setOrderNo(orderNo);
        asyncTransfer.setFromId(fromId);
        asyncTransfer.setFileName(fileName);
        asyncTransfer.setToId(toId);
        asyncTransfer.setFileUrl(ossFile);
        asyncTransfer.setTransType(AsyncTransferTypeEnum.VOICE.getType());
        asyncTransfer.setStatus(AsyncTransferStatusEnum.INIT.getStatus());
        asyncTransfer.setCreateUser(userId);
        asyncTransfer.setAppId(appId);
        boolean save = this.save(asyncTransfer);
        if (save) {
            return orderNo;
        } else {
            return null;
        }
    }

    @Override
    public AsyncTransVO getByOrderNo(String orderNo) {
        AsyncTransfer asyncTransfer = lambdaQuery().eq(AsyncTransfer::getOrderNo, orderNo).one();
        if (asyncTransfer == null) return null;
        return BeanUtil.copyProperties(asyncTransfer, AsyncTransVO.class);
    }

    @Override
    public String createSubTask(String ossFile, Integer fromId, Integer toId) {
        log.info("异步转写 -> [TT] -> 开始创建子任务");
        String orderNo = SnowFlake.nextStrId();
        AsyncTransfer asyncTransfer = new AsyncTransfer();
        asyncTransfer.setOrderNo(orderNo);
        asyncTransfer.setFromId(fromId);
        asyncTransfer.setToId(toId);
        asyncTransfer.setTransType(AsyncTransferTypeEnum.TEXT.getType());
        asyncTransfer.setStatus(AsyncTransferStatusEnum.DOING.getStatus());
        asyncTransfer.setFileUrl(ossFile);
        if(save(asyncTransfer)) {
            log.info("异步转写 -> [TT] -> 任务创建成功");
            return orderNo;
        }
        log.info("异步转写 -> [TT] -> 任务创建失败");
        return null;
    }

    @Override
    public void updateTask(String orderNo, AsyncTransferStatusEnum status, String sourceOssUrl, String targetOssUrl, String msg) {
        log.info("异步转写 -> [TT] -> 更新任务ID：{}, 任务状态：{}, 源OssURL：{}, 目标OssURL：{}, msg:{}", orderNo, status.name(), sourceOssUrl, targetOssUrl, msg);
        boolean isSuccess = update(Wrappers.<AsyncTransfer>lambdaUpdate()
                .set(AsyncTransfer::getStatus, status.getStatus())
                .set(StrUtil.isNotBlank(sourceOssUrl), AsyncTransfer::getSourceFileUrl, sourceOssUrl)
                .set(StrUtil.isNotBlank(targetOssUrl), AsyncTransfer::getTransFileUrl, targetOssUrl)
                .set(StrUtil.isNotBlank(msg), AsyncTransfer::getMsg, msg)
                .eq(AsyncTransfer::getOrderNo, orderNo));
        log.info("异步转写 -> [TT] -> 更新结果：{}", isSuccess);
    }

    @Override
    public Response<AsyncTransferResultVO> queryOrder(String orderNo) {
        AsyncTransfer transfer = getOne(Wrappers.<AsyncTransfer>lambdaQuery().eq(AsyncTransfer::getOrderNo, orderNo));
        if (null == transfer) {
            log.info("查询失败：{}",ResponseStatus.ASYNC_TRANS_NOT_FOUND);
            return Response.fail(ResponseStatus.ASYNC_TRANS_NOT_FOUND);
        }
        AsyncTransferResultVO resultVO = new AsyncTransferResultVO();
        resultVO.setOrderNo(transfer.getOrderNo());
        resultVO.setFileUrl(transfer.getTransFileUrl());
        resultVO.setStatus(transfer.getStatus());
        resultVO.setSourceFileUrl(transfer.getSourceFileUrl());
        resultVO.setErrorCode(transfer.getMsg());
        return Response.ok(resultVO);
    }

    @Override
    public List<AsyncTransferResultVO> queryOrders(String[] orderNos) {
        return list(Wrappers.<AsyncTransfer>lambdaQuery().in(AsyncTransfer::getOrderNo, Arrays.asList(orderNos)))
                .stream().map(it -> {
                    AsyncTransferResultVO resultVO = new AsyncTransferResultVO();
                    resultVO.setOrderNo(it.getOrderNo());
                    resultVO.setFileUrl(it.getTransFileUrl());
                    resultVO.setStatus(it.getStatus());
                    resultVO.setSourceFileUrl(it.getSourceFileUrl());
                    resultVO.setErrorCode(it.getMsg());
                    return resultVO;
                }).collect(Collectors.toList());
    }

    @Override
    public AsyncTransferResultVO queryByOrderNo(String orderNo) {
        AsyncTransfer transfer = getOne(Wrappers.<AsyncTransfer>lambdaQuery().eq(AsyncTransfer::getOrderNo, orderNo));
        if (null == transfer) {
            return null;
        }
        AsyncTransferResultVO resultVO = new AsyncTransferResultVO();
        resultVO.setFileUrl(transfer.getTransFileUrl());
        resultVO.setStatus(transfer.getStatus());
        resultVO.setSourceFileUrl(transfer.getSourceFileUrl());
        return resultVO;
    }

    @Override
    public void del(String orderNo) {
        removeById(orderNo);
    }

    @Override
    public List<AsyncTransVO> queryNotTransferTask() {
        List<AsyncTransfer> asyncTransfers = baseMapper.selectList(Wrappers.<AsyncTransfer>lambdaQuery().eq(AsyncTransfer::getStatus, 0));
        List<AsyncTransVO> vos = new ArrayList<>();
        for (AsyncTransfer async : asyncTransfers) {
            long now = System.currentTimeMillis();
            long dateTime = async.getCreateTime().toInstant(ZoneOffset.ofHours(8)).toEpochMilli();
            if (async.getStatus() == 0 && (now - dateTime) >= MIN && (now - dateTime) <= MAX) {
                AsyncTransVO vo = new AsyncTransVO();
                vo.setFileName(async.getFileName());
                vo.setOrderNo(async.getOrderNo());
                vo.setFromId(async.getFromId());
                vo.setToId(async.getToId());
                vo.setTransFileUrl(async.getTransFileUrl());
                vo.setTransType(async.getTransType());
                vo.setStatus(async.getStatus());
                vo.setFileUrl(async.getFileUrl());
                vo.setSourceFileUrl(async.getSourceFileUrl());
                vo.setCreateUser(async.getCreateUser());
                vo.setAppId(async.getAppId());
                vos.add(vo);
            }
        }
        return vos;
    }
}
