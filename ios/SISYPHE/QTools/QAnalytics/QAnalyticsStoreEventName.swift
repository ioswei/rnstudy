//
//  QAnalyticsStoreEventName.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/19.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
/// 镜像店详情
enum SysAnalyticsVirtualStoreEventName: String, SysAnalytics {
    case xxfmirrorstore_bottom_1                    //add镜像店首页点击底部聚焦,1
    case xxfmirrorstore_bottom_2                    //add镜像店首页点击底部商城,1
    case xxfmirrorstore_bottom_3                    //add镜像店首页点击底部我的,1
    case xxfmirrorstore_storecard                   //add镜像店首页店铺卡片点击,1           {参数： index: 0, storeId:}
    case xxfmirrorstore_shopsearch                  //add镜像店首页顶部门店搜索,1
    case xxfshopsearch_back                         //门店搜素页返回按钮,1   (无用的)
    case xxfshopsearch_cancel                       //add门店搜索页取消按钮,1
    case xxfshopsearch_unfold                       //add门店搜索页搜索历史展开,1
    case xxfshopsearch_fold                         //add门店搜索页搜索历史收起,1
    case xxfshopsearch_history_delete               //add门店搜索页搜索历史删除,1
    case xxfshopsearch_result_back                  //add门店搜素结果页返回按钮,1
    case xxfshopsearch_result_cancel                //门店搜索页取消按钮,1    (无用的)
    case xxfshopsearch_result_storecard             //add门店搜索结果页店铺卡片点击,1        {参数： index: 0, storeId: }
    case xxfmirrorstore_details_cart                //店铺详情页购物车按钮,1  (无用的)
    case xxfmirrorstore_details_call                //add店铺详情页电话通讯按钮,1
    case xxfmirrorstore_details_navigation          //add店铺详情页地图导航按钮,1
    case xxfmirrorstore_details_share               //add店铺详情页分享按钮,1
    case xxfmirrorstore_details_Commodity_inquiry   //add店铺详情页商品查询按钮,1
    case xxfmirrorstore_details_alltype             //add店铺详情页全部分类按钮,1
    case xxfmirrorstore_details_classifyarea_more   //add店铺详情页分类区下更多按钮,1        {参数： index: 0, }
    case xxfmirrorstore_details_classifyarea_goods  //add店铺详情页分类区下商品卡片点击,1     {参数： index: 0, areaName: , spuCode:}
    case xxfgoodssearch_back                        //商品查询页返回按钮,1   (无用的)
    case xxfgoodssearch_cancel                      //商品查询页取消按钮,1   (无用的)
    case xxfgoodssearch_result_cancel               //add商品查询页取消按钮,1
    case xxfgoodssearch_unfold                      //add商品查询页搜索历史展开,1
    case xxfgoodssearch_fold                        //add商品查询页搜索历史收起,1
    case xxfgoodssearch_history_delete              //add商品查询页搜索历史删除,1
    case xxfgoodssearch_result_back                 //add商品查询结果页返回按钮,1
    case xxfgoodssearch_result_good_default         //add商品查询结果页商品列表默认按钮,1
    case xxfgoodssearch_result_price                //add商品查询结果页商品列表价格排序按钮,1
    case xxfgoodssearch_result_sales                //add商品查询结果页商品列表销量排序按钮,1
    case xxfgoodssearch_result_goods                //add商品查询结果页商品卡片点击带,1        {参数： index: 0, spuCode:}
    case xxfgoodssearch_result_goods_cart           //add商品查询结果页商品列表购物车按钮,1     {参数： index: 0, spuCode:}
    case xxfmirrorstore_alltype_back                //add全部分类页返回按钮,1
    case xxfmirrorstore_alltype_type                //add全部分类页类目按钮,1                {参数： index: 0}
    case xxfmirrorstore_alltype_type_tag            //add全部分类页类目按钮下的下级类目按钮,1   {参数： index: 0, levelIndex: 0}
}

///镜像店详情（1.4.1更新）
enum SysAnalyticsVirtualStoreDetailsEventName: String, SysAnalytics {
    case xxfmirrorstore_details_cart//,add店铺详情页顶部购物车按钮,1                                              {参数： deviceId: 未登陆：设备号  已登陆：设备号+用户id}
    case xxfmirrorstore_details_Bottom_2//,add店铺详情页-全部商品,1
    case xxfmirrorstore_details_Bottom_3//,add店铺详情页-分类,1
    case xxfmirrorstore_details_Bottom_4//,add店铺详情页-店铺动态,1
    case xxfmirrorstore_details_prefecture_card//,add店铺详情页-特色专区下3个卡片位置,1                          {参数： cardIndex, areaCode：需带区位code}
    case xxfmirrorstore_details_prefecture_card_more//,add店铺详情页-特色专区下3个卡片位置-查看更多按钮,1         {参数： cardIndex, areaCode：需带区位code}
    case xxfmirrorstore_details_prefecture_card_goods//,add店铺详情页-特色专区下3个卡片位置-商品点击,1             {参数： cardIndex, areaCode：需带区位code, goodsIndex, spuCode}
    case xxfallgoods_back//,add全部商品页-返回按钮,1
    case xxfallgoods_search//,add全部商品页-搜索按钮,1
    case xxfallgoods_cart//,add全部商品页-购物车按钮,1
    case xxfallgoods_default//,add全部商品页-默认按钮,1
    case xxfallgoods_price//,add全部商品页-价格按钮,1
    case xxfallgoods_sales//,add全部商品页-销量按钮,1
    case xxfallgoods_goods//,add全部商品页-商品点击,1                                {参数： goodsIndex, spuCode}
    case xxfallgoods_goods_cart//,add全部商品页-商品上购物车按钮点击,1                {参数： goodsIndex, skuCode}
    case xxfallgoods_Bottom_1//,add店铺,1
    case xxfallgoods_Bottom_3//,add分类,1
    case xxfallgoods_Bottom_4//,add店铺动态,1
    case xxfmirrorstore_dynamics_back//,add店铺动态页-返回按钮,1
    case xxfmirrorstore_dynamics_search//,add店铺动态页-搜索按钮,1
    case xxfmirrorstore_dynamics_cart//,add店铺动态页-购物车按钮,1
    case xxfmirrorstore_dynamics_card//,add店铺动态页-店铺动态页下上新卡片位置,1                 {参数： cardIndex}
    case xxfmirrorstore_dynamics_card_more//,add店铺动态页下上新卡片位置-查看更多按钮,1         {参数： cardIndex}
    case xxfmirrorstore_dynamics_card_goods//,add店铺动态页下上新卡片位置-商品点击,1         {参数： cardIndex, goodsIndex, spuCode}
    case xxfmorenews_goods//,add更多上新页-商品点击,1                             {参数： goodsIndex, spuCode}
    case xxfmorenews_goods_cart//,add更多上新页-点击商品上加入购物车按钮,1         {参数： goodsIndex, skuCode}
}


