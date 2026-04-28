//
//  VirtualActiveModalDetailView.swift
//  SISYPHE
//
//  Created by 张传海 on 2023/7/11.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import let SiSYPHEBase.QHeightBottom
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen

import UIKit


enum VirtualShopCellType {
    case top,normal,bottom,one
}

class VirtualActiveModalDetailView: QModalView {
    
    /// 骨架屏
    lazy var skeletonView = VSMapLocalADSkeletonView()
    
    /// 活动信息
    var storeActivityInfo: StoreActivityInfo? {
        didSet{
            viewModel.findStoreActivityDetail(id: "\(storeActivityInfo?.id ?? 0)", glatitude: LocationManager.instance.latitude, glongitude: LocationManager.instance.longitude)
            
        }
    }
    
    let viewModel = VirtualStoreMapViewModel()
    
    lazy var tableView = UITableView(frame: .zero, style: .plain).then { (tableView) in
        tableView.si.tableViewDefault()
        tableView.backgroundColor = .white
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
        tableView.accessibilityValue = kContentListValue
        tableView.separatorStyle = .none
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        tableView.contentInset = UIEdgeInsets.init(top: 0, left: 0, bottom: 16, right: 0)
        tableView.register(cellWithClass: VirtualModalDescCell.self)
        tableView.register(cellWithClass: VirtualModalShopListCell.self)
        tableView.register(headerFooterViewClassWith: VirtaulModalSectionHeader.self)
        tableView.si.addDelegate(self)
    }
    
    lazy var nameLabel = {
        let label = UILabel()
        label.text = "初音未来活动"
        label.textColor = .black
        label.font = .xMedium(20)
        return label
    }()
    
    lazy var nameDescLabel = {
        let label = UILabel()
        label.text = "活动时间： - "
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        return label
    }()
    
    lazy var topLine = {
        let line = UIView()
        line.backgroundColor = .xE6E6E6
        return line
    }()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.3)
        self.backViewHeight = QHeightScreen * (620.0 / 812.0)
    }
    
    override func viewLayout() {
        super.viewLayout()
        
        setupHeaderView()
        
        self.backView.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.bottom.equalToSuperview().offset(-(QHeightBottom))
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(81.5)
        }
        
        backView.addSubview(skeletonView)
        backView.bringSubviewToFront(closeButton)
        skeletonView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0))
        }
        
        bind()
    }
    
    //固定头部
    func setupHeaderView() {
        closeButton.isHidden = false
        closeButton.setImage(R.image.pub_close(), for: .normal)
        closeButton.contentVerticalAlignment = .center
        closeButton.contentHorizontalAlignment = .center
        closeButton.snp.remakeConstraints { (maker) in
            maker.top.equalToSuperview().offset(16)
            maker.right.equalToSuperview().offset(-16)
            maker.size.equalTo(CGSize(width: 24, height: 24))
        }
        
        backView.addSubviews([nameLabel,nameDescLabel,topLine])
        nameLabel.snp.makeConstraints { make in
            make.left.top.equalToSuperview().offset(16)
            make.right.equalTo(closeButton.snp.left).offset(-12)
            make.height.equalTo(24)
        }
        nameDescLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(nameLabel.snp.bottom).offset(8)
        }
        
        topLine.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.top.equalToSuperview().offset(81)
            make.height.equalTo(0.5)
        }
    }
    
    func bind() {
        
        // 获取本地活动列表
        viewModel.storeActivityInfo.skip(1).subscribe(onNext: { [weak self] model in
            guard let `self` = self else { return }
            self.nameLabel.text = model.activityTitle
            self.nameDescLabel.text = "活动时间：\(model.activityStartTime) - \(model.activityEndTime)"
            UIView.animate(withDuration: 0, animations: {
                self.tableView.si.reloadDataWithStyle()
            }, completion: { _ in
                self.skeletonView.removeFromSuperview()
            })
        }).disposed(by: self.rx.disposeBag)
    }
    
}


