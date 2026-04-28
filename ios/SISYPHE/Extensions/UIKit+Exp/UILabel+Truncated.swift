//
//  UILabel+Truncated.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/11/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import SnapKit
import UIKit

public extension UILabel {
    func showTruncatedText(text: String = "全部",
                           font: UIFont? = nil,
                           textColor: UIColor? = UIColor(hex: 0xD7A462),
                           target: Any? = nil,
                           action: Selector? = nil,
                           lineHeight: CGFloat = 20,
                           contentWidth: CGFloat,
                           truncatedBottom: CGFloat = 0.0)
    {
        guard let contentAttStr = self.attributedText else { return }
        let label = self
        let lines = contentAttStr.si.lines(contentWidth)
        if lines.count <= self.numberOfLines {
            label.viewWithTag(1000)?.removeFromSuperview()
        } else {
            let truncatedlabel = UILabel(frame: CGRect(x: 0, y: 0, width: 0, height: 0))
            var moreFont = self.font!
            if let f = font {
                moreFont = f
            }
            let att1 = NSAttributedString(string: "...", attributes:
                                            [NSAttributedString.Key.foregroundColor: self.textColor!, NSAttributedString.Key.font: moreFont])
            let att2 = NSAttributedString(string: text, attributes:
                                            [NSAttributedString.Key.foregroundColor: textColor ?? UIColor.blue, NSAttributedString.Key.font: moreFont])
            let att = NSMutableAttributedString()
            // att.append(att1)
            att.append(att2)
            truncatedlabel.attributedText = att
            truncatedlabel.textAlignment = .left
            truncatedlabel.tag = 1000
            label.viewWithTag(1000)?.removeFromSuperview()
            label.addSubview(truncatedlabel)
            truncatedlabel.sizeToFit()
            truncatedlabel.snp.remakeConstraints { make in
                make.height.equalTo(lineHeight)
                make.right.equalToSuperview()
                make.bottom.equalTo(truncatedBottom)
            }
            
            let lastLine = lines[self.numberOfLines - 1]
            let length = lines.prefix(self.numberOfLines).reduce(0) { $0 + CTLineGetStringRange($1).length }
            let maxLength = min(CTLineGetStringIndexForPosition(lastLine, CGPoint(x: contentWidth - truncatedlabel.width, y: 0)), length) - 2
            let newAttributedText = NSMutableAttributedString(attributedString: contentAttStr.attributedSubstring(from: NSRange(location: 0, length: maxLength)))
            newAttributedText.append(att1)
            self.attributedText = newAttributedText
            
            truncatedlabel.backgroundColor = self.superview?.backgroundColor
            if let act = action {
                label.isUserInteractionEnabled = true
                truncatedlabel.isUserInteractionEnabled = true
                let tap = UITapGestureRecognizer(target: target, action: act)
                truncatedlabel.addGestureRecognizer(tap)
            }
        }
    }
    
    func showKeyBookRecommendText(text: String = "展开",
                                  font: UIFont? = nil,
                                  textColor: UIColor? = UIColor(hex: 0xD7A462),
                                  target: Any? = nil,
                                  action: Selector? = nil,
                                  lineHeight: CGFloat = 20,
                                  contentWidth: CGFloat,
                                  truncatedBottom: CGFloat = 0.0)
    {
        guard let contentAttStr = self.attributedText else { return }
        let label = self
        let lines = contentAttStr.si.lines(contentWidth)
        if lines.count <= self.numberOfLines {
            label.viewWithTag(1000)?.removeFromSuperview()
        } else {
            let truncatedlabel = UILabel(frame: CGRect(x: 0, y: 0, width: 0, height: 0))
            var moreFont = self.font!
            if let f = font {
                moreFont = f
            }
            let att1 = NSAttributedString(string: "...", attributes:
                                            [NSAttributedString.Key.foregroundColor: self.textColor!, NSAttributedString.Key.font: moreFont])
            let att2 = NSAttributedString(string: text, attributes:
                                            [NSAttributedString.Key.foregroundColor: textColor ?? UIColor.blue, NSAttributedString.Key.font: moreFont])
            let att = NSMutableAttributedString()
            att.append(att2)
            truncatedlabel.attributedText = att
            truncatedlabel.textAlignment = .left
            truncatedlabel.tag = 1000
            label.viewWithTag(1000)?.removeFromSuperview()
            label.addSubview(truncatedlabel)
            truncatedlabel.sizeToFit()
            truncatedlabel.snp.remakeConstraints { make in
                make.height.equalTo(lineHeight)
                make.right.equalToSuperview()
                make.bottom.equalTo(truncatedBottom)
            }
            
            let lastLine = lines[self.numberOfLines - 1]
            let length = lines.prefix(self.numberOfLines).reduce(0) { $0 + CTLineGetStringRange($1).length }
            let maxLength = min(CTLineGetStringIndexForPosition(lastLine, CGPoint(x: contentWidth - truncatedlabel.width, y: 0)), length) - 2
            let newAttributedText = NSMutableAttributedString(attributedString: contentAttStr.attributedSubstring(from: NSRange(location: 0, length: maxLength)))
            newAttributedText.append(att1)
            self.attributedText = newAttributedText
            
            if let act = action {
                label.isUserInteractionEnabled = true
                truncatedlabel.isUserInteractionEnabled = true
                let tap = UITapGestureRecognizer(target: target, action: act)
                truncatedlabel.addGestureRecognizer(tap)
            }
        }
    }
}
