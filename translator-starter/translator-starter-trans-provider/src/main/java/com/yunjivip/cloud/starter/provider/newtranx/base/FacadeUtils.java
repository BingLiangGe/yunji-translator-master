package com.yunjivip.cloud.starter.provider.newtranx.base;


public class FacadeUtils {

//    public static <T> T getFacade(String baseUrl, Class<T> facadeType) {
//        SSLUtil.ignoreSsl();
//        return Feign.builder()
//                .decoder(new JacksonDecoder())
//                .encoder(new JacksonEncoder())
//                .contract(new JAXRSContract())
//                .target(facadeType, baseUrl);
//    }

    public static <T> T get(RestResult<T> result) {
        if (result.getCode() == 200) {
            return result.getData();
        }

        Console.DANGER.println(result.getCode(), result.getMessage());

        throw ErrorType.TypeCode.format(Constant.ResultCode.ERROR);
    }


}
