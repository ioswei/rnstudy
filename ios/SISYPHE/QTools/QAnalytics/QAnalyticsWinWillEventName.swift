//
//  QAnalyticsWinWillEventName.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/5.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
///1.3.4版本更新的埋点
enum SysAnalyticsWinWillEventName: String, SysAnalytics {
    case     xxfnewgood_explod_goods     //,added新书上架页下的商品曝光需要带商品SPU,1                            {参数: index, spucode: spucode}
    case     xxfcornergood_explod_goods //,added角落好书页下的商品曝光需要带商品SPU,1                        {参数: index, spucode: spucode}
    case     xxfsale_explod_goods       //,added限时特惠页下的商品曝光需要带商品SPU,1                                {参数: index, spucode: spucode}
    case     xxfstore_explod_goods      //,added商城页下的商品曝光需要带商品SPU,1                                {参数: index, spucode: spucode}
    case     xxfwwmirrorstore_details_explod_banner         //,added店铺详情页banner位置曝光需带bannerID,1            {参数： index, bannerId: }
    case     xxfwwmirrorstore_details_explod_question       //,added店铺详情页天地千问卡片曝光需带问题编号,1         {参数： questionId： }
    case     xxfmirrorstore_introduce_explod_fulltext       //,added店铺介绍页-展开阅读全文按钮曝光,1
    case     xxfhome_explod_enter                           //,added聚焦榜单话题入口曝光,1                                             {参数： index: 1榜单,2话题}
    case     xxfhome_explod_banner                          //,added聚焦下的banner曝光需要带bannerID,1                                 {参数： index, bannerId: }
    case     xxfbook_list_explod_video//,书单详情页视频曝光,1                                        {参数: index: 0}
    case     xxfbook_list_explod_top_video                  //,added书单详情页头部视频曝光,1
    case     xxfbook_list_explod_article//,书单详情页引用文章曝光,1                                  {参数: articleId: 文章ID}
    case     xxfgoods_book_explod_comments                  //,added商品详情页-商品评论曝光,1

    case     xxfhome_head_2//,added首页顶部频道栏点击,1                             {参数： type: {精选、书单、专栏} }
    case     xxfhome_specialcolumn_enter//,added首页的专栏入口点击带专栏类目,1   {参数： index, categoryCode: }
    case     xxfhome_booklist_enter//,added首页的书单入口点击带书单类目,1          {参数： index, categoryCode:}
    case     xxfhome_banner//,added首页banner点击带bannerID,1                  {参数： index, bannerId: }
    case     xxfhome_special_enter//,added首页榜单和话题入口点击,1              {参数： index: 1榜单,2话题}

    case     xxfbook_listarticle//,added书单详情页引用文章点击带文章ID,1                        {参数： articelId:}
    case     xxfbook_listvideo//,=====书单详情页视频点击带文章ID,1                             {参数： articelId:}
    case     xxfbook_listtop_video//,added书单详情页头部视频点击带文章ID,1                        {参数： articelId:}
    case     xxfbook_special_column_channelclassify//,added专栏频道页专栏分类点击带专栏类目,1     {参数： categoryCode:}
    case     xxfbook_special_column_channelarticle//,added专栏频道页文章点击带文章ID,1         {参数： articelId:}
    case     xxfbook_list_channelenter//,added书单频道页头部金刚区点击带书单类目,1                 {参数： index, categoryCode: }
    case     xxfbook_list_channelarticle//,added书单频道页文章点击带文章ID,1                    {参数： articelId:}
    case     xxfbook_topic_list_channelarticle//,added话题频道页文章点击带文章ID,1            {参数： articelId:}
    case     xxfselected_list_channelarticle//,added榜单频道页文章点击带文章ID,1                {参数： articelId:}

    case     xxfinform_message//,added通知页下的消息点击带消息ID,1                            {参数： index: ,messageId:}
    case     xxforder_massage//,added订单消息页下的消息点击带消息ID,1                         {参数： index: ,messageId:}

    case     xxfmessagesetting_tabbar_1//,added私信设置个人主页点击,1
    case     xxfmessagesetting_tabbar_2//,added私信设置消息免打扰按钮,1
    case     xxfmessagesetting_tabbar_3//,added私信设置加入黑名单按钮,1
    case     xxfmessagesetting_tabbar_4//,added私信设置举报按钮,1

