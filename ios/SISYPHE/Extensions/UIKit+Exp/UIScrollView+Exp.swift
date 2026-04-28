//
//  UIScrollView+Exp.swift
//  framework
//
//  Created by liyuanbo on 2019/8/8.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.QLoadingType
import typealias SiSYPHEBase.Function
import SiSYPHEBase
import ESPullToRefresh
import SnapKit
import UIKit
import Lottie

extension UIScrollView {
    
    func exp_autoFresh() {
        self.es.startPullToRefresh()
    }
    
    func exp_addPullToRefresh(
        executeIncremental: CGFloat = 60, _ animation: Bool = true, isIndex: Bool = false, type: QLoadingType = .green,
        handler: @escaping (() -> Void)
    ) {
        
        var header: ESRefreshProtocol & ESRefreshAnimatorProtocol {
            var header: (ESRefreshProtocol & ESRefreshAnimatorProtocol)!
            if isIndex {
                header = QRefreshIndexHeaderAnimator()
                header.insets = self.contentInset
            } else if !animation {
                let h = ESRefreshHeaderAnimator.init(frame: CGRect.zero)
                h.pullToRefreshDescription = "下拉刷新"
                h.releaseToRefreshDescription = "松开立即刷新"
                h.loadingDescription = "下拉刷新..."
                header = h
            } else {
                let h = QRefreshHeaderAnimator()
                if type == .white {
                    h.imageView.animation = LottieAnimation.named("sif_loading_2")
                }
                h.state = .pullToRefresh
                header = h
            }
            
            header.executeIncremental = executeIncremental
            return header
        }
        
        self.es.addPullToRefresh(animator: header) {
            handler()
        }
    }
    
    func exp_addInfiniteScrolling(
        _ executeIncremental: CGFloat? = nil, type: QLoadingType = .green, handler: @escaping (() -> Void)
    ) {
        var footer: QRefreshFooterAnimator {
            let f = QRefreshFooterAnimator()
            if type == .white {
                f.imageView.animation = LottieAnimation.named("sif_loading_2")
            }
            if let executeIncremental = executeIncremental {
                f.executeIncremental = executeIncremental
            }
            return f
        }
        self.es.addInfiniteScrolling(animator: footer) {
            handler()
        }
    }
    
    func exp_closeFreshing() {
        self.es.stopPullToRefresh(ignoreDate: true, ignoreFooter: true)
    }
    
    func exp_closeLoading(_ noMore: Bool = false, _ showLabel: Bool = false) {
        if noMore {
            self.es.noticeNoMoreData()
            self.es.base.footer?.isHidden = !showLabel
            (self.footer?.animator as? QRefreshFooterAnimator)?.showMessage = showLabel
        } else {
            self.es.stopLoadingMore()
            self.footer?.isHidden = false
            self.es.resetNoMoreData()
            (self.footer?.animator as? QRefreshFooterAnimator)?.showMessage = false
        }
    }
    
    func exp_resetNoMoreData(_ noMore: Bool = false) {
        self.es.resetNoMoreData()
    }
    
    func addEmptyDataSet<T: EmptyDataSetSource & EmptyDataSetDelegate>(_ delegate: T) {
        self.emptyDataSetSource = delegate
        self.emptyDataSetDelegate = delegate
        self.emptyDataSetView { (emptyView) in
            emptyView.isHidden = true
        }
    }
    
    func removeEmptyDataSet() {
        self.emptyDataSetSource = nil
        self.emptyDataSetDelegate = nil
        self.emptyDataSetView { (emptyView) in
            emptyView.removeFromSuperview()
        }
    }
    /// 获取长图
    var captureLongImage: UIImage? {
        
        var image: UIImage?
        let savedContentOffset = contentOffset
        let savedFrame = frame
        
        contentOffset = .zero
        frame = CGRect(
            x: 0, y: 0,
            width: self.frame.size.width,
            height: contentSize.height)
        
        UIGraphicsBeginImageContext(frame.size)
        UIGraphicsBeginImageContextWithOptions(
            CGSize(
                width: frame.size.width,
                height: frame.size.height),
            false,
            UIScreen.main.scale)
        layer.render(in: UIGraphicsGetCurrentContext()!)
        image = UIGraphicsGetImageFromCurrentImageContext()
        UIGraphicsEndImageContext()
        
        contentOffset = savedContentOffset
        frame = savedFrame
        
        return image
        
    }
}

