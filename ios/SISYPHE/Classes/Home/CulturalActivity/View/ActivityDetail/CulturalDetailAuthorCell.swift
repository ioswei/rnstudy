//
//  CulturalDetailAuthorCell.swift
//  SISYPHE
//
//  Created by Link on 2021/9/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QWidthScreen
import enum SiSYPHEBase.VerticalAlignment
import struct SiSYPHEUIKit.SpacingMacro
import UIKit

class CulturalDetailAuthorCell: UITableViewCell, AuthorDetailViewCellDelegate {
    var refreshCellBlock: Function?

    var cultrualDetailModal: CulturalActivityDetailModel? {
        didSet {
            if let model = cultrualDetailModal {
                authorHeadArray = model.sortList()
                self.tableView.reloadData()
                self.tableView.layoutIfNeeded()
                self.tableView.snp.updateConstraints { make in
                    make.height.greaterThanOrEqualTo(self.tableViewEstimatedHeight).priority(.medium)
                }
                self.groupView.layoutIfNeeded()
                DispatchQueue.main.async {
                    self.tableView.snp.updateConstraints { make in
                        make.height.greaterThanOrEqualTo(self.tableViewEstimatedHeight).priority(.medium)
                    }
                    self.groupView.layoutIfNeeded()
                }

            } else {
                authorHeadArray.removeAll()
                foldStates.removeAll()
            }
        }
    }

    var authorHeadArray: [ActivityAuthorModel] = []

    var foldStates: [String: Bool] = [:]

    lazy var tableView: UITableView = {
        let tableView = UITableView(frame: .zero, style: .plain)
        tableView.delegate = self
        tableView.dataSource = self
        tableView.register(cellWithClass: AuthorDetailViewCell.self)
        tableView.isScrollEnabled = false
        tableView.separatorStyle = .none
        return tableView
    }()

    lazy var authorTitleLabel: UILabel = {
        let label = UILabel()
        label.text = "活动嘉宾"
        label.font = .sBold16
        label.textColor = .x333333
        return label
    }()

    var authorCountLabel: UILabel = {
        let label = UILabel()
        label.font = .xSemibold(12)
        label.textColor = .x333333
        return label
    }()

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        viewLayout()
    }

    /// 点击作者跳转
    var clickAuthorBlock: FunctionParam?

    let groupView = UIView()

    func viewLayout() {
        backgroundColor = .color_background_gray_1
        groupView.backgroundColor = .white
        groupView.layer.cornerRadius = 4
        groupView.clipsToBounds = true

        contentView.addSubview(groupView)
        groupView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }

        groupView.addSubview(authorTitleLabel)

        authorTitleLabel.snp.makeConstraints { make in
            make.top.equalTo(SpacingMacro.spacing_s)
            make.left.equalTo(SpacingMacro.spacing_s)
            make.height.equalTo(22)
        }

        groupView.addSubview(tableView)

        tableView.snp.makeConstraints { make in
            make.top.equalTo(authorTitleLabel.snp.bottom).priority(.high)
            make.left.right.equalTo(0)
            make.height.greaterThanOrEqualTo(self.tableViewEstimatedHeight).priority(.medium)
            make.bottom.equalToSuperview().offset(-SpacingMacro.spacing_s)
        }

        bind()
    }

    func bind() {
    }

    func clickAuthor(at index: Int) {
        guard index < authorHeadArray.count else { return }
        let model = authorHeadArray[index]
        if clickAuthorBlock != nil {
            if model.type == .author { // 作者
                clickAuthorBlock!(model.authorCode)
                var authorCodeStr = model.authorCode
                if authorCodeStr.count <= 0 {
                    authorCodeStr = model.guestId
                }
                let params = ["type": "作者嘉宾", "code": authorCodeStr]
                Tracker.track(event: SysAnalyticsCulturalActivitiesEventName.xxfactivity_detail_guestgoods.rawValue, properties: params)
            }
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var tableViewEstimatedHeight: CGFloat {
        if tableView.contentSize.height > CGFloat(105 * authorHeadArray.count) {
            return tableView.contentSize.height
        }
        return max(tableView.contentSize.height, CGFloat(150 * authorHeadArray.count))
    }
}

extension CulturalDetailAuthorCell: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        authorHeadArray.count
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        UITableView.automaticDimension
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: AuthorDetailViewCell.self)
        let model = authorHeadArray[indexPath.row]
        cell.detailView.configuModel(model: model, isUnfold: model.unfold)
        cell.detailView.unfoldBlock = { [weak self] in
            guard let self = self else { return }
            model.unfold = !model.unfold
            self.tableView.reloadData()
            self.tableView.layoutIfNeeded()
            self.tableView.snp.updateConstraints { make in
                make.height.greaterThanOrEqualTo(self.tableViewEstimatedHeight).priority(.medium)
            }
            self.refreshCellBlock?()
        }
        cell.tag = indexPath.row
        cell.delegate = self
        return cell
    }
}

