//
//  QAnalyticsExposureName.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/11/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
/// 聚焦
enum SysAnalyticsExposureName: String, SysAnalytics {
    ///end explod收藏页商品按钮商品曝光需带商品spu1,1                          多参数{index: spuCode: spu }
    case explodCollectionGoodsList = "explod_xxfcollection_explod_tabbar_2_collet_goods"
    ///end explod商品详情页banner需要带内容ID1,1                                多参数{index: 位置，typeId: 内容ID }
    case explodCulturalBookDetailBannerList = "explod_xxfgoods_cultural_explod_goods_banner"
    ///end explod类目列表页商品曝光需要带商品SPU商品类目1,1                     多参数{index: 位置 spuCode: spu }
    case explodTypeGoodsList = "explod_xxfstore_typelist_explod_goods"
    case xxwriter_detail_explod_writer                          //作者详情页作者曝光,1        多参数{authorCode: }
    case xxwriter_detail_explod_good                            //作者详情页商品曝光,1        多参数{index: spuCode:}
    case xxwriter_detail_explod_superlist_card                  //作者详情页文章曝光,1        多参数{index: articleId:}
    case xxfactivity_list_channel_explod_card                   //文化活动频道页活动卡片曝光,1        多参数{index: activityId:}
    case xxfactivity_calendar_explod_date                       //文化活动日历页日历曝光,1
    case xxfactivity_calendar_explod_card                       //文化活动日历页活动卡片曝光,1        多参数{index: activityId:}
    case xxfactivity_detail_explod_introduce                    //文化活动详情页嘉宾作品曝光,1                多参数{ code:}    带嘉宾ID、商品SPU（自定义作品存作品名）
    case xxfactivity_detail_explod_tour                         //文化活动详情页巡回活动板块曝光,1            多参数{ activityId:}
    case xxfactivity_detail_explod_alltour                      //文化活动详情页全部巡回活动入口曝光,1
    case xxfactivity_detail_explod_agreement                    //文化活动详情页用户协议入口曝光,1            
    case xxfactivity_signup_explod_add                          //文化活动报名页添加按钮曝光,1
    case xxfactivity_signup_explod_participants                 //文化活动报名页报名人曝光,1
    case xxfactivity_signup_explod_more                         // 文化活动报名页更多按钮曝光,1
    case xxfactivity_signup_explod_questionnaire                //文化活动报名页问卷曝光,1    //刷到底曝光记一次
    case xxfactivity_result_explod_share                        //报名结果页分享一下按钮曝光,1
    case xxfactivity_result_explod_cancel                       //报名结果页取消报名按钮曝光,1
    case xxfactivity_result                                     //报名结果页pv状态曝光,1        多参数{ type: 0 1 2 3 4} 0=成功状态1=取消报名状态2=活动结束状态3=活动下架状态（暂无）4=活动删除状态（暂无）
    case xxfactivity_my_explod_card                             //我的活动页面活动卡片曝光,1        多参数{index: activityId:}
    case xxfactivity_my_explod_enter                            //我的活动页面查看二维码入口曝光,1
    case xxfactivity_tour_explod_card                           //巡回活动页活动曝光,1         多参数{index: activityId:}
    case xxfactivity_city_explod_card                           //单城市活动页活动曝光,1         多参数{index: activityId:}
    case xxfrewardpoints_mall_explod_expire                     //积分商城本月过期积分曝光,1
    case xxfrewardpoints_mall_explod_wait                       //积分商城待生效积分曝光,1
    case xxfrewardpoints_mall_explod_card                       //积分商城商品曝光,1            多参数{index: spuCode:}
    case xxfrewardpoints_record_explod_all                      //积分明细全部积分列表曝光,1
    case xxfrewardpoints_record_explod_got                      //积分明细获取已生效积分列表曝光,1
    case xxfrewardpoints_record_explod_wait                     //积分明细获取待生效积分列表曝光    ,1
    case xxfrewardpoints_record_explod_use                      //积分明细消耗积分列表曝光,1
    case xxfrewardpoints_record_explod_expire                   //积分明细过期积分列表曝光,1
    case xxfrewardpoints_goods_explod_botton                    //积分商品详情页兑换按钮曝光,1             多参数{type:}     带状态1=立即兑换，2=已抢光，3=已兑换
    case xxfrewardpoints_exchange_record_explod_card_list       //积分兑换订单页已兑换商品曝光,1            多参数{index: spuCode:}
    case xxfactivity_detail_explod_details_goodscard            //文化活动详情页活动详情商品卡片曝光,1              多参数{ spuCode:}          //需要h5埋点
    case xxfactivity_detail_explod_details_goodslink            //化活动详情页活动详情商品链接曝光,1               多参数{ spuCode:}          //需要h5埋点
    case xxfactivity_detail_explod_details_video                //活动详情页活动详情视频曝光,1                    多参数{index:}         //需要h5埋点
    case xxfactivity_detail_explod_details_articlecard          //文化活动详情页活动详情文章卡片曝光,1            多参数{articleId:}     //需要h5埋点
    case xxfactivity_detail_explod_details_articlelink          //文化活动详情页活动详情文章链接曝光,1            多参数{articleId:}     //需要h5埋点
}
