//
//  SISnakeCalendarPlayVC.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/12/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit
import SiSYPHEUrlRoutes
import SiSYPHEUIKit

class SISnakeCalendarPlayVC: SBaseViewController {
    
    /// 是否需要获取签到
    var isGetSign = true
    
    var viewModel = CalendarPlayViewModel()
    
    /// 请求数据
    lazy var viewListModel = CherishCalendarViewModel()
    /// 数据
    var dataDic: [String: [NCCClaimRecordModel]] = [:]
    
    var headerModel = CalendarFindHeadModel()
    
    var continuModel = CalendarLightModel()
    
    var totalModel = CalendarTotalModel()
    
    /// 签到成功动画
    var signAlert: SISnakeSignSucessAlert = SISnakeSignSucessAlert()
    
    static let headerHeight: CGFloat = QWidthScreen * 0.80
    
    lazy var imageView:UIImageView = {
        let imageView = UIImageView()
        imageView.contentMode = .scaleAspectFill
        return imageView
    }()
    
    lazy var fakeNavView = CalendarPlayNavView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: CalendarPlayNavView.height)).then { view in
        
        view.backBlock = { [weak self] in
            guard let self = self else { return }
            self.navigationController?.popViewController(animated: true)
        }
        view.rightActionBlock = { [weak self] in
            guard let self = self else { return }
            let model = self.headerModel
            model.linkType.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipType: model.subSkipType, pageName: "签到")
            
        }
    }
    
    lazy var customTableView: UITableView = {
        let tableView = UITableView()
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.si.tableViewDefault(true)
        tableView.backgroundColor = .clear
        tableView.showsVerticalScrollIndicator = false
        tableView.register(cellWithClass: UITableViewCell.self)
        tableView.register(cellWithClass: CalendarContinuousCell.self)
        tableView.register(cellWithClass: SISnakeCalendarTotalCell.self)
        tableView.register(cellWithClass: SnakeClaimRecordTableViewCell.self)
        tableView.register(headerFooterViewClassWith: SnakelaimRecordSectionHeader.self)
        tableView.register(headerFooterViewClassWith: NCCClaimRecordHeader.self)
        tableView.estimatedRowHeight = 135
        tableView.accessibilityValue = kContentListValue
        tableView.empty_verticalOffset = -12
        tableView.backgroundColor = .clear
        tableView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: QHeightBottom, right: 0)
        tableView.contentInsetAdjustmentBehavior = .never
        return tableView
    }()
    
    /// 分享model
    lazy var shareModel: ShareModel = ShareModel()
    private lazy var shareKit = ImageViewShareKit().then { kit in
        kit.shareViewStyle = .readPlanLinkShareChannel
    }
    
    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
    }
    
    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        customTableView.insertSubview(imageView, at: 0)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.view.backgroundColor = UIColor.color_background_gray_1
        self.viewLayout()
        self.adddConstraints()
        self.bind()
        
        customTableView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            viewListModel.fetchCalendarClaimRecordsList(refrsh: false)
        }
        
    }
    
    func viewLayout()  {
        self.title = ""
        self.customNavBarView.isHidden = true
    }
    
    @MainActor
    func adddConstraints()  {
        view.addSubview(customTableView)
        self.view.addSubview(self.customNavBarView)
        view.addSubview(fakeNavView)
        view.backgroundColor = UIColor.adapterColor("#FAFAFA")
        
        fakeNavView.snp.makeConstraints { (make) in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(IndexThemeListNavView.height)
        }
        
        customTableView.snp.makeConstraints { (make) in
            make.bottom.left.right.equalToSuperview()
            make.top.equalToSuperview()
        }
        
        customTableView.insertSubview(imageView, at: 0)
        
        imageView.snp.makeConstraints { (make) in
            make.top.left.equalToSuperview()
            make.width.equalTo(QWidthScreen)
            make.height.equalTo(CalendarPlayVC.headerHeight)
        }
    }
    
    func fetchNet() {
        viewListModel.fetchCalendarClaimRecordsList(refrsh: true)
        viewModel.findContinuousLighting()
        viewModel.findTotalLighting()
    }
    
    
    func bind() {
        
        //签到
        viewModel.findDragonRealy.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            
            if model.litUp {
                self.signAlert.show()
                self.fetchNet()
            }
            
        }).disposed(by: rx.disposeBag)
        if isGetSign {
            viewModel.litUpDragon()
        }
        
        self.viewModel.findHeadRealy.asDriver().skip(1).drive(onNext: { [weak self](headerModel) in
            guard let self = self else { return }
            self.headerModel = headerModel
            self.imageView.si.loadImagePath(path: headerModel.topImageUrl, placeholder: R.image.store_goods_pld(), true)
            
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.continuLightRealy.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.continuModel = model
            self.customTableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.totalLightRealy.asDriver().skip(1).drive(onNext: { [weak self](model) in
            guard let self = self else { return }
            self.totalModel = model
            self.customTableView.si.reloadDataWithStyle()
            
        }).disposed(by: rx.disposeBag)
        
        viewListModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let `self` = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.customTableView.si.closeLoading()
            case .endFooterRefresh:
                self.customTableView.si.closeLoading()
            case .noMoreData:
                self.customTableView.si.closeLoading()
                self.customTableView.si.closeLoading(true)
            default:
                break
            }
            self.customTableView.si.reloadDataWithStyle()
        }).disposed(by: rx.disposeBag)
        
        /// 获取数据
        viewListModel.calendarRecords.asDriver().drive(onNext: { [weak self](articleList) in
            guard let `self` = self else { return }
            self.resertDataSource()
        }).disposed(by: rx.disposeBag)
        
        self.viewModel.findDragonHead()
        self.fetchNet()
    }
    
    func resertDataSource() {
        dataDic.removeAll()
        for entity in viewListModel.calendarRecords.value {
            let month = entity.monthStr
            if var record = dataDic[month] {
                record.append(entity)
                dataDic[month] = record
            } else {
                dataDic[month] = [entity]
            }
        }
        
    }
    
    override var preferredStatusBarStyle: UIStatusBarStyle {
        if fakeNavView.isHidden == true {
            return .lightContent
        }
        return .default
    }
    
}


