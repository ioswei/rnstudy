package com.sisyphe.gaea.entity

/**
 * 分类实体
 */
interface ClassifyEntity {

    /**
     * 是否选中
     */
    var isClassifySelected: Boolean?

    /**
     * 获取分类id
     */
    fun getClassifyId(): String = ""

    /**
     * 获取分类名称
     */
    fun getClassifyName(): String = ""

    /**
     * 获取分类描述
     */
    fun getClassifyDescribe(): String = ""

    /**
     * 获取分类层级
     */
    fun getClassifyLevel(): ClassifyLevelEnum = ClassifyLevelEnum.FIRST_LEVEL

    /**
     * 获取下级分类列表
     */
    fun nextClassifyList(): MutableList<ClassifyEntity> = mutableListOf()

    enum class ClassifyLevelEnum(val level: Int) {
        // 一级分类
        FIRST_LEVEL(0),

        // 二级分类
        SECOND_LEVEL(1),

        // 三级分类
        THIRD_LEVEL(2),
    }

}