    case     xxfstore_type//,added商城分类筛选需要带前台类目ID,1        {参数： index, categoryCode: }
    case     xxfstoreall_type//,added商城全部分类按钮,1
    case     xxfstorebanner//,added商城banner位,1                     {参数： index, bannerId:内容ID, bannerType:banner类型}
    case     xxfstoreicon//,added商城金刚区,1                          {参数： index, categoryCode:前台类目ID}
    case     xxfstorebook_new//,added商城页中的新书上架板块,1
    case     xxfstorebook_corner//,added商城页中的角落好书板块,1
    case     xxfstorebook_sale//,added商城页中的限时促销,1
    case     xxfstorelist_tpye//,added商城页中的榜单,1                 {参数：  categoryCode:前台类目ID}
    case     xxfstoreall//,added商城页中榜单模块的全部按钮    ,1
    case     xxfstoremore//,added商城页中榜单模块的更多按钮,1

    case     xxfnewgood_goods//,added新书上架页中的商品,1               {参数： index, spuCode: 商品SPU}
    case     xxfnewgood_default//,added新书上架页中的默认按钮,1
    case     xxfnewgood_price//,added新书上架页中的价格按钮,1
    case     xxfnewgood_sales_volume//,added新书上架页中的销量按钮,1
    case     xxfcornergood_goods//,added角落好书页中的商品,1            {参数： index, spuCode: 商品SPU}
    case     xxfcornergood_default//,added角落好书页中的默认按钮,1
    case     xxfcornergood_price//,added角落好书页中的价格按钮,1
    case     xxfcornergood_sales_volume//,added角落好书页中的销量按钮,1
    case     xxfsale_goods//,added限时特惠页中的商品,1                  {参数： index, spuCode: 商品SPU}
    case     xxfsale_default//,added限时特惠页中的默认按钮,1
    case     xxfsale_price//,added限时特惠页中的价格按钮,1
    case     xxfsale_sales_volume//,added限时特惠页中的销量按钮,1

    case     xxfgoods_book_comments//,added商品详情页-商品评论区域,1

    case     xxfpersonal_share_more_blacklist//,added个人主页-更多-黑名单按钮,1
    case     xxfpersonal_share_more_inform//,added个人主页-更多-举报按钮,1

    case     xxfmirrorstore_details_search//,added店铺详情页-搜索,1
    case     xxfmirrorstore_details_icon//,added店铺详情页-金刚区,1          {参数： index, contentId: 内容id}
    case     xxfmirrorstore_details_back//,added店铺详情页-返回按钮,1
    case     xxfmirrorstore_details_banner//,added店铺详情页-banner位置,1    {参数： index}
    case     xxfmirrorstore_details_theme//,added店铺详情页-十大主题位,1     {参数： index}
    case     xxfmirrorstore_details_question//,added店铺详情页-天地千问,1

    case     xxfmirrorstore_introduce_call//,added店铺介绍页-电话按钮,1
    case     xxfmirrorstore_introduce_navigation//,added店铺介绍页-导航按钮,1
    case     xxfmirrorstore_introduce_share//,added店铺介绍页-分享按钮,1
    case     xxfmirrorstore_introduce_fulltext//,added店铺介绍页-展开全文按钮,1

    case     xxfhottopics_subject_more//,added热门主题页-主题下更多按钮,1       {参数： themeId: 主题id}
    case     xxfhottopics_back//,added热门主题页-返回按钮,1
    case     xxfhottopics_all//,added热门主题页-全部按钮,1
    case     xxfhottopics_type_goods//,added热门主题页-主题下商品卡片点击,1     {参数： index, spuCode: 商品spu, categoryCode:类目id}

    case     xxfnewbooks_tag//,added新书上架-主题分类标签,1                      {参数： index, categoryCode:类目id}

    case     xxftheme_subject_more//,added十大主题页-主题下更多按钮,1          {参数： categoryCode:类目id}
    case     xxftheme_subject_goods//,added十大主题页-主题下商品卡片点击,1      {参数： index, spuCode: 商品spu, categoryCode:类目id}
    case     xxftheme_back//,added十大主题页-返回按钮,1

}
