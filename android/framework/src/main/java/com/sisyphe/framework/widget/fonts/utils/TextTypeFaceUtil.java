package com.sisyphe.framework.widget.fonts.utils;


import android.graphics.Typeface;
import android.widget.TextView;

import com.sisyphe.framework.fonts.SongFont;
import com.sisyphe.framework.widget.fonts.enumetation.ConstantEnum;

/**
 * 字体处理
 */
public class TextTypeFaceUtil {

    public static Typeface getTypeFace(ConstantEnum.TextTypeFaceEnum textTypeFaceEnum) {
        Typeface regularTypeface = SongFont.getRegularTypeface();
        Typeface boldTypeface = SongFont.getBoldTypeface();

        Typeface typeface;
        if (textTypeFaceEnum == ConstantEnum.TextTypeFaceEnum.BOLD) {
            typeface = boldTypeface;
        } else {
            typeface = regularTypeface;
        }
        return typeface;
    }

    public static ConstantEnum.TextTypeFaceEnum getTextFaceValue(int type) {
        ConstantEnum.TextTypeFaceEnum textTypeFaceEnum;

        switch (type) {
            case 1:
                textTypeFaceEnum = ConstantEnum.TextTypeFaceEnum.MEDIUM;
                break;
            case 2:
                textTypeFaceEnum = ConstantEnum.TextTypeFaceEnum.BOLD;
                break;
            default:
                textTypeFaceEnum = ConstantEnum.TextTypeFaceEnum.REGULAR;
                break;
        }
        return textTypeFaceEnum;
    }

}