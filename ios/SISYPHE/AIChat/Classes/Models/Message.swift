//
//  Message.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/1.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import RegexBuilder
import SwiftUICore

public enum Sender: String, Codable {
    case user
    case assistant
}

public struct SuggestionsModel: Codable {
    var suggestions: [String] = []
}

public class Message: Codable, Identifiable {
    public let id: UUID = .init()
    public var sender: Sender
    public var content: String {
        didSet {
            /// 实时匹配所有的书名号括起来的内容，提取为书名。
            let contents = content.components(separatedBy: "---").map {
                $0.processMarkdownMarkers().trimmingCharacters(in: .whitespacesAndNewlines) + "\n"
            }
//            if contents.count > self.contents.count, let lastContent = self.contents.last {
//                let bookNamesInContent = lastContent.extractBookNames()
//                allBookNames.append(contentsOf: bookNamesInContent)
//                if let bookName = bookNamesInContent.first {
//                    bookNames.append(bookName)
//                }
//            }
            self.contents = contents
            if !self.contents.isEmpty {
                self.contents[self.contents.endIndex-1] = self.contents[self.contents.endIndex-1].trimmingCharacters(in: .whitespacesAndNewlines)
            }
        }
    }

    var contents: [String] = []

//    var bookNames: [String] = []
//
//    var allBookNames: [String] = []
    
//    var uniqueAllBookNames: [String] {
//        if allBookNames.isEmpty {
//            return []
//        }
//        var seen = Set<String>()
//        let uniqueArray = allBookNames.filter { seen.insert($0).inserted }.prefix(5)
//        return Array(uniqueArray)
//    }
    
    public var time: Date
//
//    static var books: [String: Book] = [:]
    
    var intent: UserIntent?
    
    var line: ChatAppStreamResult? {
        didSet {
            if let payload = line?.payload, !answerCompleted {
                answerCompleted = payload.lastThought ?? false
            }
            if let thought = line?.thought, !thought.isEmpty {
                thoughtContent = thought
            }
        }
    }
    
    var data: Any?
    
    /// 本地判断回答动画是否完成
    var animationEnd: Bool = false

    /// 本地判断是否回答完成
    var answerCompleted: Bool = false
    
    /// 本地使用 思考状态文案
    var thoughtContent: String?
    
    enum CodingKeys: String, CodingKey {
        case id
        case sender
        case content
        case contents
//        case bookNames
//        case allBookNames
        case time
        case intent
        case line
        case animationEnd
        case answerCompleted
    }
    
    init(sender: Sender, content: String, time: Date) {
        self.sender = sender
        self.content = content
        self.time = time
    }
}

extension String {
    func extractBookNames() -> [String] {
        // 匹配书名号中的内容
        let pattern = "《([^《》]*)》"
        var bookTitles: [String] = []

        do {
            let regex = try NSRegularExpression(pattern: pattern)
            let matches = regex.matches(in: self, range: NSRange(startIndex..., in: self))
            
            for match in matches {
                if let range = Range(match.range(at: 1), in: self) {
                    // 提取书名号中的内容
                    var title = String(self[range])
                    // 移除括号中的内容（半角和全角括号）
                    title = title.replacingOccurrences(of: "\\(.*?\\)|（.*?）", with: "", options: .regularExpression, range: title.startIndex..<title.endIndex)
                    bookTitles.append(title.trimmingCharacters(in: .whitespacesAndNewlines))
                }
            }
        } catch {
            debugPrint("正则表达式错误: \(error.localizedDescription)")
        }

        return bookTitles
    }
    
    func removeLinks() -> String {
        var modifiedText = self
        do {
            let regex = try NSRegularExpression(pattern: "\\[[^\\]]*\\]\\([^)]+\\)", options: [])
            let range = NSRange(location: 0, length: utf16.count)
            modifiedText = regex.stringByReplacingMatches(in: self, options: [], range: range, withTemplate: "")
        } catch {
            debugPrint("正则表达式错误: \(error.localizedDescription)")
        }
        return modifiedText
    }
}

extension Color {
    // 扩展一个通过十六进制值创建颜色的方法
    init(hex: String) {
        var hexSanitized = hex.trimmingCharacters(in: .whitespacesAndNewlines)
        if hexSanitized.hasPrefix("#") {
            hexSanitized.removeFirst()
        }
        
        var rgb: UInt64 = 0
        Scanner(string: hexSanitized).scanHexInt64(&rgb)
        
        let red = Double((rgb & 0xFF0000) >> 16) / 255.0
        let green = Double((rgb & 0x00FF00) >> 8) / 255.0
        let blue = Double(rgb & 0x0000FF) / 255.0
        
        self.init(red: red, green: green, blue: blue)
    }
}

extension String {
    func processMarkdownMarkers() -> String {
        var result = ""
        var buffer = ""
        let patterns: [(start: String, end: String)] = [
            ("**", "**"),  // 加粗
            ("*", "*"),    // 斜体
            ("[", "]"),    // 链接文本
            ("(", ")")     // 链接 URL (与方括号配合使用)
        ]
        
        var states: [String: Bool] = patterns.reduce(into: [:]) { result, pattern in
            result[pattern.start] = false
        }
        
        var i = startIndex
        
        while i < endIndex {
            var matched = false
            
            for (start, end) in patterns {
                let startLength = start.count
                let endLength = end.count
                
                if let safeIndex = index(endIndex, offsetBy: -startLength, limitedBy: startIndex),
                   i <= safeIndex,
                   self[i..<index(i, offsetBy: startLength)] == start {
                    
                    if start == "[" {
                        if let closingBracketIndex = self.range(of: "]", options: [], range: i..<endIndex)?.upperBound,
                           closingBracketIndex < endIndex,
                           self.getOrNil(closingBracketIndex) == "(" {
                            
                            // 1️⃣ 保留 `[` 和 `]`
                            let displayText = String(self[i...index(closingBracketIndex, offsetBy: -1)]) // 保留整个范围
                            
                            // 2️⃣ 提取 URL 部分，确保范围不越界
                            if let closingParenIndex = self.range(of: ")", options: [], range: closingBracketIndex..<endIndex)?.upperBound {
                                let linkText = String(self[closingBracketIndex..<closingParenIndex])
                                result += "\(displayText)\(linkText)"
                                i = closingParenIndex
                                matched = true
                                break
                            }
                        }
                    } else {
                        states[start]?.toggle()
                        if states[start] == false {
                            result += "\(start)\(buffer)\(end)"
                            buffer = ""
                        }
                    }
                    
                    i = index(i, offsetBy: startLength)
                    matched = true
                    break
                }
            }
            
            if !matched {
                if states.values.contains(true) {
                    buffer.append(self[i])
                } else {
                    result.append(self[i])
                }
                i = index(after: i)
            }
        }
        
        if !buffer.isEmpty {
            result += buffer
        }
        
        return result
    }
}

extension String {
    /// 安全获取索引的字符
    func getOrNil(_ index: Index) -> Character? {
        return indices.contains(index) ? self[index] : nil
    }
}