enum QEmptyState {
    ///空
    case empty
    ///数据加载失败
    case faild
    ///网络丢失
    case lost
}
/// 内容被删除时样式
let kOrderDeleteValue = "kOrderDeleteValue"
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
///未开启定位
let KStoreFindBookValue = "KStoreFindBookValue"
///无数据
let KStoreFindBookNoBookValue = "KStoreFindBookNoBookValue"
/// 阅历领取记录 空
let kCalendarRecordValue = "kCalendarRecordValue"

let kLifeDeleteValue: String = "kLifeDeleteValue"
let kCartScrollViewValue: String = "kCartScrollViewValue"
let kMyCommentScrollViewValue: String = "kMyCommentScrollViewValue"
let kIntegralCollectionViewValue = "kIntegralCollectionViewValue"
let kSobotGoodsValue = "kSobotGoodsValue"
let kPersonPageValue: String = "kPersonPageValue"
let kPersonPageAuthValue: String = "kPersonPageAuthValue"
let kCardsListValue: String = "kCardsListValue"
let kActivityVouchersListValue: String = "kActivityVouchersListValue"

extension UIScrollView: EmptyDataSetSource, EmptyDataSetDelegate {
    static var emptyKey = "emptyKey"
    var emptyState: (QEmptyState, Function?)! {
        get {
            return (objc_getAssociatedObject(self, &UIScrollView.emptyKey) as? (QEmptyState, Function?))
            ?? (.empty, nil)
        }
        set {
            objc_setAssociatedObject(
                self, &UIScrollView.emptyKey, newValue, .OBJC_ASSOCIATION_RETAIN_NONATOMIC)
            delayToMainThread(0.1) {
                self.emptyDataSetView { (emptyView) in
                    emptyView.isHidden = false
                }
                self.reloadEmptyDataSet()
            }
        }
    }
    
    static var verticalOffsetKey: String = "verticalOffsetKey"
    public var verticalOffset: CGFloat {
        get {
            return objc_getAssociatedObject(self, &UIScrollView.verticalOffsetKey) as? CGFloat ?? -100
        }
        
        set {
            objc_setAssociatedObject(
                self, &UIScrollView.verticalOffsetKey, newValue, .OBJC_ASSOCIATION_COPY_NONATOMIC)
        }
    }
    
    static var emptyMessageKey: String = "emptyMessageKey"
    public var emptyMessage: String {
        get {
            return objc_getAssociatedObject(self, &UIScrollView.emptyMessageKey) as? String
            ?? "暂无内容，先看看别的吧"
        }
        set {
            objc_setAssociatedObject(
                self, &UIScrollView.emptyMessageKey, newValue, .OBJC_ASSOCIATION_COPY_NONATOMIC)
        }
    }
    
    @objc public func verticalOffset(forEmptyDataSet scrollView: UIScrollView) -> CGFloat {
        if let value = self.accessibilityValue {
            switch value {
            case kCartScrollViewValue:
                return 0
            default:
                break
            }
        }
        return self.verticalOffset
    }
    
    public func spaceHeight(forEmptyDataSet scrollView: UIScrollView) -> CGFloat {
        return 27.fit
    }
    