extension VirtualActiveModalDetailView: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return section == 0 ? 1 : viewModel.storeActivityInfo.value.stationInfos.count
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if indexPath.section == 0 {
            let cell = tableView.dequeueReusableCell(withClass: VirtualModalDescCell.self)
            cell.updateDescText(text: viewModel.storeActivityInfo.value.activityIntroduce, isUnfold: viewModel.storeActivityInfo.value.inner_isUnfold)
            cell.unfoldBlock = { [weak self] in
                self?.viewModel.storeActivityInfo.value.inner_isUnfold = !(self?.viewModel.storeActivityInfo.value.inner_isUnfold ?? true)
                self?.tableView.reloadSections([0], animationStyle: .fade)
            }
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: VirtualModalShopListCell.self)
            if indexPath.row == 0 {
                if viewModel.storeActivityInfo.value.stationInfos.count == 1 {
                    cell.cellViewType = .one
                } else {
                    cell.cellViewType = .top
                }
            } else if indexPath.row == viewModel.storeActivityInfo.value.stationInfos.count-1 {
                cell.cellViewType = .bottom
            } else {
                cell.cellViewType = .normal
            }
            let dis = viewModel.storeActivityInfo.value.stationInfos[indexPath.row].displayDistance
            cell.nameLabel.text = viewModel.storeActivityInfo.value.stationInfos[indexPath.row].showName
            cell.nameDescLabel.text = indexPath.row == 0 ? "距离最近 \(dis)" : dis
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return VirtaulModalSectionHeader.height
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let headerView = tableView.dequeueReusableHeaderFooterView(withClass: VirtaulModalSectionHeader.self)
        headerView.titleLabel.text = section == 0 ? "活动介绍" : "活动门店"
        return headerView
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 1 {
            // 进店看看
            let storeModel = viewModel.storeActivityInfo.value.stationInfos[indexPath.row]
            let storeDetailVC = VSStoreVC()
            storeDetailVC.stationType = storeModel.stationType
            storeDetailVC.toolBarStyle = storeModel.mirrorType == .travelCustom ? .travelCustom : .conventional
            if storeModel.mirrorType == .winWill {
                storeDetailVC.stationType = .custom
                storeDetailVC.toolBarStyle = .concept
            }
            storeDetailVC.stationCode = storeModel.stationCode
            storeDetailVC.scrollerToActivityBanner = true
            QLink.link(storeDetailVC)
        }
    }
    
}


//MAKR： - 节头
class VirtaulModalSectionHeader: UITableViewHeaderFooterView {
    
    static let height:CGFloat = 48
    
    
    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(18)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.text = "活动介绍"
        view.font = .xMedium(16)
        view.textColor = UIColor(hex:0x2B382F)
        return view
    }()
    
}

//MARk: - 介绍
class VirtualModalDescCell: BaseCell {
    var unfoldBlock: Function?
    
    lazy var descLabel = {
        let label = UILabel()
        label.text = "初音未来的角色设定年龄为16岁、生日8月31日，身高与体重则分别是158 cm与42kg，有着苍绿色双马尾，脚穿超长过膝靴，擅长流行歌曲，摇滚乐和舞蹈。其代表色为苍绿色（#39C5BB）官方表示初音未来…"
        label.textColor = .x333333
        label.font = .xRegular(14)
        label.numberOfLines = defaultLines
        label.lineBreakMode = .byTruncatingTail
        return label
    }()
    
    lazy var closeContentButton = {
        let button = UIButton()
        button.setTitle("收起", for: .normal)
        button.setTitleColor(UIColor.adapterColor("#D7A462"), for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.contentHorizontalAlignment = .right
        return button
    }()
    
    // 默认行数
    private let defaultLines: Int = 4
    
    override func mounted() {
        backgroundColor = .white
    }
    
    override func viewLayout() {
        contentView.addSubviews([descLabel, closeContentButton])
        descLabel.snp.makeConstraints { make in
            make.top.equalTo(0)
            make.bottom.equalTo(-36)
            make.left.equalTo(16)
            make.right.equalTo(-16)
        }
        
        closeContentButton.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.bottom.equalTo(-4)
            make.width.equalTo(60)
        }
        
    }
    
    func updateDescText(text: String, isUnfold: Bool) {
        let attr = NSMutableAttributedString(string: "\(text)")
        let p = NSMutableParagraphStyle.init()
        p.lineSpacing = (20 - UIFont.xRegular(14).lineHeight)
        attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attr.length))
        attr.addAttribute(.font, value: UIFont.xRegular(14), range: NSMakeRange(0, attr.length))
        attr.addAttribute(.kern, value: 0.3, range: NSMakeRange(0, attr.length))
        descLabel.attributedText = attr
        
        self.closeContentButton.isHidden = false
        descLabel.snp.updateConstraints { make in
            make.bottom.equalTo(-36)
        }
        
        self.descLabel.numberOfLines = 0
        if let lines = descLabel.attributedText?.si.lines(QWidthScreen-16*2) {
            if lines.count <= defaultLines {
                // 不足默认的行数，隐藏收起/展开按钮
                self.closeContentButton.isHidden = true
                descLabel.snp.updateConstraints { make in
                    make.bottom.equalTo(-4)
                }
            }
        }
        
        if !isUnfold {
            descLabel.lineBreakMode = .byTruncatingTail
            self.descLabel.numberOfLines = defaultLines
            self.closeContentButton.setTitle("展开", for: .normal)
        } else {
            self.descLabel.numberOfLines = 0
            self.closeContentButton.setTitle("收起", for: .normal)
        }
        
        
    }
    
    override func bind() {
        closeContentButton.rx.tap().throttle(RxTimeInterval.milliseconds(1000), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            self?.unfoldBlock?()
        }).disposed(by: rx.disposeBag)
    }
}

