//
//  AuthorViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/9/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class SiSYPHEBase.BaseViewModel
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import UIKit

import Kingfisher

enum AuthorDetailLayoutType {
    case honor, goods, article
}

class AuthorDetailViewModel: BaseViewModel {
    ///分组单个组数量
    var itemNum: Int = 0
    var sectionHeight: CGFloat = 0.01
    var type: AuthorDetailLayoutType = .honor
    var additionalTitle: String?
    ///荣誉成绩获奖记录
    fileprivate let honorRowHight: CGFloat = 82
    var honorMinRowHight: CGFloat = 82
    var honorMaxRowHight: CGFloat = 82

    ///别名
    fileprivate let aliasRowHight: CGFloat = 25.0 + 20.0
    var aliasMinRowHight: CGFloat = 25.0 + 20.0
    var aliasMaxRowHight: CGFloat = 25.0 + 20.0
    var honorisExpand: Bool = false
    var introductionSortId: Int = 0
}

class AuthorViewModel: QViewModel {
    var authorModel: AuthorModel? {
        didSet {
            if let authorModel = self.authorModel {
                self.shareModel = authorModel.getShareModel()

                UIImageView().kf.setImage(with: URL(string: authorModel.imgUrl ?? ""), placeholder: R.image.author_coverImage(), options: nil) { result in
                        var image = R.image.author_coverImage()
                        switch result {
                        case .success(let imageResult):
                            image = imageResult.image
                        default:
                            break
                        }
                        self.shareModel?.thumbImage = image?.compressed(quality: 0.02)
                }
            }
        }
    }
    ///分享信息
    var shareModel: ShareModel?
    ///基础简介是否可以展开
    var basicIsExpand: Bool = false
    ///扩展信息（商品,文章）
    var extensionViewModels: [AuthorDetailViewModel] = [AuthorDetailViewModel]()
    ///基本信息
    var basicViewModels: [AuthorDetailViewModel] = [AuthorDetailViewModel]()
    ///商品数据(商品列表)
    let dataGoodsListVariable = BehaviorRelay<AuthorGoodsListData>(value: AuthorGoodsListData())
    ///商品数据(作者详情)
    let dataAuthorGoodsListVariable = BehaviorRelay<AuthorGoodsListData>(value: AuthorGoodsListData())
    ///文章数据
    let dataArticleListVariable = BehaviorRelay<SeachArticleData>(value: SeachArticleData())
    var currentArticleListPageNum: Int = 1
    var fetchAuthorInfoFailure: Bool = false
    ///评论数量
    var commentNum: Int = 0
    private var group: DispatchGroup?