    @objc public func description(forEmptyDataSet scrollView: UIScrollView) -> NSAttributedString? {
        var message = "暂无内容，先看看别的吧"
        let state = emptyState.0
        
        var color: UIColor
        if self.accessibilityValue == kWinWillContentListValue {
            color = UIColor.adapterColor("#DFD3C3")
        } else if self.accessibilityValue == kFocusContentListValue {
            color = UIColor.black
        } else {
            color = UIColor.xBlack(0.25)
        }
        
        switch state {
        case .empty:
            switch self.accessibilityValue {
                
            case kOrderDeleteValue:
                message = "该订单已被删除"
            case kShopOrderListValue:
                message = "您还没有相关订单"
            case kCartScrollViewValue:
                message = "购物车是空的，再去逛逛吧"
            case kLifeDeleteValue:
                message = "当前商品不存在"
            case kMyCommentScrollViewValue:
                message = "暂无内容，先看看别的吧"
            case kIntegralCollectionViewValue:
                message = "您暂时还没有积分哦"
            case kSobotGoodsValue:
                message = "这里什么都没有哦"
            case kAddressListValue:
                message = "暂无地址，先添加您的地址吧"
            case kCouponsValue:
                message = "暂无优惠券，先看看别的吧"
            case kCalendarRecordValue:
                message = "暂无领取记录，先看看别的吧"
            default:
                message = self.emptyMessage
            }
        case .faild:
            message = "加载失败，请稍后再试"
        case .lost:
            message = "网络连接不顺畅，请检查网络!"
        }
        
        let str = message
        let attr = NSMutableAttributedString.init(string: str)
        attr.addAttributes(
            [
                NSAttributedString.Key.font: UIFont.xLight(14),
                NSAttributedString.Key.foregroundColor: color,
            ], range: NSRange(location: 0, length: str.count))
        
        return attr
    }
    
    public func emptyDataSet(_ scrollView: UIScrollView, didTapButton button: UIButton) {
        if emptyState.1 != nil {
            emptyState.1!()
        }
    }
    
    public func buttonImage(forEmptyDataSet scrollView: UIScrollView, for state: UIControl.State)
    -> UIImage?
    {
        let state = emptyState.0
        switch state {
        case .lost, .faild:
            return R.image.btn_empty_refresh()
        default:
            return nil
        }
    }
    
    public func image(forEmptyDataSet scrollView: UIScrollView) -> UIImage? {
        
        let state = emptyState.0
        if state == .lost || state == .faild {
            return R.image.no_network()
        }
        
        if self.accessibilityValue == kCartScrollViewValue
            || self.accessibilityValue == kShopOrderListValue
        {
            return R.image.no_shopOrderList()
        } else if self.accessibilityValue == kAddressListValue {
            return R.image.no_addressList()
        } else if self.accessibilityValue == kStoreListValue {
            return R.image.no_storeList()
        } else if self.accessibilityValue == kContentListValue {
            return R.image.no_contentList()
        } else if self.accessibilityValue == kFocusContentListValue {
            if UIColor.black == .white {
                return R.image.no_contentList_white()
            }
            return R.image.no_contentList()
        } else if self.accessibilityValue == kWinWillContentListValue {
            return R.image.no_contentList_winwill()
        } else if self.accessibilityValue == kIntegralValue {
            return R.image.no_integral()
        } else if self.accessibilityValue == kCouponsValue {
            return R.image.no_Coupons()
        } else if self.accessibilityValue == kOrderDeleteValue
                    || self.accessibilityValue == kLifeDeleteValue
        {
            return R.image.no_delete()
        } else if self.accessibilityValue == kCardsListValue {
            return R.image.cards_list_empty()
        } else if self.accessibilityValue == kActivityVouchersListValue {
            return R.image.activity_vouchers()
        } else if self.accessibilityValue == kUGCDetailValue {
            return R.image.ugc_error_image()
        } else if self.accessibilityValue == KStoreFindBookValue {
            return R.image.fb_list_empty()
        } else if self.accessibilityValue == KStoreFindBookNoBookValue {
            return R.image.fb_list_nobook()
        } else if self.accessibilityValue == kCalendarRecordValue {
            return R.image.nc_record_empty()
        }
        return R.image.pld_empty()
    }
    
    public func emptyDataSetShouldAllowTouch(_ scrollView: UIScrollView) -> Bool {
        return true
    }
    
    public func emptyDataSetShouldAllowScroll(_ scrollView: UIScrollView) -> Bool {
        return true
    }
    
    public func customView(forEmptyDataSet scrollView: UIScrollView) -> UIView? {
        if emptyState.0 == .empty {
            if self.accessibilityValue == kPersonPageValue {
                return PersonPageHandle.nodataView(type: .empty)
            } else if self.accessibilityValue == kPersonPageAuthValue {
                return PersonPageHandle.nodataView(type: .guest)
            }
        }
        return nil
    }
}
