package com.sisyphe.framework.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Typeface;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatTextView;

import com.sisyphe.framework.R;
import com.sisyphe.framework.widget.fonts.enumetation.ConstantEnum;
import com.sisyphe.framework.widget.fonts.utils.TextTypeFaceUtil;

/**
 * 宋体文本字体控件
 */
public class SongTypefaceTextView extends AppCompatTextView {

    public SongTypefaceTextView(Context context) {
        super(context);
        setFonts(context, ConstantEnum.TextTypeFaceEnum.REGULAR);
    }

    public SongTypefaceTextView(Context context, int style) {
        super(context);
        if (style == Typeface.NORMAL) {
            setFonts(context, ConstantEnum.TextTypeFaceEnum.REGULAR);
        } else if (style == Typeface.BOLD) {
            setFonts(context, ConstantEnum.TextTypeFaceEnum.BOLD);
        }
    }

    public SongTypefaceTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.SongTypeFaceTextView);
        int typeFaceInt = typedArray.getInt(R.styleable.SongTypeFaceTextView_typeFace, 0);
        ConstantEnum.TextTypeFaceEnum textFaceValue = TextTypeFaceUtil.getTextFaceValue(typeFaceInt);
        setFonts(context, textFaceValue);
        typedArray.recycle();
    }

    public SongTypefaceTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.SongTypeFaceTextView);
        int typeFaceInt = typedArray.getInt(R.styleable.SongTypeFaceTextView_typeFace, 0);
        ConstantEnum.TextTypeFaceEnum textFaceValue = TextTypeFaceUtil.getTextFaceValue(typeFaceInt);
        setFonts(context, textFaceValue);
        typedArray.recycle();
    }

    private void setFonts(Context context, ConstantEnum.TextTypeFaceEnum textTypeFaceEnum) {
        Typeface typeFace = TextTypeFaceUtil.getTypeFace(textTypeFaceEnum);
        setIncludeFontPadding(false);

        /* 常规、粗体两种字重使用字体库，中等字重使用常规加粗实现 */
        if (ConstantEnum.TextTypeFaceEnum.MEDIUM == textTypeFaceEnum) {
            setTypeface(TextTypeFaceUtil.getTypeFace(ConstantEnum.TextTypeFaceEnum.REGULAR), Typeface.BOLD);
        } else {
            setTypeface(typeFace);
        }
    }

    /**
     * 设置字体样式
     *
     * @param textTypeFaceEnum
     */
    public void setTypeFace(ConstantEnum.TextTypeFaceEnum textTypeFaceEnum) {
        Typeface mTypeFace = TextTypeFaceUtil.getTypeFace(textTypeFaceEnum);
        /* 常规、粗体两种字重使用字体库，中等字重使用常规加粗实现 */
        if (ConstantEnum.TextTypeFaceEnum.MEDIUM == textTypeFaceEnum) {
            setTypeface(TextTypeFaceUtil.getTypeFace(ConstantEnum.TextTypeFaceEnum.MEDIUM), Typeface.BOLD);
        } else {
            setTypeface(mTypeFace);
        }
    }

}
