package com.sisyphe.culture.adapter.entity

data class VipsEntity(
    /**
     * 嘉宾ID
     */
    val id: String = "",
    /**
     * 姓名
     */
    val vipName: String = "",
    /**
     * 简介
     */
    val description: String = "",
    /**
     * 头像
     */
    val imgUrl: String = "",

    @Transient
    val vipType: VipType = VipType.VIP_GUEST,

    /**
     * 是否收起
     */
    @Transient
    var isCollapsed: Boolean = true,

    /**
     * 是否选中
     */
    @Transient
    var isSelected: Boolean = false,
) {

    enum class VipType {
        /**
         * 站内作者
         */
        VIP_AUTHOR,

        /**
         * 站外嘉宾
         */
        VIP_GUEST,
    }
}