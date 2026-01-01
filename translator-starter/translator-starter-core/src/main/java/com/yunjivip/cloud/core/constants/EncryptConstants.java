package com.yunjivip.cloud.core.constants;

import com.yunjivip.cloud.core.model.EncryptEntity;
import com.yunjivip.cloud.core.utils.AesKeyGender;

import java.util.HashMap;
import java.util.Map;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
public class EncryptConstants {

    /**
     * 用于跟前端交互时加密数据，使用二十六个字母来进行切换加密key
     */
    public static Map<String, EncryptEntity> encryptMap=new HashMap<>(26);

    static {
        encryptMap.put("a",new EncryptEntity("zgqrX6yK3nVqEylIkCaXaBCJflcTrzlR","dwqR6IPynnO64Kg29UfFn4o8MJj8wqL1"));
        encryptMap.put("b",new EncryptEntity("21oUpwrJrCUDigwHx3CFLstYmnHG3SGn","OfwC4jmwHOQhFRcioBVhRkmwm7YAwyPB"));
        encryptMap.put("c",new EncryptEntity("i7bfqFqio3QzxeC4AaGIx6Xow4KECz5u","s5EvQQ3tqVPtFCG1YRS15ObKKvnYPJeK"));
        encryptMap.put("d",new EncryptEntity("MKuENnL5rMmQv8YxfzccRdVG9qWoV95F","F7hXExTXSGsIJJcRc7wreJ68yVwzdWmi"));
        encryptMap.put("e",new EncryptEntity("XebDlf3KUEie7F6xavsDqKJqIPgntx1B","6RIwWnMjHMVWVCb8fGpl6U8fN8cWMy3X"));
        encryptMap.put("f",new EncryptEntity("DSmKNk4bGbtLwh2Hl4qREHfyAEME1GLl","SjPBBHLvi1TKIbMPSBjH4B3k3cbioGi9"));
        encryptMap.put("g",new EncryptEntity("wWy4iq4TcB1FlLzE2pWhPA4dAWGxgOHh","3V4Hw3iFmY1VFgeiLXqLRqgoRcnEfoPk"));
        encryptMap.put("h",new EncryptEntity("emVR5FtTPolWuE2LX9XAnOmARBtXVkfk","XpDIaFFOSHLwpGIz1ys18NrO8K9EpgRR"));
        encryptMap.put("i",new EncryptEntity("hLKfeV4iWHJX7ImwQiTwqXwxHDa98wuD","P84Tbc2ItIx92pdUngJvPeLdtKFIOAP7"));
        encryptMap.put("j",new EncryptEntity("CMVu9qsCogMO2ptLG26lbolobrpRkuT7","2bWFG6bikXVrDVn64y4XWpJJWcAXFWn9"));
        encryptMap.put("k",new EncryptEntity("qPHvDRvs5ptHtXD5Sn3h8xTqvr8w7Kv3","gaf2gkh5aGfOm787kv8SInTv26GelG7g"));
        encryptMap.put("l",new EncryptEntity("H18VTWBkJOq5eWKpnKWr6GC58EuB85vr","kvT9Ab3Ku98MXY1P2GIAbUMSkx6tm63U"));
        encryptMap.put("m",new EncryptEntity("wHVIyLx5shCo3pk94ca6fTHIus6QdFx1","7vag8QUIDdSXdWaDQShArGLRHKO5BPrX"));
        encryptMap.put("n",new EncryptEntity("wKe47DLuUozIu6csrqjfWPPIjuQghwr3","KPF5LSJlcUtRRIN6kjFoQSUseUDbyLtu"));
        encryptMap.put("o",new EncryptEntity("VQyh8dyoRYBskSRIvwCnhobAKBhtdyNH","FCoIPozvfGxakTqLtBnRcBlGdOiNtH8O"));
        encryptMap.put("p",new EncryptEntity("c1gTslorSFSnL3sUEyK2T5nyLptvyus1","OfkmJ1sPWDSFblinghLWG73u6dQev3gk"));
        encryptMap.put("q",new EncryptEntity("me9gszfScm6UtzaSsXigOdYoxhBI1ENq","QuxovgcrUIOsJJ4KvNMUCPfSkA8MsrgQ"));
        encryptMap.put("r",new EncryptEntity("I15ygWGpzROghb7XiDUwo487qCMyIw8W","t3EphVXVVf7mKzJKg66WbvCOzYWfmQXh"));
        encryptMap.put("s",new EncryptEntity("5vX1LVRhWxPiuvUnUsyo52kM5WrGlcTE","91W7f4HY9P7uL59Me6C6KXBMn6x8i89B"));
        encryptMap.put("t",new EncryptEntity("jcqd3gmdlocgVRuqOFi76bRc26XW81oW","CxnKCQwgSY7zOLTGeFyMtvblAEdbEw79"));
        encryptMap.put("u",new EncryptEntity("U8fgvtN1c3GLd9fk56NWt9vJJsCAoEQK","zM5NYIVfsETAg9k6TqLCc2FAzUOMnUKx"));
        encryptMap.put("v",new EncryptEntity("l6HKvLeoz6Rgon59HqiBEssptThCSk4l","NGWvXDsd6WiWbOnqqq5vpCfy74k7Mpn6"));
        encryptMap.put("w",new EncryptEntity("8Nqycb5aOtESeL7sLVFVKwjqGst6tJiB","p6pH4Sie9rjRYrjG8KlETRAEP8zbzH6G"));
        encryptMap.put("x",new EncryptEntity("eRbxMhgOoxChKaOIdSXTaBbnAILItWot","DdeidbTz38YeBUQfIIN2vHtBBy16oyKL"));
        encryptMap.put("y",new EncryptEntity("q8fAwjzo11SPz53XPn6jWgK7x4XIxnNN","PEaD1vYqSKR1rzAEngtpNDa8T8U7Fe7P"));
        encryptMap.put("z",new EncryptEntity("iVlo1WdeBUJXlHfqGGQS64kAg2LdLCQx","nVeVrr8Lm1xFjH2UwHmtJX47JDPm5XhT"));
    }
}
