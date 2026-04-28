//
//  SINewRouterURLMap.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/7/4.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import class HandyJSON.JSONDeserializer
import SiSYPHEBase
import class SiSYPHEOCLegacy.CCColorCube
import SiSYPHEUIKit
import SiSYPHEUrlRoutes
import UIKit
import URLNavigator
import StoreKit

class SINewRouterURLMap: Navigator {
    static func initialize() {
        // MARK: - H5分享
        
        addNormalHandle(url: SiSYPHEURLPathMap.routeShare.rawValue) { queryParam, _, _ in
            
            ShareTool.share.shareShow(queryParam: queryParam)
        }
        
        addNormalHandle(url: SiSYPHEURLPathMap.login.rawValue) { _, _, _ in
            if SiSYPHEAuth.isSignIn {
                QToast(message: "您已登录")
                return
            }
            QLink.linkLogin()
        }
        
        // MARK: - 跳转文章列表
        
        addNormalPush(url: SiSYPHEURLPathMap.routeReadBookSelectionList.rawValue) { queryParam, _, _ in
            // 全参数
            // style=column&categoryName=xxx&categoryId=xxx&categoryPath=xxx&channel=4
            if let path = queryParam?["categoryPath"] as? String {
                let articleListVC = ArticleCategoryListVC()
                articleListVC.categoryItem = (queryParam?["categoryId"] as? String ?? "", path)
                return articleListVC
            }
            assert(true, "categoryPath缺失！")
            return nil
        }
        
        // MARK: - 跳转文章详情
        
        addNormalPush(url: SiSYPHEURLPathMap.routeReadDetail.rawValue) { queryParam, _, _ in
            if let artId = queryParam?["articleId"] as? String {
                let articleModel = ArticleListModel()
                articleModel.articleId = artId
                let articleVC = ArticleDetailVC()
                articleVC.model = articleModel
                return articleVC
            }
            assert(true, "articleId缺失！")
            return nil
        }
        
        // MARK: - 视频详情
        
        addNormalPush(url: SiSYPHEURLPathMap.routeReadVideoDetail.rawValue) { queryParam, _, _ in
            if let videoId = queryParam?["videoId"] as? String {
                let videoDetailVC = VideoDetailVC()
                videoDetailVC.videoId = videoId
                return videoDetailVC
            }
            assert(true, "videoId缺失！")
            return nil
        }
        
        // MARK: - 新品速递
        
        addNormalPush(url: SiSYPHEURLPathMap.routeReadNewBook.rawValue) { _, _, _ in
            let newVC = SSNewGoodsRootVC()
            return newVC
        }
        
        // MARK: - 普通店全部分类页面
        
        addNormalPush(url: SiSYPHEURLPathMap.routeMirrorStoreCategory.rawValue) { queryParam, _, _ in
            if let model = SIConversionTool<SIMirrorStoreCategoryModel>().parseDic(queryParam) {
                let child = VirtualStoreFullClassificationVC()
                child.customTitle = model.title
                child.stationCode = model.stationCode
                child.toolBarStyle = model.storeStyle
                return child
            }
            return nil
        }
        
        // MARK: - 首页
        
        addNormalHandle(url: SiSYPHEURLPathMap.routeAppMain.rawValue) { queryParam, _, _ in
            if let model = SIConversionTool<SIAppMainModel>().parseDic(queryParam) {
                DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + Double(model.delay)) {
                    guard var currentVC = NSObject.getCurrentVC() else { return }
                    if let modalView = QMainWindow?.subviews.first(where: { $0.isKind(of: QModalView.self) }) as? QModalView {
                        modalView.dismiss()
                    }
                    
                    while currentVC.presentingViewController != nil {
                        let presentingVC = currentVC.presentingViewController!
                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                            currentVC.dismiss(animated: false)
                        }
                        currentVC = presentingVC
                    }
                    currentVC.dismiss(animated: false)
                    TabBarViewController.instance.navigationController?.popToRootViewController(animated: false)
                    TabBarViewController.instance.navigationController?.view.isHidden = false
                    TabBarViewController.instance.selectedIndex = model.index
                }
            }
        }
        
        // MARK: - 跳转重磅详情
        
        addNormalPush(url: SiSYPHEURLPathMap.routeHeavyDetails.rawValue) { queryParam, _, _ in
            if let id = queryParam?["id"] as? String {
                let vc = SIWebviewToolVC()
                if SiSYPHEAuth.isSignIn {
                    vc.urlWithParameters = ("\(QWebUrl.blockbusterDetailUrl)", ["id": id, "token": SiSYPHEAuth.token])
                } else {
                    vc.urlWithParameters = ("\(QWebUrl.blockbusterDetailUrl)", ["id": id])
                }
                return vc
            }
            assert(true, "id缺失！")
            return nil
        }
        
        // MARK: - 动漫馆全部活动页
        
        addNormalPush(url: SiSYPHEURLPathMap.routeAnimeDoings.rawValue) { _, _, _ in
            SICartoonActivityListVC()
        }
        
        // MARK: - 动漫馆首页
        
        addNormalPush(url: SiSYPHEURLPathMap.routeAnimeDetail.rawValue) { _, _, _ in
            SICartoonGoodsVC()
        }
        
        // MARK: - 少儿首页
        
        addNormalPush(url: SiSYPHEURLPathMap.routeChildrenHall.rawValue) { _, _, _ in
            SIChildrenVC()
        }
        
        // MARK: - 文创首页
        
        addNormalPush(url: SiSYPHEURLPathMap.routeCulturalMuseum.rawValue) { _, _, _ in
            LifeLibraryVC()
        }
        
        // MARK: - 文创重点推荐列表
        
        addNormalPush(url: SiSYPHEURLPathMap.routeCulturalMuseumImportant.rawValue) { _, _, _ in
            RankHighlyRecommendVC()
        }
        
        // MARK: - 文创馆榜单
        
        addNormalPush(url: SiSYPHEURLPathMap.routeCulturalMuseumBrandDetail.rawValue) { queryParam, _, _ in
            let vc = LifeLibraryRankVC()
            if let timeType = queryParam?["timeType"] as? String {
                vc.timeType = RankDetailTimeType.init(rawValue: timeType) ?? RankDetailTimeType.day
            }
            return vc
        }
        
        // MARK: - UGC广场发布器-阅读瞬间
        
        addNormalHandle(url: SiSYPHEURLPathMap.routePublishDynamicRead.rawValue) { _, _, _ in
            if !QLink.hasJumpLogin() { return }
            // v1.12.0 增加发布管理
            QLoadUserConfiguration.fetchUserBehaviorAuthShield { enabel in
                if enabel {
                    QToast(message: "当前账号已被禁用发布动态功能")
                    return
                }
                QLink.link(ReadDynamicPublishVC())
            }
        }
        
        // MARK: - 营业执照|公司证照
        
        addNormalPush(url: SiSYPHEURLPathMap.routeUserLicensed.rawValue) { _, _, _ in
            CompanyLicenseVC()
        }
        
        // MARK: - 注销账号须知页面
        
        addNormalPush(url: SiSYPHEURLPathMap.routeLogoutProtocol.rawValue) { queryParam, _, _ in
            let vc = QWebVC()
            if let hybridTitle = queryParam?["hybridTitle"] as? String {
                vc.naviTitle = hybridTitle
            }
            if let hybridUrl = queryParam?["hybridUrl"] as? String {
                vc.urlString = hybridUrl
            }
            return vc
        }
        
        // MARK: - 注销账号
        
        addNormalPush(url: SiSYPHEURLPathMap.routeLogoutAccount.rawValue) { queryParam, _, _ in
            let checklistVC = CancellationChecklistVC()
            if let isRejected = queryParam?["isRejected"] as? String {
                checklistVC.rejected = isRejected == "true"
            }
            return checklistVC
        }
        
        // MARK: - 注销挽留页
        
        addNormalPush(url: SiSYPHEURLPathMap.routeLogoutAccount2Retain.rawValue) { queryParam, _, _ in
            let checklistVC = CancellationRetainVC()
            if let json = queryParam?["retainItems"] as? String {
                // 将字符串转换为Data
                if let jsonData = json.data(using: .utf8) {
                    do {
                        if let dictionary = try JSONSerialization.jsonObject(with: jsonData, options: []) as? [String: Any] {
                            if let object = JSONDeserializer<RetainItems>.deserializeFrom(dict: dictionary) {
                                checklistVC.retainItems = object
                            }
                        }
                    } catch {
                    }
                }
            }
            return checklistVC
        }
        
        // MARK: - 注销原因页
        
        addNormalPush(url: SiSYPHEURLPathMap.routeLogoutAccount2Reason.rawValue) { _, _, _ in
            CancellationSubmitVC()
        }
        
        // MARK: - 注销成功页
        
        addNormalPush(url: SiSYPHEURLPathMap.routeLogoutAccount2Successfully.rawValue) { _, _, _ in
            CancellationApplySuccessVC()
        }
        
        // MARK: - 榜单详情
        
        addNormalPush(url: SiSYPHEURLPathMap.routeMarketAnnualBrandDetail.rawValue) { queryParam, _, _ in
            if let model = SIConversionTool<SIBrandDetailRouteModel>().parseDic(queryParam) {
                let vc = NewTotalRankDetailVC()
                vc.type = model.type
                vc.fatherCode = model.fatherCode
                vc.code = model.code
                vc.timeType = model.timeType
                return vc
            }
            assert(true, "榜单没有传入正确的参数!")
            return nil
        }
        
        // MARK: - 线下订单电子小票预览
        
        addNormalPush(url: SiSYPHEURLPathMap.routeOfflineDetailTicketPreview.rawValue) { queryParam, _, _ in
            // 将JSON字符串转换为模型
            if let json = queryParam?["data"] as? String {
                // 将字符串转换为Data
                if let jsonData = json.data(using: .utf8) {
                    do {
                        if let dictionary = try JSONSerialization.jsonObject(with: jsonData, options: []) as? [String: Any] {
                            if let object = JSONDeserializer<OfflineOrderModel>.deserializeFrom(dict: dictionary) {
                                let vc = ElectronicTicketVC()
                                vc.model = object
                                return vc
                            }
                        }
                    } catch {
                    }
                }
            }
            
            assert(true, "没有传入正确的参数!")
            return nil
        }
        
        // MARK: - 通用活动页面
        
        addNormalPush(url: SiSYPHEURLPathMap.routeMarketActivityWeb.rawValue) { queryParam, _, _ in
            if let url = queryParam?["url"] as? String {
                let webVC = SIWebviewToolVC()
                webVC.url = url
                return webVC
            }
            return nil
        }
        
        // MARK: - 出版社商品搜索
        
        addNormalPush(url: SiSYPHEURLPathMap.routeSearchPressProduct.rawValue) { queryParam, _, _ in
            if let model = SIConversionTool<SISearchPressProductnfo>().parseDic(queryParam) {
                let vc = PressGoodsListVC()
                vc.pressName = model.searchPressSearchName
                vc.pressType = model.searchPressSearchType
                return vc
            }
            return nil
        }
        
        // MARK: - 本书其他版本
        
        addNormalPush(url: SiSYPHEURLPathMap.routeOtherVersionBookList.rawValue) { queryParam, _, _ in
            if let spuCode = queryParam?["spuCode"] as? String {
                let vc = BookOtherVersionVC()
                vc.spuCode = spuCode
                return vc
            }
            assert(true, "没有传入正确的参数!")
            return nil
        }
        
        // MARK: - 商品详情---书摘列表
        
        addNormalPush(url: SiSYPHEURLPathMap.routeBookExtractList.rawValue) { queryParam, _, _ in
            if let spuCode = queryParam?["spuCode"] as? String {
                let vc = BookDetailAllDigestListVC()
                vc.spuCode = spuCode
                return vc
            }
            assert(true, "没有传入正确的参数!")
            return nil
        }
        
        // MARK: - 书摘、书摘、动态书单、阅读瞬间详情
        
        addNormalPush(url: SiSYPHEURLPathMap.routeReadBookExtract.rawValue) { queryParam, _, _ in
            if let refType = queryParam?["refType"] as? Int, let categoryId = queryParam?["categoryId"] as? String {
                let vc = ReviewDetailVC()
                if let isAnchorPoint = queryParam?["isAnchorPoint"] as? String {
                    vc.isAutoScrollToCommentModule = isAnchorPoint.bool ?? false
                }
                if let commentSourceFrom = queryParam?["commentSourceFrom"] as? String {
                    vc.firstSourcePage_Evar = commentSourceFrom
                }
                vc.refTuple = (categoryId, refType)
                return vc
            }
            assert(true, "没有传入正确的参数!")
            return nil
        }
        
        // MARK: - 少儿馆榜单列表
        
        addNormalPush(url: SiSYPHEURLPathMap.childrenHallBrandList.rawValue) { _, _, _ in
            ChildrenRankVC()
        }
        
        // MARK: - 月度榜单
        
        addNormalPush(url: SiSYPHEURLPathMap.routeMonthBrandList.rawValue) { _, _, _ in
            IndexRankListVC()
        }
        
        // MARK: - 个人信息查询
        
        addNormalPush(url: SiSYPHEURLPathMap.routePersonalInfo.rawValue) { _, _, _ in
            PersonalInfoVC()
        }
        
        // MARK: - 个人信息下载
        
        addNormalPush(url: SiSYPHEURLPathMap.routePersonalDownload.rawValue) { _, _, _ in
            PersonalDownloadVC()
        }
        
        // MARK: - 个人资料
        
        addNormalPush(url: SiSYPHEURLPathMap.routePersonalMaterial.rawValue) { _, _, _ in
            PersonalDataVC()
        }
        
        // MARK: - 当前设备信息
        
        addNormalPush(url: SiSYPHEURLPathMap.routeDeviceInfo.rawValue) { _, _, _ in
            DeviceInfoVC()
        }
        
        // MARK: - 少儿馆搜索
        
        addNormalHandle(url: SiSYPHEURLPathMap.routeSearchChildren.rawValue) { queryParam, _, context in
            if let searchShading = queryParam?["searchShading"] as? String, let sourceFrom = queryParam?["sourceFrom"] as? String {
                let searchVc = ChildrenSearchRootVC()
                searchVc.searchSourceType = .children
                searchVc.shadingWord = searchShading
                searchVc.shadingWordArr = context as? [ShadingWordModel] ?? [ShadingWordModel]()
                searchVc.fromView = sourceFrom
                let searchRootVC = searchVc.si.addNavigation()
                searchRootVC.modalPresentationStyle = .custom
                searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
                searchRootVC.modalPresentationCapturesStatusBarAppearance = true
                NSObject.getCurrentVC()?.present(searchRootVC, animated: true) {
                    searchRootVC.transitioningDelegate = SearchTransitionAnimator.instance
                }
            }
            assert(true, "没有传入正确的参数!")
        }
        
        // MARK: - 少儿馆分类
        
        addNormalPush(url: SiSYPHEURLPathMap.childrenCategory.rawValue) { _, _, _ in
            ChildrenFullCategoryVC()
        }
        
        // MARK: - 少儿（馆）分类商品列表
        
        addNormalPush(url: SiSYPHEURLPathMap.childrenCategoryProductList.rawValue) { queryParam, _, _ in
            let goodsListVC = ChildrenGoodsListVC()
            if let childrenCategoryAgeCode = queryParam?["childrenCategoryAgeCode"] as? String {
                goodsListVC.ageTagCode = childrenCategoryAgeCode
            }
            if let categoryCode = queryParam?["childrenCategoryCommonCode"] as? String {
                goodsListVC.categoryCode = categoryCode
            }
            if let floorTitle = queryParam?["floorTitle"] as? String {
                goodsListVC.floorTitle = floorTitle
            }
            return goodsListVC
        }
        
        // MARK: - React Native 容器
        
        addNormalPush(url: SiSYPHEURLPathMap.reactNativeContainer.rawValue) { queryParam, _, _ in
            let vc = RNBaseViewController(module: queryParam?["moduleName"] as? String ?? "", initialProperties: queryParam?["initialProperties"] as? [AnyHashable: Any])
            vc.title = queryParam?["title"] as? String
            vc.isLifecycleEventEnabled = queryParam?["isLifecycleEventEnabled"] as? Bool ?? false
            return vc
        }
        
        // MARK: - 积分商品详情
        
        addNormalPush(url: SiSYPHEURLPathMap.integralProductDetails.rawValue) { queryParam, _, _ in
            let vc = IntegralGoodsDetailVC()
            let model = IntegralGoodsModel()
            if let productCode = queryParam?["productCode"] as? String {
                model.productCode = productCode
            }
            if let productType = queryParam?["productType"] as? String {
                model.productType = productType
            }
            if let ruleId = queryParam?["ruleId"] as? Int {
                let stateInfoDTO = IntegralGoodsStateInfo()
                stateInfoDTO.ruleId = ruleId
                model.stateInfoDTO = stateInfoDTO
            }
            if let productName = queryParam?["productName"] as? String {
                model.productName = productName
            }
            vc.goodsModel = model
            return vc
        }
        
        // MARK: - 积分订单详情
        
        addNormalPush(url: SiSYPHEURLPathMap.integralOrderDetail.rawValue) { queryParam, _, _ in
            let vc = IntegralOrderDetailVC()
            if let orderCode = queryParam?["orderCode"] as? String {
                vc.orderNo = orderCode
            }
            return vc
        }
        
        // MARK: - 主题找书主题列表
        
        addNormalPush(url: SiSYPHEURLPathMap.routeMarketThemeSearchBookThemeList.rawValue) { queryParam, _, _ in
            let listVc = NewThemeListVC()
            if let categoryCode = queryParam?["categoryCode"] as? String {
                listVc.tagCode = categoryCode
            }
            return listVc
        }
        
        // MARK: - 发票列表
        
        addNormalPush(url: SiSYPHEURLPathMap.invoiceList.rawValue) { queryParam, _, _ in
            let vc = MyOrderInvoiceListVC()
            if let orderNo = queryParam?["orderNo"] as? String {
                vc.orderCode = orderNo
            }
            return vc
        }
        
        // MARK: - 发票预览页
        
        addNormalPush(url: SiSYPHEURLPathMap.invoicePreview.rawValue) { queryParam, _, _ in
            let vc = MyOrderInvoiceDetailVC()
            if let orderNo = queryParam?["orderNo"] as? String {
                vc.orderCode = orderNo
            }
            if let mediaUrl = queryParam?["mediaUrl"] as? String {
                vc.mediaUrl = mediaUrl
            }
            return vc
        }
        
        // MARK: - 修改密码
        
        addNormalPush(url: SiSYPHEURLPathMap.routeModifyPasswordVC.rawValue) { _, _, _ in
            let passwordVC = QModifyPasswordVC()
            let info = SiSYPHEAuth.userModel?.accountResponse
            passwordVC.passwordSetted = info?.passwordState == .setted
            return passwordVC
        }
        
        // MARK: - 修改手机号
        
        addNormalPush(url: SiSYPHEURLPathMap.routeModifyMobileVC.rawValue) { _, _, _ in
            QModifyMobileVC()
        }
        
        // MARK: - 个人隐私设置
        
        addNormalPush(url: SiSYPHEURLPathMap.routeSettingPrivacy.rawValue) { _, _, _ in
            if SiSYPHEAuth.isSignIn {
                return PrivacySettingVC()
            } else {
                return PrivacySettingUnLoginVC()
            }
        }
        
        // MARK: - 通用设置
        
        addNormalPush(url: SiSYPHEURLPathMap.routeGeneralSettingVC.rawValue) { _, _, _ in
            GeneralSettingViewController()
        }
        
        // MARK: - 视频自动播放设置
        
        addNormalPush(url: SiSYPHEURLPathMap.routeGeneralVideoSettingVC.rawValue) { _, _, _ in
            GeneralVideoSettingVC()
        }
        
        // MARK: - 账号安全
        
        addNormalPush(url: SiSYPHEURLPathMap.routeQSafeVC.rawValue) { _, _, _ in
            if !SiSYPHEAuth.isSignIn {
                QLink.linkLogin(from: NSObject.getCurrentVC())
                return nil
            }
            return QSafeVC()
        }
        
        // MARK: - 意见反馈
        
        addNormalPush(url: SiSYPHEURLPathMap.routeFeedback.rawValue) { _, _, _ in
            QFeedbackVC()
        }
        
        // MARK: - 我的点赞
        
        addNormalPush(url: SiSYPHEURLPathMap.routePersonalFabulous.rawValue) { queryParam, _, _ in
            let viewController = PersonalLikeManagerVC()
            if let code = queryParam?["personalHomepageUserCode"] as? String {
                viewController.userCode = code
            }
            if let setCurrentItemIndex = queryParam?["setCurrentItemIndex"] as? Int {
                viewController.index = setCurrentItemIndex
            }
            return viewController
        }
        
        // MARK: - 门店找书
        
        addNormalHandle(url: SiSYPHEURLPathMap.routeStoreFindBook.rawValue) { queryParam, _, _ in
            let json = QData.cache.string(forKey: QKeys.storeFindValue.rawValue)
            if let userChooseStoreInfoModel = StoreInfoModel.deserialize(from: json), LocationManager.instance.status != .unauthorized {
                let findVC = FindBookViewController()
                findVC.shopModel = userChooseStoreInfoModel
                findVC.useExchange = true
                QLink.link(findVC)
            } else {
                let bookVC = SSFBookSelectShopView()
                if let type = queryParam?["type"] as? Int {
                    bookVC.linkPage = QModalViewPage.getModalViewPage(type) ?? .dailyTopic
                } else {
                    bookVC.linkPage = .dailyTopic
                }
                bookVC.show()
            }
        }
        
        // MARK: - 售后订单列表
        
        addNormalPush(url: SiSYPHEURLPathMap.routeAfterSaleOrderList.rawValue) { _, _, _ in
            if QLink.hasJumpLogin() {
                return MyAfterOrderManagerVC()
            }
            return nil
        }
        
        // MARK: - 加入购物车抛物线动画
        
        addNormalHandle(url: SiSYPHEURLPathMap.routeShoppingCardAnimActivity.rawValue) { queryParam, _, context in
            
            if let startY = queryParam?["startY"] as? CGFloat, let startX = queryParam?["startX"] as? CGFloat, let endY = queryParam?["endY"] as? CGFloat, let endX = queryParam?["endX"] as? CGFloat {
                let animationView = UIImageView()
                
                if let image = context as? UIImage {
                    animationView.image = image
                } else {
                    guard let imgUrl = queryParam?["imgUrl"] as? String else { return }
                    animationView.si.loadImagePath(path: imgUrl)
                }
                animationView.contentMode = .scaleAspectFit
                animationView.frame = CGRect(center: CGPointMake(startX, startY), size: CGSize(width: 48.sfit, height: 48.sfit))
                animationView.cornerRadius = 24.sfit
                QMainWindow?.addSubview(animationView)
                
                let positionYAnimation = CABasicAnimation(keyPath: "position.y")
                positionYAnimation.fromValue = animationView.layer.position.y
                positionYAnimation.toValue = animationView.layer.position.y - 60
                positionYAnimation.duration = 0.05
                positionYAnimation.fillMode = .forwards
                positionYAnimation.isRemovedOnCompletion = false
                
                let scaleUpAnimation = CABasicAnimation(keyPath: "transform.scale")
                scaleUpAnimation.fromValue = 0.2
                scaleUpAnimation.toValue = 1
                scaleUpAnimation.duration = 0.05
                scaleUpAnimation.fillMode = .forwards
                scaleUpAnimation.isRemovedOnCompletion = false
                
                let groupAnimation = CAAnimationGroup()
                groupAnimation.animations = [positionYAnimation, scaleUpAnimation]
                groupAnimation.duration = 0.05
                groupAnimation.fillMode = .forwards
                groupAnimation.isRemovedOnCompletion = false
                
                animationView.layer.add(groupAnimation, forKey: "initialAnimation")
                
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                    // 设置曲线路径
                    let path = UIBezierPath()
                    path.move(to: CGPoint(x: animationView.center.x, y: animationView.center.y - 60))
                    
                    // 控制点设置为中间位置的偏移值
                    let controlPoint = CGPoint(x: animationView.center.x + 100, y: animationView.center.y - 200)
                    path.addQuadCurve(to: CGPoint(x: endX, y: endY), controlPoint: controlPoint)
                    
                    // 创建关键帧动画
                    let animation = CAKeyframeAnimation(keyPath: "position")
                    animation.path = path.cgPath
                    animation.duration = 0.5
                    animation.timingFunction = CAMediaTimingFunction(name: .easeIn)
                    
                    // 添加缩放效果，让商品变小
                    let scaleAnimation = CABasicAnimation(keyPath: "transform.scale")
                    scaleAnimation.fromValue = 1.0
                    scaleAnimation.toValue = 0.2
                    scaleAnimation.duration = 0.5
                    
                    // 组合动画
                    let groupAnimation = CAAnimationGroup()
                    groupAnimation.animations = [animation, scaleAnimation]
                    groupAnimation.duration = 0.5
                    groupAnimation.fillMode = .forwards
                    groupAnimation.isRemovedOnCompletion = false
                    
                    // 添加动画到动画视图
                    animationView.layer.add(groupAnimation, forKey: nil)
                    
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                        animationView.removeFromSuperview()
                    }
                }
            }
        }
        
        // MARK: - 作者详情
        
        addNormalPush(url: SiSYPHEURLPathMap.routeAuthorDetail.rawValue) { queryParam, _, _ in
            if let code = queryParam?["authorCode"] as? String {
                let authorDetailVC = AuthorDetailController()
                authorDetailVC.authorCode = code
                return authorDetailVC
            }
            return nil
        }
        
        // MARK: - 出版信息 出版社信息
        
        addNormalHandle(url: SiSYPHEURLPathMap.routePressInfo.rawValue) { queryParam, _, _ in
            if let json = queryParam?["data"] as? String, let skuCode = queryParam?["skuCode"] as? String {
                let dict = String.getDictionaryFromJSONString(jsonString: json)
                if let model = LifeModel.deserialize(from: dict) {
                    let view = MyBookPressDetailOldView()
                    view.linkPage = .dailyTopic
                    view.model = model
                    if let pressInfoUrl = model.currentSelectSku(skuCode: skuCode)?.pressInfoUrl, pressInfoUrl.count > 0 {
                        view.url = pressInfoUrl.removingPercentEncoding
                    }
                    view.show()
                }
            }
        }
        
        // MARK: - 出版信息 出版社信息V2
        
        addNormalHandle(url: SiSYPHEURLPathMap.routeV2PressInfo.rawValue) { queryParam, _, _ in
            if let url = queryParam?["url"] as? String {
                let view = MyBookPressDetailView()
                view.linkPage = .dailyTopic
                view.updateSnpKit()
                view.url = url
                view.show()
            }
        }
        
        // MARK: - 商品活动详情
        
        addNormalPush(url: SiSYPHEURLPathMap.routeGoodsPreferentialDetailo.rawValue) { queryParam, _, _ in
            if let model = SIConversionTool<SIActivityDetailModel>().parseDic(queryParam) {
                let activityDetailVC = GoodsActivityDetailVC()
                let activityModel: ProductActivityModel = ProductActivityModel()
                activityModel.activityCode = model.goodsActivityCode
                activityModel.activityType = model.goodsActivityStatusType
                activityModel.activityRuleCode = model.goodsActivityRuleCode
                activityDetailVC.activityModel = activityModel
                return activityDetailVC
            }
            assert(true, "榜单没有传入正确的参数!")
            return nil
        }
        
        //MARK: - 多作者弹窗 - sheet 商详
        addNormalHandle(url: SiSYPHEURLPathMap.routeAuthorListSheet.rawValue) { queryParam, values, context in
            var query = queryParam
            if let value = queryParam?["list"] as? String, let jsonData = value.data(using: .utf8) {
                do {
                    if let jsonArray = try JSONSerialization.jsonObject(with: jsonData, options: .fragmentsAllowed) as? [[String: Any]] {
                        query?.updateValue(jsonArray, forKey: "list")
                    }
                } catch {
                    return
                }
            }
            
            if let viewModel = SIConversionTool<SIAuthorListSheetModel>().parseDic(query) {
                let authorSheet = SIGoodsDetailAuthorSheet()
                authorSheet.setupAuthorModelsList(models: viewModel.list, viewModel.title)
                authorSheet.show()
            }
            
        }
        
        //MARK: - 应用内评分
        addNormalHandle(url: SiSYPHEURLPathMap.routeAppStoreStar.rawValue) { _, _, _ in
            if let scene = UIApplication.shared.connectedScenes.first(where: { $0.activationState == .foregroundActive }) as? UIWindowScene {
                DispatchQueue.main.async {
                    if #available(iOS 18.0, *) {
                        AppStore.requestReview(in: scene)
                    } else {
                        SKStoreReviewController.requestReview(in: scene)
                    }
                }
            }
        }
        
        //MARK: - 门店
        addNormalHandle(url: SiSYPHEURLPathMap.routeStoreIndex.rawValue) { _, _, _ in
            let isBetaUser = TimeUnit.sharedInstance.configModelVariable.value.aiConfig.isBetaUser
            if isBetaUser {
                QLink.link(VirtualStoreMapVC())
            } else {
                QLink.linkHome(index: 2)
                //                QLink.linkHome(index: TabbarEnum.store.rawValue)
            }
        }
        
        //MARK: - 积分兑换记录
        addNormalPush(url: SiSYPHEURLPathMap.routeIntegralRecordConversion.rawValue) { _, _, _ in
            return IntegralChangeRecordVC()
        }
        
        
        //MARK: - 新版商品详情
        addNormalHandle(url: SiSYPHEURLPathMap.routeNewGoodsDetail.rawValue) { queryParam, _, context in
            if let model = GoodsLinkModel.deserialize(from: queryParam) {
                let vc = SIGoodsDetailVC()
                vc.stationCode = model.stationCode
                vc.spuCode = model.spuCode
                vc.sourcePage = model.sourcePage
                vc.sourceComponent = model.sourceComponent
                QLink.link(vc)
            }
            assert(true, "商品详情参数缺失！")

//            return nil
        }
        
        //MARK: - 全部分类列表(主列表)
        addNormalPush(url: SiSYPHEURLPathMap.routeAllCategoryToMain.rawValue) { queryParam, _, _ in
            let vc = FullLoadCategoryVC()
            if let categoryCode = queryParam?["categoryCurrentCode"] as? String {
                let category = Category()
                category.categoryCode = categoryCode
                if let categoryName = queryParam?["categoryName"] as? String {
                    category.categoryName = categoryName
                }
                vc.leftFirstCategory = category
            }
            return vc
        }
        
        
        //MARK: - 重磅聚合页
        addNormalPush(url: SiSYPHEURLPathMap.routeHeavyAggregate.rawValue) { queryParam, _, _ in
            let vc = SIHeavyweightAggVC()
            guard let queryParam = queryParam else { return vc }
            if let selectTab = queryParam["select_tab"] as? String {
                if selectTab == "Heavy" {
                    /// 重磅
                    vc.selectIndex = 0
                } else if selectTab == "HeightValue" {
                    /// 高值珍藏
                    vc.selectIndex = 1
                }  else if selectTab == "HighPopular" {
                    /// 超高人气
                    vc.selectIndex = 2
                } else if selectTab == "ExclusiveSpecial" {
                    /// 独家定制
                    vc.selectIndex = 3
                } else if selectTab == "NewBooks" {
                    /// 精选新书
                    vc.selectIndex = 4
                }  else if selectTab == "ComingSoon" {
                    /// 即将上架
                    vc.selectIndex = 5
                }
            }
            if let cardType = queryParam["select_tab_second"] {
                //                enum class NewBooksSelectTab {
                //                    /**编辑推荐*/
                //                    EditorChoice,
                //
                //                    /**全部精选*/
                //                    AllPicked,
                //
                //                    /**其它分类*/
                //                    OtherCategory
                //                }
                //                vc.cardType = cardType as? SIHomeCardTypeEnum ?? .EXQUISITE_BIG_CARD
            }
            return vc
        }
        
        //MARK: - 通知
        addNormalPush(url: SiSYPHEURLPathMap.routeMessageNotice.rawValue) { queryParam, _, _ in
            let noticeVC = MessageNoticeController()
            //            style：Int
            //            1通知   2订单消息   3官方消息]
            if let style = queryParam?["style"] as? Int {
                if style == 1 {
                } else if style == 2 {
                    noticeVC.tagList = [MessageType.order.rawValue]
                } else if style == 3 {
                    noticeVC.tagList = [MessageType.official.rawValue]
                }
            }
            return noticeVC
        }
        
        //MARK: - 新增地址
        addNormalPush(url: SiSYPHEURLPathMap.routeAddressNew.rawValue) { queryParam, _, context in
            let addressVC = QAddressVC()
            if let newAddress = queryParam?["newAddress"] as? Int {
                // 0:管理页-新增，1：管理页-编辑，2：直接新增
                addressVC.isAddAction = newAddress == 1 ? false : true
            }
            if let addressModel = queryParam?["addressModel"] as? [String : Any], let model = QAddressModel.deserialize(from: addressModel) {
                addressVC.originalAddress = model
            }
            if let addressCount = queryParam?["addressCount"] as? Int {
                addressVC.addressCount = addressCount
            }
            
            if let callback = queryParam?["callback"] as? ((QAddressModel?) -> Void)? {
                addressVC.result = { addressModel in
                    callback?(addressModel)
                }
            }
            return addressVC
        }
        
        //MARK: - 推荐好物、最新上架、限时特惠、角落好书
        addNormalPush(url: SiSYPHEURLPathMap.routeProductList.rawValue) { queryParam, _, _ in
            // 角落好书，精品畅销
            let vc = GoodsSpecialManagerVC()
            vc.type =  .sales
            return vc
        }
        
        //MARK: - 商品分组
        addNormalPush(url: SiSYPHEURLPathMap.routeGroupProductList.rawValue) { queryParam, _, _ in
            let vc = GoodsGroupVC()
            if let groupCurrentCode = queryParam?["groupCurrentCode"] as? String {
                vc.groupId = groupCurrentCode
            }
            if let groupCurrentName = queryParam?["groupCurrentName"] as? String {
                vc.customTitle = groupCurrentName
            }
            return vc
        }
        
        //MARK: - 修改个人简介
        addNormalPush(url: SiSYPHEURLPathMap.routeModifyPersonalIntroduce.rawValue) { queryParam, _, _ in
            return PersonBriefVC()
        }
        
        //MARK: - 更新昵称
        addNormalPush(url: SiSYPHEURLPathMap.routeUpdateNickName.rawValue) { queryParam, _, _ in
            return QNicknameVC()
        }
        
        //MARK: - 线上订单详情
        addNormalPush(url: SiSYPHEURLPathMap.routeOnlineOrderDetail.rawValue) { queryParam, _, _ in
            let vc = MyOrderDetailVC()
            if let orderNo = queryParam?["orderNo"] as? String {
                vc.orderNo = orderNo
            }
            return vc
        }
        
        //MARK: - 线下订单详情
        addNormalPush(url: SiSYPHEURLPathMap.routeOfflineOrderDetail.rawValue) { queryParam, _, _ in
            let vc = StoreOrderDetailVC()
            if let orderNo = queryParam?["orderNo"] as? String {
                vc.orderNo = orderNo
            }
            return vc
        }
        
        //MARK: - 逛店首页
        addNormalHandle(url: SiSYPHEURLPathMap.routeShopAroud.rawValue) { queryParam, values, context in
//            guard let window = UIWindow.key, !SIWindowShoppingVC.instance.animationDoing else { return }
//            window.addSubview(SIWindowShoppingVC.instance.view)
//            SIWindowShoppingVC.instance.refresh()
//            SIWindowShoppingVC.instance.view.snp.makeConstraints { make in
//                make.edges.equalToSuperview()
//            }
            if SIWindowShoppingManager.instance.showWindowShoppingVC {
                return
            }
            SIWindowShoppingManager.instance.showWindowShoppingVC = true
            let vc = SIWindowShoppingVC()
            var animated = true
            if let value = queryParam?["animated"] as? Bool {
                animated = value
            }
            NSObject.getCurrentVC()?.ws_GaussianBlurPresent(SIWindowShoppingManager.instance.transitioningDelegate, to: vc, animated: animated)
//            let navigationController = SZHNavigationVC(rootViewController: vc)
//            navigationController.modalPresentationStyle = .custom
//            NSObject.getCurrentVC()?.navigationController?.present(navigationController, animated: animated)
        }
        
    }
}
//let addressVC = QAddressVC()
//addressVC.isAddAction = true
//addressVC.addressCount = self.viewModel.changeAddressRelay.value.availableAddresses.count + self.viewModel.changeAddressRelay.value.unavailableAddresses.count
//addressVC.result = { [weak self] _ in
//    self?.viewModel.fetchChangeAddress()
//}
