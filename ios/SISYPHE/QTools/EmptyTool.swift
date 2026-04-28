//
//  UITableView+Empty.swift
//  SISYPHE
//
//  Created by blank on 2024/4/8.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEBase
import enum SiSYPHEBase.SEmptyState
import UIKit

/// 积分类类样式
let kIntegralValue = "kIntegralValue"
/// 积分类类样式
let kCouponsValue = "kCouponsValue"
/// 购物车订单类类样式
let kShopOrderListValue = "kShopOrderListValue"
/// 内容类样式
let kContentListValue = "kContentListValue"
/// 聚焦内容样式
let kFocusContentListValue = "kFocusContentListValue"
/// 千问千问内容类样式
let kWinWillContentListValue = "kWinWillContentListValue"
/// 地址管理页
let kAddressListValue = "kAddressListValue"
/// 客服-门店查询-城市下无门店页面
let kStoreListValue = "kStoreListValue"
/// UGC样式
let kUGCDetailValue = "kUGCDetailValue"
/// 未开启定位
let KStoreFindBookValue = "KStoreFindBookValue"
/// 无数据
let KStoreFindBookNoBookValue = "KStoreFindBookNoBookValue"
/// 阅历领取记录 空
let kCalendarRecordValue = "kCalendarRecordValue"
//
///// 无赠送记录
// let kNoGiftRecord = "kNoGiftRecord"

let kLifeDeleteValue: String = "kLifeDeleteValue"
// let kMyCommentScrollViewValue: String = "kMyCommentScrollViewValue"
// let kIntegralCollectionViewValue = "kIntegralCollectionViewValue"
let kSobotGoodsValue = "kSobotGoodsValue"
let kPersonPageValue: String = "kPersonPageValue"
let kPersonPageAuthValue: String = "kPersonPageAuthValue"
let kCardsListValue: String = "kCardsListValue"
let kActivityVouchersListValue: String = "kActivityVouchersListValue"

public extension SIWrapper where Base: UIScrollView {
    func reloadDataWithStyle(_ state: SEmptyState = .empty, _ string: String? = nil) {
        guard let image = getEmptyImage(state, base.accessibilityValue) else { return }
        if let tableView = base as? UITableView {
            if let string = string {
                tableView.si.reloadData(state, image, string, nil)
                return
            }
            tableView.si.reloadData(state, image, getEmptyString(state, base.accessibilityValue), nil)
        } else if let collectionView = base as? UICollectionView {
            if let string = string {
                collectionView.si.reloadData(state, image, string, nil)
                return
            }
            collectionView.si.reloadData(state, image, getEmptyString(state, base.accessibilityValue), nil)
        } else {
            if let string = string {
                base.emptyTitle = string
            } else {
                base.emptyTitle = getEmptyString(state, base.accessibilityValue)
            }
            base.emptyState = state
            base.emptyImage = image
        }
    }

    func getEmptyImage(_ state: SEmptyState = .empty, _ accessibilityValue: String?) -> UIImage? {
        if state == .lost || state == .faild {
            return R.image.no_network()
        }

        if accessibilityValue == kShopOrderListValue
        {
            return R.image.no_shopOrderList()
        } else if accessibilityValue == kAddressListValue {
            return R.image.no_addressList()
        } else if accessibilityValue == kStoreListValue {
            return R.image.no_storeList()
        } else if accessibilityValue == kContentListValue {
            return R.image.no_contentList()
        } else if accessibilityValue == kFocusContentListValue {
            if UIColor.black == .white {
                return R.image.no_contentList_white()
            }
            return R.image.no_contentList()
        } else if accessibilityValue == kWinWillContentListValue {
            return R.image.no_contentList_winwill()
        } else if accessibilityValue == kIntegralValue {
            return R.image.no_integral()
        } else if accessibilityValue == kCouponsValue {
            return R.image.no_Coupons()
        } else if accessibilityValue == kLifeDeleteValue
        {
            return R.image.no_delete()
        } else if accessibilityValue == kCardsListValue {
            return R.image.cards_list_empty()
        } else if accessibilityValue == kActivityVouchersListValue {
            return R.image.activity_vouchers()
        } else if accessibilityValue == kUGCDetailValue {
            return R.image.ugc_error_image()
        } else if accessibilityValue == KStoreFindBookValue {
            return R.image.fb_list_empty()
        } else if accessibilityValue == KStoreFindBookNoBookValue {
            return R.image.fb_list_nobook()
        } else if accessibilityValue == kCalendarRecordValue {
            return R.image.nc_record_empty()
        }
        return R.image.pld_empty()
    }

    func getEmptyString(_ state: SEmptyState = .empty, _ accessibilityValue: String?) -> String {
        var message = "暂无内容，先看看别的吧"

        switch state {
        case .empty:
            switch accessibilityValue {
            case kShopOrderListValue:
                message = "您还没有相关订单"
            case kLifeDeleteValue:
                message = "当前商品不存在"
            //        case kMyCommentScrollViewValue:
            //            message = "暂无内容，先看看别的吧"
            //        case kIntegralCollectionViewValue:
            //            message = "您暂时还没有积分哦"
            case kSobotGoodsValue:
                message = "这里什么都没有哦"
            case kAddressListValue:
                message = "暂无地址，先添加您的地址吧"
            case kCouponsValue:
                message = "暂无优惠券，先看看别的吧"
            case kCouponsValue:
                message = "这张卡还没有赠送记录"
            case kCalendarRecordValue:
                message = "暂无领取记录，先看看别的吧"
            default:
                message = "暂无内容，先看看别的吧"
            }
        case .faild:
            message = "加载失败，请稍后再试"
        case .lost:
            message = "网络连接不顺畅，请检查网络!"
        }
        return message
    }
}
