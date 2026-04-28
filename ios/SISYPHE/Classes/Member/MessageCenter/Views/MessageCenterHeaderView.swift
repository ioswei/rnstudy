//
//  MessageCenterHeaderView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/12/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import typealias SiSYPHEBase.FunctionParam
import SiSYPHEUIKit
import UIKit
enum MessageCenterHeaderType: Int {
    /// 未知
    case unknown = -1
    /// 通知消息
    case notification = 0
    /// 订单消息
    case orderInfo = 1
    /// 评论与点赞
    case comment = 2
}

class MessageCenterHeaderView: UIView {
    static let height: CGFloat = MessageCenterHeaderItemView.getHeight()

    override init(frame: CGRect) {
        super.init(frame: frame)
        viewLayout()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        backgroundColor = .white
        let buttons = [notificationButton,
                       orderInfoButton,
                       commentButton]
        addSubviews(buttons)
        buttons.enumerated().forEach { index, button in
            button.snp.makeConstraints { maker in
                maker.top.equalToSuperview()
                maker.height.equalTo(MessageCenterHeaderItemView.getHeight())
                if index == 0 {
                    maker.leading.equalToSuperview().offset(16)
                } else {
                    let preButton = buttons[index - 1]
                    maker.left.equalTo(preButton.snp.right).offset(16)
                    maker.width.equalTo(preButton)
                }
                if index == buttons.count - 1 {
                    maker.trailing.equalToSuperview().offset(-16).priority(.high)
                }
            }
        }
    }

    // MARK: - lazy

    lazy var notificationButton = MessageCenterHeaderItemView().then {
        $0.addTarget(self, action: #selector(clickAction(sender:)), for: .touchUpInside)
        $0.messageCenterHeaderType = .notification
    }

    lazy var orderInfoButton = MessageCenterHeaderItemView().then {
        $0.addTarget(self, action: #selector(clickAction(sender:)), for: .touchUpInside)
        $0.messageCenterHeaderType = .orderInfo
    }

    lazy var commentButton = MessageCenterHeaderItemView().then {
        $0.addTarget(self, action: #selector(clickAction(sender:)), for: .touchUpInside)
        $0.messageCenterHeaderType = .comment
    }

    @objc func clickAction(sender: UIButton) {
        functionBlock?(sender.tag)
    }

    var functionBlock: FunctionParam?

    /// tagCounts
    var tagCounts = [MessageNumberModel]() {
        didSet {
            var noticeNumber: Int = 0
            var commentNumber: Int = 0
            for messagNumModel in tagCounts {
                switch messagNumModel.tag {
                case .system:
                    noticeNumber += messagNumModel.num
                case .member:
                    noticeNumber += messagNumModel.num
                case .order:
                    orderInfoButton.setCount(messagNumModel.num)
                case .commentMy:
                    commentNumber += messagNumModel.num
                case .thubmsUpMy:
                    commentNumber += messagNumModel.num
                default:
                    break
                }
            }
            notificationButton.setCount(noticeNumber)
            commentButton.setCount(commentNumber)
        }
    }
}