//MARk: - 门店列表
class VirtualModalShopListCell: BaseCell {
    
    lazy var mainView: UIView = {
        let view = UIView()
        view.backgroundColor = .white
        return view
    }()
    
    lazy var nameLabel = {
        let label = UILabel()
        label.text = "问闻书店（西西弗总部概念店）"
        label.textColor = UIColor(hex:0x343834)!
        label.font = .xMedium(14)
        return label
    }()
    
    lazy var nameDescLabel = {
        let label = UILabel()
        label.text = "距离最近 70.4m"
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        return label
    }()
    
    lazy var scanBt: NoHighlightButton = {
        let sender = NoHighlightButton()
        sender.setTitle("进店看看", for: .normal)
        sender.setTitleColor(.x046626, for: .normal)
        sender.setImage(R.image.fb_icon_arrow()?.scaled(toWidth: 12)?.si.imageWithTintColor(color: .x046626), for: .normal)
        sender.titleLabel?.font = .xMedium(12)
        sender.isUserInteractionEnabled = false
        return sender
    }()
    
    lazy var bottomLine = {
        let line = UIView()
        line.backgroundColor = .xE6E6E6
        return line
    }()
    
    /// 阴影样式
    var cellViewType: VirtualShopCellType = .normal {
        didSet{
            bottomLine.isHidden = false
            if cellViewType == .normal {
                mainView.snp.remakeConstraints { make in
                    make.edges.equalTo(UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16))
                    make.height.equalTo(68)
                }
                clipsToBounds = true
            } else if cellViewType == .top {
                mainView.snp.remakeConstraints { make in
                    make.edges.equalTo(UIEdgeInsets(top: 8, left: 16, bottom: 0, right: 16))
                    make.height.equalTo(68)
                }
                clipsToBounds = true
            } else if cellViewType == .bottom {
                mainView.snp.remakeConstraints { make in
                    make.edges.equalTo(UIEdgeInsets(top: 0, left: 16, bottom: 8, right: 16))
                    make.height.equalTo(68)
                }
                bottomLine.isHidden = true
                clipsToBounds = false
            } else {
                mainView.snp.remakeConstraints { make in
                    make.edges.equalTo(UIEdgeInsets(top: 8, left: 16, bottom: 8, right: 16))
                    make.height.equalTo(68)
                }
                bottomLine.isHidden = true
                clipsToBounds = false
            }
        }
    }
    
    override func mounted() {
        backgroundColor = .white
    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        scanBt.si.imagePosition(at: .right, space: 2)
        if cellViewType == .top {
            mainView.layer.cornerRadius = 4.fit
            mainView.layer.maskedCorners = [.layerMaxXMinYCorner, .layerMinXMinYCorner]
        } else if cellViewType == .bottom {
            mainView.layer.cornerRadius = 4.fit
            mainView.layer.maskedCorners = [.layerMaxXMaxYCorner, .layerMinXMaxYCorner]
        } else {
            mainView.layer.cornerRadius = 0
        }
    }
    
    override func viewLayout() {
        contentView.addSubview(mainView)
        mainView.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16))
            make.height.equalTo(68)
        }
        
        mainView.addSubviews([nameLabel,nameDescLabel,scanBt,bottomLine])
        nameLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalToSuperview().offset(12)
            make.right.equalToSuperview().inset(86)
        }
        
        nameDescLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.bottom.equalToSuperview().inset(12)
        }
        
        scanBt.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.right.equalToSuperview().inset(16)
        }
        
        bottomLine.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().inset(16)
            make.bottom.equalToSuperview()
            make.height.equalTo(0.5)
        }
        
        mainView.addShadow(ofColor: .black, radius: 4, offset: CGSize(width: 0, height: 0.8), opacity: 0.15)
    }
    
    override func bind() {
        
    }
    
}
