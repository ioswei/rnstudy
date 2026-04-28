//
//  NCCalendarCommentShareView.swift
//  SISYPHE
//
//  Created by blank on 2023/12/12.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


// MARK: - 阅历评论分享 Header

class NCCalendarCommentShareHeaderView: UITableViewHeaderFooterView {
    static let height = 16.0 + 12.0 + 14

    override init(reuseIdentifier: String?) {
        super.init(reuseIdentifier: reuseIdentifier)
        contentView.backgroundColor = .white

        contentView.addSubviews([titleLbl, countLabel])

        titleLbl.snp.makeConstraints { make in
            make.top.equalTo(16)
            make.left.equalTo(16)
            make.bottom.equalTo(-12)
        }

        countLabel.snp.makeConstraints { make in
            make.centerY.equalTo(titleLbl)
            make.left.equalTo(titleLbl.snp.right).offset(4)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    lazy var titleLbl: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = UIColor.black
        titleLbl.font = .xMedium(14)
        titleLbl.text = "书友回答"
        return titleLbl
    }()

    lazy var countLabel: UILabel = {
        let titleLbl = UILabel()
        titleLbl.textColor = .adapterColor("#7A7A7A")
        titleLbl.font = .xRegular(12)
        titleLbl.text = "(999)"
        return titleLbl
    }()
}

// MARK: - 阅历评论分享--列表

class NCCalendarCommentShareTableView: UITableView, UITableViewDataSource, UITableViewDelegate {
    var commentList = [CommentListModel]()
    var commentCount = 0

    override init(frame: CGRect, style: UITableView.Style) {
        super.init(frame: frame, style: style)
        setUpUI()
    }

    public required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - setUpUI

    private func setUpUI() {
        si.tableViewDefault()
        dataSource = self
        delegate = self
        separatorStyle = .none
        backgroundColor = .white
        layer.cornerRadius = 8
        register(cellWithClass: NCCalendarCommentCell.self)
        si.registerHeaderFooterClass(NCCalendarCommentShareHeaderView.self)
    }

    func numberOfSections(in tableView: UITableView) -> Int {
        return 1
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return min(commentList.count, 10)
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: NCCalendarCommentShareHeaderView.self)
        header.countLabel.text = commentCount == 0 ? "" : "(\(commentCount))"
        return header
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let model = commentList[indexPath.row]
        let cell = tableView.dequeueReusableCell(withClass: NCCalendarCommentCell.self)
        cell.model = (model, .all)
        cell.moduleView.moreButton.isHidden = true
        cell.moduleView.likeButton.snp.remakeConstraints { make in
            make.centerY.equalTo(cell.moduleView.moreButton.snp.centerY)
            make.width.height.equalTo(16)
            make.right.equalTo(cell.moduleView.moreButton.snp.right)
        }
        return cell
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        return NCCalendarCommentHeaderView.height
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }
}

// MARK: - 阅历评论分享卡片

