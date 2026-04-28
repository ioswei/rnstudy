//
//  QCommentMoreView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/9/17.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.FunctionParam
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import typealias SiSYPHEBase.Function
import UIKit

class QCommentMoreView: QModalView {
    static let sharedInstance = QCommentMoreView()
    let viewModel = QSaleAfterVModel()
    var resultBlock: FunctionParam?
    /// popupType参数和contentsMoreTypes，二选一
    var popupType: CommentsMorePopupType = .commentsMoreGuest {
        didSet {
           self.contents = QCommtentMoreModel.getMoreModels(popupType: popupType)
        }
    }
    /// contentsMoreTypes参数和popupType，二选一
    var contentsMoreTypes: [CommentsMoreType]? {
        didSet {
            if contentsMoreTypes == nil {
                return
            }
            var tempContentsMoreTypes = [QCommtentMoreModel]()
            for type in contentsMoreTypes! {
                switch type {
                case .commentsMoreNotShare:
                    let commtentShareModel =  QCommtentMoreModel()
                    commtentShareModel.type = .commentsMoreNotShare
                    commtentShareModel.title = "内容审核中，暂时无法分享"
                    tempContentsMoreTypes.append(commtentShareModel)
                case .commentsMoreShare:
                    let commtentShareModel =  QCommtentMoreModel()
                    commtentShareModel.type = .commentsMoreShare
                    commtentShareModel.title = "分享"
                    tempContentsMoreTypes.append(commtentShareModel)
                case .commentsMoreCopy:
                    let commtentCopyModel =  QCommtentMoreModel()
                    commtentCopyModel.type = .commentsMoreCopy
                    commtentCopyModel.title = "复制"
                    tempContentsMoreTypes.append(commtentCopyModel)

                case.commentsMoreReport:
                    let commtentReportModel =  QCommtentMoreModel()
                    commtentReportModel.type = .commentsMoreReport
                    commtentReportModel.title = "举报"
                    tempContentsMoreTypes.append(commtentReportModel)
                case.commentsMoreDelete:
                    let commtentDeleteModel =  QCommtentMoreModel()
                    commtentDeleteModel.type = .commentsMoreDelete
                    commtentDeleteModel.title = "删除"
                    tempContentsMoreTypes.append(commtentDeleteModel)
                }
            }
            self.contents = tempContentsMoreTypes
        }
    }
    private var contents: [QCommtentMoreModel]? {
        didSet {
            if contents?.count ?? 0 == 2 {
                self.backViewHeight = 109+QHeightBottom+(QHeightStatus > 20 ? 10 : 20)
            } else if contents?.count ?? 0 == 1 {
                self.backViewHeight = 57+QHeightBottom+(QHeightStatus > 20 ? 10 : 20)
            } else {
                self.backViewHeight = 161+QHeightBottom+((QHeightStatus > 20 ? 10 : 20))
            }
            customTableView.snp.remakeConstraints { (make) in
                make.top.equalTo(9)
                make.left.right.equalToSuperview()
                make.bottom.equalTo((QHeightStatus > 20 ? -(QHeightBottom+10) : -10)).priority(.high)
            }
            self.customTableView.reloadData()
        }
    }
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contents = QCommtentMoreModel.getMoreModels(popupType: popupType)
    }

    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backViewHeight = 539
        self.titleLabel.isHidden = false
        self.lineView.isHidden = true
        self.titleLabel.text = ""
        backView.addSubview(customTableView)
        self.backViewHeight = 195-34+QHeightBottom
        customTableView.snp.makeConstraints { (make) in
            make.top.equalTo(9)
            make.left.right.equalToSuperview()
            make.bottom.equalTo(QHeightStatus > 20 ? -(QHeightBottom+10) : -10)
        }
    }
    // MARK: - getter
    lazy var customTableView: UITableView = {
        let view = UITableView(frame: .zero, style: .plain)
        view.register(cellWithClass: QCommtentMoreCell.self)
        view.si.tableViewDefault()
        view.separatorStyle = .none
        view.bounces = false
        view.backgroundColor = .clear
        view.dataSource = self
        view.delegate = self
        view.isScrollEnabled = false

        return view
    }()
}

extension QCommentMoreView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.contents?.count ?? 0
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: QCommtentMoreCell.self)
        let model = self.contents?[indexPath.row]
        cell.titleLabel.text = model?.title
        cell.iconImageView.image = model?.iconImage
        return cell
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return 52
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if let model = self.contents?[indexPath.row] {
            if model.type == .commentsMoreReport {
                self.dismiss()
                QReportView.sharedInstance.show()
                QReportView.sharedInstance.resultBlock = { [weak self] typeModel in
                    guard let self = self else { return }
                    if self.resultBlock != nil {
                        self.resultBlock!(typeModel)
                        self.dismiss()
                    }
                }
            } else {
                if self.resultBlock != nil {
                    self.resultBlock!(model)
                    self.dismiss()
                }
            }
        }
    }
}