protocol AuthorDetailViewCellDelegate: AnyObject {
    func clickAuthor(at index: Int)
}

class AuthorDetailViewCell: UITableViewCell {
    let detailView = AuthorDetailView()

    weak var delegate: AuthorDetailViewCellDelegate?

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        contentView.addSubview(detailView)
        detailView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.left.equalToSuperview().offset(SpacingMacro.spacing_s)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_s)
            make.bottom.equalToSuperview()
        }
        detailView.headImageView.isUserInteractionEnabled = true
        detailView.headImageView.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(clickAuthorAction)))
        detailView.authorDetailButton.addTarget(self, action: #selector(clickAuthorAction), for: .touchUpInside)
    }

    @objc
    func clickAuthorAction() {
        delegate?.clickAuthor(at: self.tag)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

class AuthorDetailView: UIView {
    var unfoldBlock: Function?
    // 是否是单嘉宾
    var isSingleAuthor = false

    override init(frame: CGRect) {
        super.init(frame: frame)

        setupUI()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    var model: ActivityAuthorModel?

    var nameLabel: UILabel = {
        let label = UILabel()
        label.font = .sBold16
        label.textColor = .x333333
        return label
    }()

    lazy var contentLabel = UILabel().then {
        $0.textColor = .color_text_icon_black_2
        $0.font = .sRegular14
        $0.numberOfLines = 3
    }

    var closeContentButton: UIButton = {
        let button = UIButton()
        button.setTitle("收起", for: .normal)
        button.setTitleColor(.color_text_icon_black_1, for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.contentHorizontalAlignment = .right
        return button
    }()

    var lookAuthorButton: UIButton = {
        let button = UIButton()
        button.isUserInteractionEnabled = false
        button.setTitle("查看作者", for: .normal)
        button.setTitleColor(.xD7A462, for: .normal)
        button.setImage(R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: .xD7A462), for: .normal)
        button.titleLabel?.font = .sBold14
        button.contentVerticalAlignment = .center
        button.contentHorizontalAlignment = .right
        button.semanticContentAttribute = .forceRightToLeft
        return button
    }()

    var authorDetailButton: UIButton = {
        let button = UIButton()
        button.setTitle("查看作者", for: .normal)
        button.setTitleColor(.color_text_icon_black_1, for: .normal)
        button.setImage(R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: .color_text_icon_black_1), for: .normal)
        button.titleLabel?.font = .sBold14
        button.semanticContentAttribute = .forceRightToLeft
        return button
    }()

    // 头像
    lazy var headImageView = UIImageView().then { imageView in
        imageView.isUserInteractionEnabled = true
        imageView.cornerRadius = 24
    }

    class GradientContentView: UIView {
        override class var layerClass: AnyClass {
            CAGradientLayer.self
        }

        override init(frame: CGRect) {
            super.init(frame: frame)
            if let layer = self.layer as? CAGradientLayer {
                layer.colors = [
                    UIColor(red: 0.969, green: 0.969, blue: 0.969, alpha: 0.1).cgColor,
                    UIColor(red: 0.969, green: 0.969, blue: 0.969, alpha: 1).cgColor,
                ]
                layer.locations = [0, 1]
                layer.startPoint = CGPoint(x: 0.25, y: 0.5)
                layer.endPoint = CGPoint(x: 0.75, y: 0.5)
            }
        }

        required init?(coder: NSCoder) {
            fatalError("init(coder:) has not been implemented")
        }
    }

    func setupUI() {
        let gradientBackgroundView = GradientContentView()
        gradientBackgroundView.backgroundColor = .color_background_gray_1
        gradientBackgroundView.si.viewRadius(4)

        addSubview(gradientBackgroundView)

        gradientBackgroundView.addSubviews([authorDetailButton, contentLabel, closeContentButton])

        gradientBackgroundView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(16)
            make.height.greaterThanOrEqualTo(122)
            make.left.right.bottom.equalToSuperview()
        }

        addSubview(headImageView)

        headImageView.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalTo(16)
            make.width.height.equalTo(48)
        }

        authorDetailButton.snp.makeConstraints { make in
            make.left.equalTo(headImageView.snp.right).offset(8)
            make.top.equalToSuperview().offset(6)
        }

        contentLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.bottom.lessThanOrEqualToSuperview().offset(-16)
            make.top.equalTo(headImageView.snp.bottom).offset(8)
        }

        closeContentButton.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.bottom.equalTo(-4)
        }

        closeContentButton.rx.tap().throttle(RxTimeInterval.milliseconds(1000), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.detailLocationLabelAction()
        }).disposed(by: self.rx.disposeBag)
    }

    func configuModel(model: ActivityAuthorModel?, isUnfold: Bool) {
        guard let model = model else { return }
        self.model = model

        if model.type == .guest {
            authorDetailButton.setTitle(model.guestName, for: .normal)
            lookAuthorButton.imageView?.isHidden = true
            authorDetailButton.imageView?.isHidden = true
        } else {
            authorDetailButton.setTitle(model.authorDisplayText, for: .normal)
            lookAuthorButton.imageView?.isHidden = false
            authorDetailButton.imageView?.isHidden = false
        }

        var contentStr = model.description
        if isUnfold {
            contentStr += "\n"
        }
        let attr = NSMutableAttributedString(string: "\(contentStr)")
        let p = NSMutableParagraphStyle()
        p.lineSpacing = (20 - UIFont.xRegular(14).lineHeight)
        attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, attr.length))
        attr.addAttribute(.font, value: UIFont.xRegular(14), range: NSMakeRange(0, attr.length))
        attr.addAttribute(.kern, value: 0.3, range: NSMakeRange(0, attr.length))
        contentLabel.attributedText = attr
        contentLabel.viewWithTag(1000)?.removeFromSuperview()
        if !isUnfold {
            self.contentLabel.numberOfLines = isSingleAuthor ? 5 : 3
            self.closeContentButton.isHidden = true
            contentLabel.showTruncatedText(text: "... 展开", font: .xMedium(14), textColor: .color_text_icon_black_1, target: self, action: #selector(openContentLabelAction), contentWidth: QWidthScreen - 32 * 2)
        } else {
            self.contentLabel.numberOfLines = 0
            self.closeContentButton.isHidden = false
            if let lines = contentLabel.attributedText?.si.lines(QWidthScreen - 32 * 2) {
                if lines.count <= 3 {
                    self.closeContentButton.isHidden = true
                }
            }
        }

        headImageView.si.loadImagePath(path: model.imgUrl, placeholder: R.image.activity_head_placeholder())
    }

    @objc
    func openContentLabelAction() {
        if self.unfoldBlock != nil {
            self.unfoldBlock!()
        }
    }

    @objc
    func detailLocationLabelAction() {
        if self.unfoldBlock != nil {
            self.unfoldBlock!()
        }
    }

    var isOnlyDetailStyle = false
    /// 设置样式
    func configStyle(isOnlyDetailStyle: Bool) {
        self.isOnlyDetailStyle = isOnlyDetailStyle

        self.authorDetailButton.isHidden = !isOnlyDetailStyle
        self.headImageView.isHidden = !isOnlyDetailStyle
        self.lookAuthorButton.isHidden = isOnlyDetailStyle

        if isOnlyDetailStyle {
            self.contentLabel.snp.remakeConstraints { make in
                make.left.equalTo(16)
                make.right.bottom.equalTo(-16)
                make.top.equalTo(authorDetailButton.snp.bottom).offset(12)
            }
        } else {
            self.contentLabel.snp.remakeConstraints { make in
                make.left.equalTo(16)
                make.right.bottom.equalTo(-16)
                make.top.equalTo(nameLabel.snp.bottom).offset(12)
            }
        }
    }
}
