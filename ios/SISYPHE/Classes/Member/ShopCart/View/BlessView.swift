//
//  BlessView.swift
//  SISYPHE
//
//  Created by awl on 2022/7/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import func SiSYPHEBase.QSafeHeightBottom
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightZero
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import SnapKit
import IQKeyboardManagerSwift
import RxKeyboard


class BlessView: UIView {
    var comfrimBlock: Function?
    var sectionMoreBlock: Function?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.clear
        self.viewLayout()
        self.bind()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func bind() {
        RxKeyboard.instance.visibleHeight
            .drive(onNext: { [weak self] keyboardVisibleHeight in
                guard let self = self else { return }
                if keyboardVisibleHeight > 0 {
                    self.transform = CGAffineTransform(translationX: 0, y: -keyboardVisibleHeight+QSafeHeightBottom()+21+7)
                } else {
                    self.transform = .identity
                }
            }).disposed(by: rx.disposeBag)
    }
    
    func viewLayout() {
        self.addSubviews([contentImageView, topImageView, tableView, horizontalLineView, verticalLineView, sectionMoreView, editView, comfrimBgImage])
        
        horizontalLineView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.right.equalTo(6)
            make.width.equalTo(6)
            make.bottom.equalTo(7)
        }
        
        verticalLineView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(7)
            make.height.equalTo(7)
        }
        
        contentImageView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        topImageView.snp.makeConstraints { make in
            make.top.equalTo(-31)
            make.width.equalTo(253)
            make.height.equalTo(60)
            make.centerX.equalToSuperview()
        }
        
        topImageView.addSubview(topTitleLabel)
        topTitleLabel.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
        
        tableView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(topImageView.snp.bottom).offset(22)
            make.height.equalTo(0)
        }
        
        sectionMoreView.snp.makeConstraints { make in
            make.top.equalTo(tableView.snp.bottom)
            make.left.right.equalToSuperview()
            make.height.equalTo(kSectionMoreViewHeight)
        }
        
        editView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(sectionMoreView.snp.bottom)
        }
        
        comfrimBgImage.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 156, height: 50))
            make.top.equalTo(editView.snp.bottom).offset(28)
            make.centerX.equalToSuperview()
            make.bottom.equalTo(-32)
        }
        
        comfrimBgImage.addGestureRecognizer(UITapGestureRecognizer.init(target: self, action: #selector(comfrimClick)))
    }
    
    /// 确定选择
    @objc func comfrimClick() {
        self.comfrimBlock?()
    }
    
    lazy var selectIndexPath = IndexPath.init(row: 0, section: 0) {
        didSet {
            if selectIndexPath.section != 1 {
                self.editView.isEdit = false
            }
        }
    }
    
    /// 更新弹框高度
    func updateTableViewHeight() {
//        var tableHeight: CGFloat = 0
//        for item in modelArray {
//            tableHeight += (item.cellHeight+20)
//        }
//
//        if tableHeight < 160 {
//            tableHeight = 160
//        }
        
        let maxHeight = QHeightScreen - NavBarHeight - 43 - 29 - 22 - kSectionMoreViewHeight - 28 - 32 - 50 - 28 - QHeightBottom
        let tableMaxHeight = maxHeight - 139//self.editView.currentHeight
        
//        if tableHeight > tableMaxHeight {
//            tableHeight = tableMaxHeight
//        }
        
        self.tableView.snp.updateConstraints { make in
            make.height.equalTo(tableMaxHeight)
        }
        
        self.layoutIfNeeded()
    }
    
    lazy var tableView = UITableView().then { tableView in
        tableView.backgroundColor = .xFAFAFA
        tableView.backgroundColor = UIColor.clear
        tableView.separatorStyle = .none
        tableView.bounces = false
        tableView.register(cellWithClass: BlessSelectCell.self)
        tableView.register(cellWithClass: BlessTextEditCell.self)
        tableView.dataSource = self
        tableView.delegate = self
        tableView.estimatedRowHeight = BlessTextEditCell.cell_height
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        
        if #available(iOS 15.0, *) {
            tableView.sectionHeaderTopPadding = 0
        }
    }
    
    var modelArray = [BlessGreetModel]() {
        didSet {
            self.updateTableViewHeight()
        }
    }
    
    lazy var contentImageView = UIImageView().then { imageView in
        imageView.isUserInteractionEnabled = true
        imageView.backgroundColor = .adapterColor("#FAF6ED")
    }
    
    lazy var topImageView = UIImageView(image: R.image.gift_title_back())
    
    lazy var topTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold(20), title: "送上你的祝福", fontColor: .adapterColor("#82462C"))
    }
    
    lazy var horizontalLineView = UIView().then { lineView in
        lineView.backgroundColor = .adapterColor("#AC885A")
    }
    
    lazy var verticalLineView = UIView().then { lineView in
        lineView.backgroundColor = .adapterColor("#AC885A")
    }

    lazy var sectionMoreBtn = NoHighlightButton().then { btn in
        btn.setImage(R.image.ic_bless_refresh(), for: .normal)
        btn.setTitle("换一批", for: .normal)
        btn.titleLabel?.font = .xRegular(13)
        btn.setTitleColor(.x333333, for: .normal)
        
        btn.rx.tap.throttle(RxTimeInterval.milliseconds(600), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            self.sectionMoreBlock?()
        }).disposed(by: self.rx.disposeBag)
        
    }
    
    var kSectionMoreViewHeight: CGFloat = 38 + 5 + 10
    lazy var sectionMoreView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen - 16 * 2, height: kSectionMoreViewHeight)).then { view in
        view.addSubviews([sectionMoreBtn, sectionLineView])
        sectionMoreBtn.snp.makeConstraints { make in
            make.width.equalTo(200)
            make.centerX.equalToSuperview()
            make.height.equalTo(38)
            make.top.equalToSuperview()
        }
        sectionLineView.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(0.5)
            make.top.equalTo(kSectionMoreViewHeight - 10)
        }
    }
    
    /// 编辑器View
    lazy var editView = BlessTextEditView().then { view in
        view.choseSelfWriteBlock = { [weak self] in
            guard let self = self else { return }
            // 选中自己说两句
            self.selectIndexPath = IndexPath.init(row: 0, section: 1)
            self.tableView.reloadData()
        }
        
        view.updateGiftBlock = { [weak self] in
            guard let self = self else { return }
            self.updateTableViewHeight()
        }
        
        view.textView.rx.didChange.asObservable().subscribe(onNext: { (_) in
            guard view.textView.markedTextRange?.isEmpty ?? true else {
                return
            }
            var temp = view.textView.text ?? ""
            if temp.count > 40 {
                temp = temp[safe: 0..<40] ?? temp
                view.textView.text = temp
            }
            view.countLabel.text = "\(temp.count)/40"
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: view.rx.disposeBag)
    }
    /// 写好了按钮
    lazy var comfrimBgImage = UIImageView().then { imageView in
        imageView.image = R.image.gift_write_press_comfirm()
        imageView.isUserInteractionEnabled = true
        
        let titleLabel = UILabel()
        titleLabel.qk.setProperty(font: .xMedium(14), title: "写好了", fontColor: .white)
        imageView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.center.equalToSuperview()
        }
    }
    
    lazy var sectionLineView = UIView()
    
    override func layoutSubviews() {
        QTools.drawLineDashByCAShapeLayer(self.sectionLineView, 4, 3, UIColor.adapterColor("#DBC7A3"), true)
        sectionMoreBtn.si.imagePosition(at: .left, space: 4)
        sectionMoreBtn.contentEdgeInsets = UIEdgeInsets.init(top: 0, left:-15, bottom: 0, right: 0)
    }
}

extension BlessView: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return modelArray.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let model = modelArray[indexPath.row]
        let cell = tableView.dequeueReusableCell(withClass: BlessSelectCell.self)
        if self.selectIndexPath == indexPath {
            cell.cellTuple = (true, indexPath, model)
        } else {
            cell.cellTuple = (false, indexPath, model)
        }
        return cell
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return QHeightZero
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return nil
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return QHeightZero
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: false)
        if (indexPath.section == 1 && indexPath.row == 1) || self.selectIndexPath == indexPath {
            return
        }
        self.selectIndexPath = indexPath
        self.tableView.reloadData()
    }

}
