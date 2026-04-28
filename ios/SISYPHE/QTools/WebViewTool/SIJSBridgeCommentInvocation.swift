//
//  SIJSBridgeCommentInvocation.swift
//  SISYPHE
//
//  Created by blank on 2024/8/5.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import SiSJSBridge
import SiSYPHEUIKit

import UIKit

/// 调用评论编辑组件
class SIJSBridgeCommentInvocation: SiSJSBridgeInvocation {
    private lazy var editorView: SICommentEditorViewController = {
        let view = SICommentEditorViewController()
        view.delegate = self
        return view
    }()

    override func invoke(withParameters parameters: [AnyHashable: Any]?) {
        if let string = parameters?["inputText"] as? String {
            editorView.inputText = string
        }
        if let value = parameters?["maxLength"] {
            editorView.maxLength = Int("\(value)") ?? 100
        } else if let maxLength = parameters?["maxLength"] as? Int {
            editorView.maxLength = maxLength
        }
        if let string = parameters?["placeHolder"] as? String {
            editorView.placeHolder = string
        }
        if let navigationController = Self.getCurrentVC()?.navigationController {
            Self.getCurrentVC()?.view.endEditing(true)
            editorView.show(navigationController)
        }
    }
}

extension SIJSBridgeCommentInvocation: SICommentEditorViewControllerDelegate {
    func textViewShouldBeginEditing(_ editorView: SiSYPHEUIKit.SICommentEditorViewController, _ text: String) -> Bool {
        return true
    }

    func textView(_ editorView: SiSYPHEUIKit.SICommentEditorViewController, _ text: String, shouldChangeTextIn range: NSRange, _ replacementText: String) -> Bool {
        return true
    }

    func textViewDidChange(_ editorView: SiSYPHEUIKit.SICommentEditorViewController, _ text: String) {}

    func textViewDidEnd(_ editorView: SiSYPHEUIKit.SICommentEditorViewController, _ text: String) {
        finish(withValues: ["data": text], completed: true)
    }

    func statusBarAppearanceUpdate(_ editorView: SiSYPHEUIKit.SICommentEditorViewController, _ isOpen: Bool) {}

    func dismiss(_ editorView: SiSYPHEUIKit.SICommentEditorViewController) {}
}
