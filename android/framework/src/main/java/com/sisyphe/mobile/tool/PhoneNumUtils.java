package com.sisyphe.mobile.tool;


/**
 * @author shenzuqiang
 */
public class PhoneNumUtils {

    /**
     * 返回+86、+852、+853、+886
     */
    public static String switchAreaCode(String areaCode) {
        String areaCodeVal = "+86";
        if ("1".equals(areaCode)) {
            areaCodeVal = "+86";
        } else if ("2".equals(areaCode)) {
            areaCodeVal = "+852";
        } else if ("3".equals(areaCode)) {
            areaCodeVal = "+853";
        } else if ("4".equals(areaCode)) {
            areaCodeVal = "+886";
        }
        return areaCodeVal;
    }

    /**
     * 返回1、2、3、4
     * 其中：+86：1、+852：2、+853：3、+886：4
     */
    public static int areaCode2Type(String areaCode) {
        if ("+86".equals(areaCode)) {
            return 1;
        } else if ("+852".equals(areaCode)) {
            return 2;
        } else if ("+853".equals(areaCode)) {
            return 3;
        } else if ("+886".equals(areaCode)) {
            return 4;
        } else {
            return 1;
        }
    }
}
