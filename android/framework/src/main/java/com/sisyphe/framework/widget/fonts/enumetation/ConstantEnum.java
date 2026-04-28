package com.sisyphe.framework.widget.fonts.enumetation;

/**
 * com.zhehe.etown.enumetation
 */
public class ConstantEnum {

    /**
     * 字体  0 bold  1-black 2-ExtraLight 3-Light 4.Medium 5. Regular 6 SemiBold 7.Barlow 等等
     */
    public enum TextTypeFaceEnum {
        /**
         * Regular
         */
        REGULAR(0),
        /**
         * Medium
         */
        MEDIUM(1),
        /**
         * bold
         */
        BOLD(2),
        /**
         * BOLD_ITALIC
         */
        BOLD_ITALIC(3),

        /**
         * MEDIUM_ITALIC
         */
        MEDIUM_ITALIC(4);


        private final Integer type;

        TextTypeFaceEnum(Integer type) {
            this.type = type;
        }

        public Integer getType() {
            return type;
        }
    }

}
