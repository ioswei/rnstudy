//
//  ActivityNumberAlertView.swift
//  SISYPHE
//
//  Created by awl on 2022/12/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  活动次数view


import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import SnapKit
import Then

class ActivityNumberAlertView: UIView {

    static let contentWidth: CGFloat = QWidthScreen - 104

    private lazy var contentView = UIView().then { (view) in
        view.backgroundColor = .white
        view.cornerRadius = 12
        view.addSubview(self.titleView)
    }

    private lazy var titleView = UILabel().then { (label) in
        label.font = .xRegular(16)
        label.textColor = .x333333
        label.textAlignment = .center
        label.numberOfLines = 2
        label.text = "活动可参与次数不足，是否继续下单？"
    }

    private lazy var actionView = UIView().then { (view) in
        let horizontal = UIView()
        horizontal.backgroundColor = kLineColor
        view.addSubview(horizontal)
        horizontal.snp.makeConstraints { (maker) in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(kLineWith)
        }
        let vertical = UIView()
        vertical.backgroundColor = kLineColor
        view.addSubview(vertical)
        vertical.snp.makeConstraints { (maker) in
            maker.centerX.equalToSuperview()
            maker.width.equalTo(kLineWith)
            maker.top.bottom.equalToSuperview()
        }
        view.addSubview(self.cancelButton)
        self.cancelButton.snp.makeConstraints { (maker) in
            maker.leading.bottom.equalToSuperview()
            maker.top.equalTo(horizontal.snp.bottom)
            maker.right.equalTo(vertical.snp.left)
        }
        view.addSubview(self.confirmButton)
        self.confirmButton.snp.makeConstraints { (maker) in
            maker.left.equalTo(vertical.snp.right)
            maker.top.equalTo(horizontal.snp.bottom)
            maker.trailing.bottom.equalToSuperview()
        }
    }

    private lazy var cancelButton = UIButton().then { (button) in
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.xBlack(0.4), for: .normal)
        button.setTitle("取消", for: .normal)
        button.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
    }

    private lazy var confirmButton = UIButton().then { (button) in
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(UIColor(hex: 0x1B8649), for: .normal)
        button.setTitle("继续下单", for: .normal)
        button.addTarget(self, action: #selector(confirm), for: .touchUpInside)
    }

    private var confirmClosure: (() -> Void)?

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismiss))
        tapGestureRecognizer.delegate = self
        self.addGestureRecognizer(tapGestureRecognizer)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = .clear

        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { (maker) in
            maker.leading.equalToSuperview().offset(52.fit)
            maker.trailing.equalToSuperview().offset(-52.fit)
            maker.centerY.equalToSuperview()
            maker.height.equalTo(259)
        }

        self.contentView.addSubview(self.titleView)
        self.titleView.snp.makeConstraints { (maker) in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalTo(kMargin)
        }

        self.contentView.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { (maker) in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalTo(self.titleView.snp.bottom).offset(20)
            maker.height.equalTo(110)
        }

        self.contentView.addSubview(self.actionView)
        self.actionView.snp.makeConstraints { (maker) in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(45)
        }
    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
            self.contentView.alpha = 0
            self.backgroundColor = .clear
        } completion: { (_) in
            self.removeFromSuperview()
        }
    }

    @objc func confirm() {
        self.dismiss()
        self.confirmClosure?()
    }
    var modelList = [GoodsCheckModel]() {
        didSet {
            self.tableView.reloadData()
        }
    }
    
    func show(modelList: [GoodsCheckModel], confirm: (() -> Void)? = nil) {
        guard let currentWindow = UIWindow.key else { return }
        self.confirmClosure = confirm
        currentWindow.addSubview(self)
        self.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }

        self.contentView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.2,
                       delay: 0,
                       usingSpringWithDamping: 0.5,
                       initialSpringVelocity: 10,
                       options: .curveEaseOut) {
            self.backgroundColor = UIColor(white: 0, alpha: 0.3)
            self.contentView.transform = .identity
        }
        self.modelList = modelList
    }
    
    lazy var tableView = UITableView(frame: .zero, style: .plain).then { (tableView) in
        tableView.separatorStyle = .none
        tableView.dataSource = self
        tableView.delegate = self
        tableView.register(cellWithClass: ActivityNumberCell.self)
        tableView.contentInset = UIEdgeInsets(top: 16, left: 0, bottom: 4, right: 0)
        tableView.backgroundColor = UIColor.xFAFAFA
        tableView.cornerRadius = 4.0

    }
    
    override func layoutSubviews() {
        super.layoutSubviews()
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
            // 16 + 4
            let height = self.tableView.contentSize.height + 20
            if height >= 110 {
                self.tableView.snp.updateConstraints { maker in
                    maker.height.equalTo(110)
                }
                self.tableView.isScrollEnabled = true
            } else {
                self.tableView.snp.updateConstraints { maker in
                    maker.height.equalTo(height)
                }
                self.tableView.isScrollEnabled = false
            }
            
        }
    }

}

extension ActivityNumberAlertView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.modelList.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ActivityNumberCell.self)
        cell.model = self.modelList[indexPath.row]
        return cell
    }

}

extension ActivityNumberAlertView: UIGestureRecognizerDelegate {
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        let point = gestureRecognizer.location(in: self)
        return !self.contentView.frame.contains(point)
    }
}

class ActivityNumberCell: UITableViewCell {

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }
    
    var model = GoodsCheckModel() {
        didSet {
            contentLabel.text = "“\(model.visibleName)”，还可参与\(model.userCanJoinAmount)次"
        }
    }
    
    func viewLayout() {
        self.backgroundColor = UIColor.clear
        self.selectionStyle = .none
        self.contentView.addSubview(contentLabel)
        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalToSuperview()
            make.right.equalTo(-12)
            make.bottom.equalTo(-12)
        }

    }
    
    lazy var contentLabel = UILabel().then { label in
        label.textColor = UIColor.x7A7A7A
        label.numberOfLines = 0
        label.font = .xRegular(14)
        label.text = "“每满50减8”，还可参与1次"
    }
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