extension SISnakeCalendarPlayVC: UITableViewDelegate, UITableViewDataSource {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return dataDic.keys.sorted().count + 1
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return 3
        } else {
            let sortedKeys = dataDic.keys.sorted(by:>)
            let key = sortedKeys[section - 1]
            if let value = dataDic[key] {
                return value.count
            }
            return 0
        }
    }
    
    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        tableView.insertSubview(imageView, at: 0)
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return section < 1 ? 0 : 34.sfit
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return section == 0 ? 36.sfit : 0
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        if section == 0 {
            let footer = tableView.dequeueReusableHeaderFooterView(withClass: NCCClaimRecordHeader.self)
            return footer
        }
        return nil
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if section > 0 {
            let header = tableView.dequeueReusableHeaderFooterView(withClass: SnakelaimRecordSectionHeader.self)
            let sortedKeys = dataDic.keys.sorted(by:>)
            let key = sortedKeys[section - 1]
            header.titleLabel.text = key
            return header
        } else {
            return nil
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            if indexPath.row == 0 {
                let cell = tableView.dequeueReusableCell(withClass: UITableViewCell.self)
                cell.contentView.backgroundColor = UIColor.clear
                cell.backgroundColor = UIColor.clear
                cell.selectionStyle = .none
                return cell
            } else if indexPath.row == 1 {
                let cell = tableView.dequeueReusableCell(withClass: CalendarContinuousCell.self)
                cell.model = continuModel
                cell.closeBlock = {[weak self] in
                    guard let self = self else { return }
                    self.viewListModel.fetchCalendarClaimRecordsList(refrsh: true)
                    self.customTableView.si.reloadDataWithStyle()
                }
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: SISnakeCalendarTotalCell.self)
                cell.model = totalModel
                cell.refreshBlock = { [weak self] in
                    guard let self = self else { return }
                    self.viewListModel.fetchCalendarClaimRecordsList(refrsh: true)
                    self.customTableView.si.reloadDataWithStyle()
                }
                return cell
            }
            
        } else {
            let cell = tableView.dequeueReusableCell(withClass: SnakeClaimRecordTableViewCell.self)
            let sortedKeys = dataDic.keys.sorted(by:>)
            let key = sortedKeys[indexPath.section - 1]
            if let value = dataDic[key] {
                cell.updateBottom(last: indexPath.section == sortedKeys.count && indexPath.row == (value.count - 1))
                cell.updateDataModel(model: value[indexPath.row])
            }
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.section == 0  {
            if indexPath.row == 0 {
                return CalendarPlayVC.headerHeight * 0.87
            } else if indexPath.row == 1 {
                
                if continuModel.unSucessClose == true || continuModel.id.count == 0 {
                    return 0.0
                } else {
                    return CalendarContinuousCell.cellHeight(model: continuModel)
                }
                
            } else {
                if totalModel.id.count == 0 {
                    return 0.0
                } else {
                    return SISnakeCalendarTotalCell.cellHeight()
                }
                
            }
            
        } else {
            return 60.sfit
        }
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section > 0 {
            let sortedKeys = dataDic.keys.sorted(by:>)
            let key = sortedKeys[indexPath.section - 1]
            if let value = dataDic[key] {
                let model = value[indexPath.row]
                if model.receiveType == "1" {
                    ///积分明细
                    routeToURL(SiSYPHEURLPathMap.routeMyIntergralDetailVC.rawValue)
                } else if model.receiveType == "2" {
                    ///优惠券列表
                    routeToURL(SiSYPHEURLPathMap.routeUserCouponList.rawValue)
                } else {
                    QNewLinkType(rawValue: model.linkType)?.linkJump(name: model.skipName, skipValue: model.skipValue, subSkipValue: model.subSkipValue , subSkipType: model.subSkipType, pageName: "福利领取记录")
                }
            }
        } else {
            tableView.deselectRow(at: indexPath, animated: true)
        }
        
        
    }
    
}

extension SISnakeCalendarPlayVC: UIScrollViewDelegate {
    
    func scrollViewDidScroll(_ scrollView: UIScrollView) {
        
        
        let offsetY = scrollView.contentOffset.y
        let sectionHeaderY = NavBarHeight - customNavBarView.leftButton.bottom + 14
        
        // 定义起始颜色和结束颜色
        let startColor = UIColor.white
        let endColor = UIColor.black
        // 计算偏移比例，使颜色在偏移时进行渐变
        let colorPercentage = min(max(offsetY / sectionHeaderY, 0), 1)
        // 使用线性插值计算渐变色
        let interpolatedColor = UIColor.interpolateColor(fromColor: startColor, toColor: endColor, progress: colorPercentage)
        
        fakeNavView.backgroundColor = UIColor.adapterColor("#FFFFFF", offsetY/sectionHeaderY)
        fakeNavView.rightButton.setTitleColor(interpolatedColor, for: .normal)
        fakeNavView.leftButton.setImage(R.image.global_back()?.si.imageWithTintColor(color: interpolatedColor), for: .normal)
        
        if scrollView.contentOffset.y <= 0 {
            scrollView.contentOffset.y = 0
        }
        
    }
}
