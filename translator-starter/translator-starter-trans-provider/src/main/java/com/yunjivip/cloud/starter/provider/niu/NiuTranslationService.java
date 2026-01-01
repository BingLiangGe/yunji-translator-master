package com.yunjivip.cloud.starter.provider.niu;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.utils.EmptyUtils;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentHelper;
import org.springframework.stereotype.Service;

import java.net.SocketTimeoutException;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 小牛翻译工具类
 */
@Slf4j
@Service
public class NiuTranslationService {

    /**
     * 单句翻译
     *
     * @param request
     * @param text    单句文本
     * @return
     */
    public ProviderTtResponse translation(NiuTtRequest request, String text) {
        String url = String.format("%s%s", request.getHost(), "/NiuTransServer/translation");
        String execute=null;
        try {
            execute = OkUtil.instance(url)
                    .method(HttpMethod.POST)
                    .params("apikey", request.getApiKey())
                    .params("from", request.getSourcesLanguageCode())
                    .params("to", request.getTargetLanguageCode())
                    .params("src_text", text)
                    .execute();
        }catch (Exception e){
            log.error("小牛 -> [TT] -> 异常：",e);
        }
        log.info("调用小牛文本翻译返回：" + execute);
        if(EmptyUtils.isEmpty(execute)){
            return ProviderTtResponse.fail("翻译失败");
        }
        JSONObject resultJson = JSON.parseObject(execute);
        return StringUtils.isNotBlank(resultJson.getString("error_code"))
                ? ProviderTtResponse.fail(resultJson.getString("error_msg"))
                : ProviderTtResponse.success(resultJson.getString("tgt_text"));
    }

    /**
     * 批量翻译
     */
    public ProviderTtBatchResponse translationBatch(NiuTtRequest request, List<String> texts) throws DocumentException, SocketTimeoutException {
        String url = String.format("%s%s", request.getHost(), "/NiuTransServer/translationXML");
        String execute=null;
        try {
            execute = OkUtil.instance(url)
                    .method(HttpMethod.POST)
                    .params("apikey", request.getApiKey())
                    .params("from", request.getSourcesLanguageCode())
                    .params("to", request.getTargetLanguageCode())
                    .params("src_text", listToXml(texts))
                    .execute();
        }catch (Exception e){
            log.error("小牛 -> [BatchTT] -> 异常：", e);
        }
        /*execute=execute.replaceAll("&","&amp;")
                .replaceAll("<! \\[CDATA \\[","<![CDATA[")
                .replaceAll("]] >","]]>")
                .replaceAll("[CDATA]","!<[CDATA[");*/
        if(StringUtils.isBlank(execute)){
            return ProviderTtBatchResponse.fail("translation fail.");
        }
        execute=execute.replaceAll("&","&amp;")
                .replaceAll("\\[CDATA]","<![CDATA[")
                .replaceAll("<! \\[CDATA \\[", "<![CDATA[");
        JSONObject resultJson = JSON.parseObject(execute);
        if (StringUtils.isNotBlank(resultJson.getString("error_code"))) {
            return ProviderTtBatchResponse.fail(resultJson.getString("error_msg"));
        }

        log.info("开始解析：{}",resultJson);
        Document document = DocumentHelper.parseText(resultJson.getString("tgt_text"));
        return ProviderTtBatchResponse.success(
                document.getRootElement()
                        .elements()
                        .stream()
                        .map(item -> item.getData().toString())
                        .collect(Collectors.toList())
        );
    }

    private String listToXml(List<String> list) {
        log.info("{}",list);
        StringBuilder sb = new StringBuilder();
        sb.append("<xml>");
        for (int i = 0; i < list.size(); i++) {
            sb.append(String.format("<d%d>", i));
            sb.append(list.get(i).replaceAll("<","<![CDATA[&lt;]]>")
                    .replaceAll("&","&amp;")
                    );
            sb.append(String.format("</d%d>", i));
        }
        sb.append("</xml>");
        log.info(sb.toString());
        return sb.toString();
    }


//    public static void main(String[] args) {
//        String str = "简历∥MY RESUME∥姓∥名∥：∥吴凤贤∥出生年月∥：∥1994-09∥性∥别∥：∥男∥民∥族∥：∥汉族∥籍∥贯∥：∥云南省曲靖市∥政治面貌∥：∥中共预备党员∥工作年限∥：∥应届生∥电∥话 ：∥18573109206 邮∥箱 ：∥1045379566@qq.com∥2015-09∥~∥2020-06∥长沙医学院∥临床专业（本科）∥2015年9∥月: 担任班级班长。∥2015年10月-2017年9月：参加学校人体科学兴趣小组：多次参与解剖标本的制作，奠定了扎实的解剖基础知识。∥2016年2月：在校被学院评为：“优秀学生干部”，“优秀班干部”。∥2017年3∥月: 担任班级学习委员。∥2017年6月：参加学校暑期“三下乡”社会实践活动：担任医疗组成员。∥2017年9月：担任校级大学生自主课题策划人。∥---- 课题名称：“氨茶碱对宫内窘迫胎鼠肺组织的影响”。∥2017年-2018年：班级前10名，获得2次班级奖学金。∥2018年-2019年：担任学校见习，实习医院组长。∥在校期间积极，认真，踏实学习，奠定了扎实的医学基础知识。∥2018-06∥~∥2019-06∥常德市石门县人民医院∥见习生∥见习一年期间，多个科室轮转（骨科，妇科，呼吸内科，儿科等）。在基础知识和临床实践的结合教学下，扎实的掌握了对于基础疾病的认识。∥熟练掌握问诊的技巧，人体的体格检查，心电图的解读，人体心肺复苏等临床技能操作。，∥2019-06 ~∥至今∥常德市石门县人名医院∥实习生∥在湖南省常德市石门县人民医院从事一年医师助理工作，各科室轮转。∥2019年6.17-7.21：骨科实习（5周)---对于手外伤、四肢骨折、脊柱伤有了深刻的认识。手术中多次担任第一手术助理。∥2019年7.22-8.11∥: 妇产科实习∥（3周)---对于妇科常见疾病知识有了深刻的理解。手术中多次担任第一、第二手术助理。∥2019年8.12-9.1：神经内科实习（3周）---对高血压、脑栓塞、脑梗死等疾病有了深刻的理解。∥2019年9.2-10.2：胃肠外科实习（4周）---对疝气、肠根阻等疾病认识深刻。手术中多次担任第一、第二手术助理。∥2019年10.3-2020∥年1.20：神经外科（3周），肿瘤血液科（3周）、心血管内科（3周）、儿科（3周）、康复科（2周）， 对于各科常见疾病有了深刻的理解。熟练掌握了各科专科体格检查。∥实习期间熟练的掌握了对病人病情的问诊，完整病例的书写，各科专科体格检查及对基本∥CT∥, ∥X∥线，核磁共振的片子的解∥读，独立对病人的日常查房等。∥3·掌握了：腰椎穿刺术，骨穿术，换药术等临床基本操作。多次受到带教老师的认同和表扬。";
//        List<String> texts = new ArrayList<>(Arrays.asList(str.split("∥")));
//        List<String> strings = xmlToJson(NiuTTRequest.builder(
//                "zh",
//                "en",
//                listToXml(texts),
//                "http://api.niutrans.com",
//                "7173e4167302b6dc7d20db276d204e48"
//        ));
//        System.out.println(strings);
//        assert strings != null;
//        System.out.println(strings.size());
//    }
}