    /// 获取作者详情数据
    /// - Parameters:
    ///   - authorCode: authorCode
    ///   - refreshBlock: refreshBlock
    func loadAuthorInfo(authorCode: String, refreshBlock: Function?) {
        if self.group != nil {
            self.group = nil
        }
        self.group = DispatchGroup()
        self.fetchBasicInfo(authorCode: authorCode)
        self.fetchAuthorCommentNumber(authorCode: authorCode)
        self.fetchByGoodsAuthor(authorCode: authorCode, isGoodsPageView: false)
        self.fetchAuthorByArticle(authorCode: authorCode)
        self.group?.notify(queue: DispatchQueue.main, execute: {
            if let authorModel = self.authorModel {
                authorModel.commentNum = self.commentNum
                self.conversionBasicViewModel(model: authorModel)
                self.conversionExtensionViewModel(model: authorModel)
            }
            refreshBlock?()
        })
    }
    /// 获取作者基本信息
    /// - Parameter authorCode: authorCode
    func fetchBasicInfo(authorCode: String) {
        let parameters: [String: Any] = ["authorCode": authorCode]
        let taget: QApiTarget =  AuthorApi.queryAuthorByCode(parameters: parameters).mapi
        self.group?.enter()
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempAuthorModel = model.transform(type: AuthorModel.self) {
                    self.authorModel = tempAuthorModel
                }
            }
            self.fetchAuthorInfoFailure = !(model.code == .success)
            self.group?.leave()
        }
    }


    /// 获取作者评论数量
    /// - Parameters:
    ///   - authorCode: authorCode
    ///   - refresh: 是否需要刷新
    func fetchAuthorCommentNumber(authorCode: String, refresh: Bool = false, refreshBlock: Function? = nil) {
        if !refresh {
            self.group?.enter()
        }
        QNetworking.request(QCommentApi.getAppMainCommentCount(params: ["refId": authorCode, "refType": "6"], isVerificationRule: false).mapi) { (model) in
            if model.code == .success {
                if let count = model.data as? Int {
                    self.commentNum = count
                    if refresh {
                        self.authorModel?.commentNum = self.commentNum
                        refreshBlock?()
                    }
                }
            }
            if !refresh {
                self.group?.leave()
            }
        }
    }

    /// 获取作者商品信息(作者详情)
    /// - Parameters:
    ///   - authorCode: authorCode
    ///   - firstPage: firstPage
    ///   - isGoodsPageView: true 商品列表， false 作者详情
    func fetchByGoodsAuthor(authorCode: String,
                            firstPage: Bool = true,
                            sortType: SortType = .normal,
                            isGoodsPageView: Bool = true) {
        let pageNum = firstPage ? 1 : self.dataGoodsListVariable.value.pageNum + 1
        let pageSize = 10
        var parameters: [String: Any] = ["authorCode": authorCode,
                                         "pageNum": pageNum,
                                         "pageSize": pageSize]
        switch sortType {
        case .priceAsc:
            // 价格升序
            parameters.updateValue(2, forKey: "sort")
        case .priceDesc:
            // 价格降序
            parameters.updateValue(3, forKey: "sort")
        case .volume:
            //销量
            parameters.updateValue(4, forKey: "sort")
        default:
            //默认
            parameters.updateValue(1, forKey: "sort")
        }
        !isGoodsPageView ? self.group?.enter() : nil
        let taget: QApiTarget =  AuthorApi.getGoodsListByAuthor(parameters: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: AuthorGoodsListData.self) {

                    if !firstPage {
                        let data = self.dataAuthorGoodsListVariable.value
                        if let responseList = tempModel.list, data.list != nil {
                            data.list = data.list! + responseList
                        }
                        data.pageNum = tempModel.pageNum
                        self.dataAuthorGoodsListVariable.accept(data)
                    } else {
                        self.dataAuthorGoodsListVariable.accept(tempModel)
                    }
                    if !isGoodsPageView {
                        self.group?.leave()
                    } else {
                        if firstPage {
                            self.refreshStatus.accept(.endHeaderRefresh)
                        }
                        self.refreshStatus.accept(tempModel.isLastPage ? .noMoreData : .endFooterRefresh)
                    }
                }
            } else {
                if !isGoodsPageView {
                    self.group?.leave()
                } else {
                    if firstPage {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    self.refreshStatus.accept(.noMoreData)
                }
            }
        }
    }
    /// 获取作者商品信息（商品列表）
    /// - Parameters:
    ///   - authorCode: authorCode
    ///   - firstPage: firstPage
    ///   - isGoodsPageView: true 商品列表， false 作者详情
    func fetchAuthorByGoods(authorCode: String,
                            firstPage: Bool = true,
                            sortType: SortType = .normal,
                            isGoodsPageView: Bool = true) {
        let pageNum = firstPage ? 1 : self.dataGoodsListVariable.value.pageNum + 1
        let pageSize = 10
        var parameters: [String: Any] = ["authorCode": authorCode,
                                         "pageNum": pageNum,
                                         "pageSize": pageSize]
        switch sortType {
        case .priceAsc:
            // 价格升序
            parameters.updateValue(2, forKey: "sort")
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_goods_price.rawValue)
        case .priceDesc:
            // 价格降序
            parameters.updateValue(3, forKey: "sort")
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_goods_price.rawValue)
        case .volume:
            //销量
            parameters.updateValue(4, forKey: "sort")
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_goods_sales.rawValue)
        default:
            //默认
            parameters.updateValue(1, forKey: "sort")
            Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxwriter_detail_goods_default.rawValue)
        }
        let taget: QApiTarget =  AuthorApi.getGoodsSimpleListByAuthor(parameters: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: AuthorGoodsListData.self) {
                    if !firstPage {
                        let data = self.dataGoodsListVariable.value
                        if let responseList = tempModel.list, data.list != nil {
                            data.list = data.list! + responseList
                        }
                        data.pageNum = tempModel.pageNum
                        self.dataGoodsListVariable.accept(data)
                    } else {
                        self.dataGoodsListVariable.accept(tempModel)
                    }
                    if firstPage {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    }
                    self.refreshStatus.accept(tempModel.isLastPage ? .noMoreData : .endFooterRefresh)
                }
            } else {
                if firstPage {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                self.refreshStatus.accept(.noMoreData)
            }
        }
    }

    /// 获取作者相关文章信息
    /// - Parameter authorCode: 作者编码
    func fetchAuthorByArticle(authorCode: String, firstPage: Bool = true) {
        if firstPage {
            self.currentArticleListPageNum = 1
        }
        let pageNum = firstPage ? 1 : self.currentArticleListPageNum
        let pageSize = 10
        let parameters: [String: Any] = ["authorCode": authorCode,
                                         "pageNum": pageNum,
                                         "pageSize": pageSize,
                                         "sort":"1"]
        firstPage ? self.group?.enter() : nil
        let taget: QApiTarget =  AuthorApi.queryArticleByAuthorCode(parameters: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: SeachArticleData.self) {
                    if !firstPage {
                        let data = self.dataArticleListVariable.value
                        if let responseList = tempModel.list, data.list != nil {
                            data.list = data.list! + responseList
                        }
                        data.pageNum = self.currentArticleListPageNum
                        self.dataArticleListVariable.accept(data)
                    } else {
                        tempModel.pageNum = self.currentArticleListPageNum
                        self.dataArticleListVariable.accept(tempModel)
                    }
                    if firstPage {
                        self.group?.leave()
                    } else {
                        self.refreshStatus.accept(tempModel.isLastPage ? .noMoreData : .endFooterRefresh)
                    }
                }
            } else {
                if firstPage {
                    self.group?.leave()
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
            }
            self.currentArticleListPageNum += 1
        }
    }

    /// 转换作者基本信息
    /// - Parameter model: AuthorModel
    private func conversionBasicViewModel(model: AuthorModel) {
        let authorBriefRowHeight = model.authorBrief.si.stringViewHeightForComment(font: UIFont.xRegular(14), lineHeight: 22, width: QWidthScreen-32)
        self.basicIsExpand = authorBriefRowHeight > 92

        var tempBasicViewModels = [AuthorDetailViewModel]()
        //名称
        let nameViewModel = AuthorDetailViewModel()
        nameViewModel.introductionSortId = 999
        nameViewModel.model = model.authorName as AnyObject
        nameViewModel.cellIdentifier = String(describing: AuthorNameCell.self)
        tempBasicViewModels.append(nameViewModel)

        //英文名称
        let englishNameViewModel = AuthorDetailViewModel()
        englishNameViewModel.introductionSortId = 998
        englishNameViewModel.model = model.englishName as AnyObject
        englishNameViewModel.cellIdentifier = String(describing: AuthorEnglishNameCell.self)
        tempBasicViewModels.append(englishNameViewModel)

        //别名
        let aliasNameViewModel = AuthorDetailViewModel()
        aliasNameViewModel.cellIdentifier = String(describing: AuthorAliasCell.self)
        if let aliasName = model.alias, aliasName.count > 0  {
            aliasNameViewModel.introductionSortId = 4
            aliasNameViewModel.model = "别名/曾用名：\(aliasName)" as AnyObject
            let aliasRowHeight = aliasName.si.stringViewHeightForComment(font: UIFont.sRegular(12), lineHeight: 12, width: QWidthScreen-32)
            if aliasRowHeight > aliasNameViewModel.aliasRowHight - 25 {
                aliasNameViewModel.aliasMinRowHight = aliasNameViewModel.aliasRowHight
                aliasNameViewModel.aliasMaxRowHight = 40 + 25
            } else {
                aliasNameViewModel.aliasMinRowHight = max(aliasNameViewModel.aliasRowHight, aliasRowHeight + 25)
            }
        }
        tempBasicViewModels.append(aliasNameViewModel)

        //国籍
        let nationalityViewModel = AuthorDetailViewModel()
        if let nationality = model.countryRes {
            if aliasNameViewModel.introductionSortId == 4 {
                nationalityViewModel.introductionSortId = 3
            } else {
                nationalityViewModel.introductionSortId = 4
            }
            if nationality.configCountryType == .COUNTRY {
                nationalityViewModel.model = "国籍：\(nationality.configCountryName)" as AnyObject
            } else {
                nationalityViewModel.model = "朝代：\(nationality.configCountryName)" as AnyObject
            }
        }
        nationalityViewModel.cellIdentifier = String(describing: AuthorNationalityCell.self)
        tempBasicViewModels.append(nationalityViewModel)

        //生日
        let birthdayViewModel = AuthorDetailViewModel()
        if let birthday = model.birthday, birthday.count > 0 {
            if nationalityViewModel.introductionSortId == 3 {
                birthdayViewModel.introductionSortId = 2
            } else if nationalityViewModel.introductionSortId == 4 {
                birthdayViewModel.introductionSortId = 3
            } else {
                birthdayViewModel.introductionSortId = 4
            }
            if birthday.hasPrefix("公元前") {
                birthdayViewModel.model = "出生日期：\(birthday)" as AnyObject
            } else {
                let birthdays = birthday.split(separator: "-")
                if birthdays.count >= 1 {
                    var birthdayStr = "\(birthdays[0])年"
                    if birthdays.count >= 2 {
                        birthdayStr += "\(birthdays[1])月"
                    }
                    if birthdays.count >= 3 {
                        birthdayStr += "\(birthdays[2])日"
                    }
                    birthdayViewModel.model = "出生日期：\(birthdayStr)" as AnyObject
                }
            }
        }
        birthdayViewModel.cellIdentifier = String(describing: AuthorBirthdayCell.self)
        tempBasicViewModels.append(birthdayViewModel)

        //逝世日期
        let deathDateViewModel = AuthorDetailViewModel()
        if let deathDate = model.deathDate, deathDate.count > 0 {
            if birthdayViewModel.introductionSortId == 2 {
                deathDateViewModel.introductionSortId = 1
            } else if birthdayViewModel.introductionSortId == 3 {
                deathDateViewModel.introductionSortId = 2
            } else if birthdayViewModel.introductionSortId == 4 {
                deathDateViewModel.introductionSortId = 3
            } else {
                deathDateViewModel.introductionSortId = 4
            }
            if deathDate.hasPrefix("公元前") {
                deathDateViewModel.model = "逝世日期：\(deathDate)" as AnyObject
            } else {
                let deathDates = deathDate.split(separator: "-")
                if deathDates.count >= 1 {
                    var deathStr = "\(deathDates[0])年"
                    if deathDates.count >= 2 {
                        deathStr += "\(deathDates[1])月"
                    }
                    if deathDates.count >= 3 {
                        deathStr += "\(deathDates[2])日"
                    }
                    deathDateViewModel.model = "逝世日期：\(deathStr)" as AnyObject
                }
            }
        }
        deathDateViewModel.cellIdentifier = String(describing: AuthorBirthdayCell.self)
        tempBasicViewModels.append(deathDateViewModel)

        //简介
        let authorBriefViewModel = AuthorDetailViewModel()
        authorBriefViewModel.model = model.authorBrief as AnyObject
        authorBriefViewModel.cellIdentifier = String(describing: AuthorDesCell.self)
        tempBasicViewModels.append(authorBriefViewModel)

        self.basicViewModels = tempBasicViewModels.sorted(by: { leftModel, rightModel in
            return leftModel.introductionSortId > rightModel.introductionSortId
        })
    }

    /// 转换作者关联的商品，文章信息
    /// - Parameter model: AuthorModel
    private func conversionExtensionViewModel(model: AuthorModel) {
        var tempExtensionViewModels = [AuthorDetailViewModel]()
        //获奖记录
        if let honorStr = model.honor, honorStr.count > 0 {
            let honorViewModel = AuthorDetailViewModel()
            honorViewModel.sectionTitle = "获奖记录"
            honorViewModel.cellIdentifier = String(describing: AuthorHonorCell.self)
            honorViewModel.itemNum = 1
            honorViewModel.type = .honor
            honorViewModel.sectionHeight = 54
            let rowHeight = honorStr.si.stringViewHeightForComment(font: .xRegular(14), lineHeight: 22, width: QWidthScreen-32)
            if rowHeight > honorViewModel.honorRowHight - 16 {
                honorViewModel.honorisExpand = true
                honorViewModel.honorMinRowHight = honorViewModel.honorRowHight
                honorViewModel.honorMaxRowHight = rowHeight + 2 + 16
            } else {
                honorViewModel.honorMinRowHight = max(honorViewModel.honorRowHight, rowHeight + 16)
            }
            honorViewModel.model = honorStr as AnyObject
            tempExtensionViewModels.append(honorViewModel)
        }
        //商品
        if let goodsList = self.dataAuthorGoodsListVariable.value.list, goodsList.count > 0 {
            let goodsViewModel = AuthorDetailViewModel()
            if goodsList.count > 1 {
                goodsViewModel.cellIdentifier = String(describing: AuthorGoodsListsCell.self)//多个
                goodsViewModel.additionalTitle = "全部图书·\(self.dataAuthorGoodsListVariable.value.total)"
                goodsViewModel.sectionHeight = 54
                goodsViewModel.model = goodsList as AnyObject
            } else {
                goodsViewModel.cellIdentifier = String(describing: AuthorGoodsCell.self)//单个
                goodsViewModel.sectionHeight = 42
                goodsViewModel.model = goodsList.first
            }
            goodsViewModel.sectionTitle = "图书"
            goodsViewModel.itemNum = 1
            goodsViewModel.type = .goods
            tempExtensionViewModels.append(goodsViewModel)
        }
        //文章
        if let articleList = self.dataArticleListVariable.value.list, articleList.count > 0 {
            let articleViewModel = AuthorDetailViewModel()
            articleViewModel.sectionTitle = "相关文章"
            articleViewModel.cellIdentifier = String(describing: AuthorArticleCell.self)
            articleViewModel.itemNum = articleList.count
            articleViewModel.type = .article
            articleViewModel.sectionHeight = 54
            tempExtensionViewModels.append(articleViewModel)
        }
        self.extensionViewModels = tempExtensionViewModels
    }
}