class NCCalendarCommentShareView: UIView {
    static let otherhHeight: CGFloat = 23 + ceil(67.fit) + 16 + ShareKitQrCodeView.height + 12
    var contentHeight: CGFloat = NCCalendarCommentShareView.otherhHeight
    var calendarModel: FocusConfigCalendarModel? {
        didSet {
            if let calendarModel = calendarModel {
                var date = Date()
                if let tempDate = calendarModel.calendarDate {
                    date = NSDate(timeIntervalSince1970: TimeInterval(tempDate / 1000)) as Date
                }
                let calendar = NSCalendar.current
                let com = calendar.dateComponents([.year, .month, .day, .weekday], from: date)
                let currentDay = com.day ?? 1
                if calendarModel.calendarType == .norm {
                    backgroundColor = .x046626
                    bgBottomImageView.isHidden = true
                    dayImageView.image = UIImage(named: "nc_norm_\(currentDay)")
                } else {
                    backgroundColor = .adapterColor("#2C2F2D")
                    bgBottomImageView.isHidden = false
                    dayImageView.image = UIImage(named: "nc_zod_\(currentDay)")
                }
                if calendarModel.weekDayEnStr == "SAT" || calendarModel.weekDayEnStr == "SUN" {
                    ///周六、周天； 变红
                    dayImageView.image = dayImageView.image?.si.imageWithTintColor(color: .adapterColor("#B93A21"))
                }
                let qrcodeUrl = "\(QWebUrl.cherishCalendarShareUrl)?calendarDate=\(calendarModel.shareCalendarDate ?? "")"
                bottomView.shareDateStr = qrcodeUrl
                askLabel.text = calendarModel.ask
                tableView.commentList = calendarModel.commentList.filter{$0.parentCode == "0"}
                tableView.commentCount = calendarModel.commentCount
                tableView.reloadData()
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
                    self.tableView.snp.remakeConstraints { make in
                        make.top.equalTo(self.topView.snp.bottom)
                        make.left.equalTo(12)
                        make.right.equalTo(-12)
                        make.height.equalTo(self.tableView.contentSize.height + 48)
                    }
                    self.setNeedsLayout()
                    self.layoutIfNeeded()
                    self.contentHeight = NCCalendarCommentShareView.otherhHeight + max(self.tableView.contentSize.height + 48 + 24, 270.fit)
                    self.frame.size.height = self.contentHeight
                }
                monthLabel.text = calendarModel.mouthChineseStr
                return
            }
            bgBottomImageView.isHidden = true
            askLabel.text = ""
            dayImageView.image = nil
            monthLabel.text = ""
        }
    }

    public required init?(coder aDecoder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        setUpUI()
        setNeedsLayout()
        layoutIfNeeded()
    }

    // MARK: - setUpUI

    private func setUpUI() {
        backgroundColor = .x046626
        addSubviews([bgBottomImageView, topView, tableView, bottomView])
        topView.addSubviews([dateImageView, monthLabel, dayImageView, askLabel, askTitleLabel])
        dateImageView.snp.makeConstraints { make in
            make.top.equalTo(23)
            make.left.equalTo(24)
            make.size.equalTo(CGSize(width: ceil(48.fit), height: ceil(67.fit)))
            make.bottom.equalTo(-16)
        }
        monthLabel.snp.makeConstraints { make in
            make.width.centerX.equalTo(dateImageView)
            make.top.equalTo(dateImageView.snp.top).offset(10)
        }
        dayImageView.snp.makeConstraints { make in
            make.centerX.equalTo(dateImageView)
            make.size.equalTo(CGSize(width: 36.fit, height: 27.fit))
            make.top.equalTo(monthLabel.snp.bottom).offset(4)
        }
        askTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(dateImageView.snp.right).offset(12)
            make.top.equalTo(dateImageView.snp.top).offset(2)
        }
        askLabel.snp.makeConstraints { make in
            make.left.equalTo(dateImageView.snp.right).offset(12)
            make.right.equalTo(-12)
            make.top.equalTo(askTitleLabel.snp.bottom).offset(4)
        }
        topView.snp.makeConstraints { make in
            make.top.equalTo(0)
            make.left.equalTo(0)
            make.right.equalTo(0)
            make.height.equalTo(23 + 16 + ceil(67.fit))
        }
        bgBottomImageView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.bottom.equalTo(bottomView.snp.top)
        }
        tableView.snp.makeConstraints { make in
            make.top.equalTo(topView.snp.bottom)
            make.left.equalTo(12)
            make.right.equalTo(-12)
        }
        bottomView.snp.makeConstraints { make in
            make.top.equalTo(tableView.snp.bottom).offset(12)
            make.left.equalTo(0)
            make.right.equalTo(0)
            make.height.equalTo(ShareKitQrCodeView.height)
            make.bottom.equalTo(0)
        }
    }

    lazy var tableView: NCCalendarCommentShareTableView = {
        let view = NCCalendarCommentShareTableView(frame: .zero, style: .plain)
        view.isScrollEnabled = false
        return view
    }()

    lazy var topView: UIView = {
        let view = UIView(frame: .zero)
        view.backgroundColor = .clear
        return view
    }()

    lazy var dateImageView: UIImageView = {
        let view = UIImageView(frame: .zero)
        view.image = UIImage(named: "n_c_share_day")
        return view
    }()

    lazy var monthLabel: UILabel = {
        let view = UILabel(frame: .zero)
        view.textColor = .black
        view.font = .xMedium(9.fit)
        view.textAlignment = .center
        return view
    }()

    lazy var dayImageView: UIImageView = {
        let view = UIImageView(frame: .zero)
        view.image = UIImage(named: "nc_norm_1")
        return view
    }()

    lazy var askTitleLabel: UILabel = {
        let view = UILabel(frame: .zero)
        view.textColor = .white.withAlphaComponent(0.75)
        view.font = .xRegular(12.fit)
        view.text = "阅历问答"
        return view
    }()

    lazy var askLabel: UILabel = {
        let view = UILabel(frame: .zero)
        view.textColor = .white
        view.font = .xMedium(16.fit)
        view.numberOfLines = 2
        return view
    }()

    lazy var bottomView = ShareKitQrCodeView().then { codeView in
        codeView.type = .cardCalendarComment
    }

//    lazy var bgTopImageView: UIImageView = {
//        let view = UIImageView(frame: .zero)
//        view.image = UIImage(named: "nc_comment_share_top")
//        return view
//    }()

    lazy var bgBottomImageView: UIImageView = {
        let view = UIImageView(frame: .zero)
        view.image = UIImage(named: "nc_comment_share_bottom")
        return view
    }()
}
