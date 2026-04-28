package com.sisyphe.framework.widget.fonts.utils;


import android.graphics.Typeface;
import android.widget.TextView;

import com.sisyphe.framework.fonts.SongFont;
import com.sisyphe.framework.widget.fonts.enumetation.ConstantEnum;

/**
 * 字体处理
 */
public class BarlowTextTypeFaceUtil {

    public static Typeface getTypeFace(ConstantEnum.TextTypeFaceEnum textTypeFaceEnum) {
        Typeface boldItalicTypeface = SongFont.getBarlowBoldItalicTypeface();
        Typeface boldTypeface = SongFont.getBarlowBoldTypeface();
        Typeface  mediumItalicTypeface = SongFont.getBarlowMediumItalicTypeface();

        Typeface typeface;
        if (textTypeFaceEnum == ConstantEnum.TextTypeFaceEnum.BOLD_ITALIC) {
            typeface = boldItalicTypeface;
        } else if (textTypeFaceEnum == ConstantEnum.TextTypeFaceEnum.MEDIUM_ITALIC){
            typeface = mediumItalicTypeface;
        } else {
            typeface = boldTypeface;
        }
        return typeface;
    }

    public static ConstantEnum.TextTypeFaceEnum getTextFaceValue(int type) {
        ConstantEnum.TextTypeFaceEnum textTypeFaceEnum;
        if (type == 3) {
            textTypeFaceEnum = ConstantEnum.TextTypeFaceEnum.BOLD_ITALIC;
        } else if (type == 4){
            textTypeFaceEnum = ConstantEnum.TextTypeFaceEnum.MEDIUM_ITALIC;
        } else {
            textTypeFaceEnum = ConstantEnum.TextTypeFaceEnum.BOLD;
        }
        return textTypeFaceEnum;
    }

}