//
//  ConversationManager.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

@MainActor
class ConversationManager: ObservableObject {

    static let shared = ConversationManager()

    @Published private(set) var conversations: [Conversation] = []

    private init() {
        loadConversations()
    }

    // MARK: - 文件管理

    private var conversationsDirectory: URL? {
        FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)
            .first?
            .appendingPathComponent("Conversations", isDirectory: true)
    }

    private func createDirectoryIfNeeded() {
        guard let directory = conversationsDirectory else { return }
        if !FileManager.default.fileExists(atPath: directory.path) {
            try? FileManager.default.createDirectory(
                at: directory, withIntermediateDirectories: true)
        }
    }

    private func fileURL(for conversation: Conversation) -> URL? {
        conversationsDirectory?.appendingPathComponent("\(conversation.id.uuidString).json")
    }

    // MARK: - 加载会话

    func loadConversations() {
        createDirectoryIfNeeded()
        guard let directory = conversationsDirectory else { return }

        do {
            let fileURLs = try FileManager.default.contentsOfDirectory(
                at: directory,
                includingPropertiesForKeys: [.contentModificationDateKey],
                options: .skipsHiddenFiles
            )

            conversations = try fileURLs.compactMap { url -> Conversation? in
                let data = try Data(contentsOf: url)
                return try JSONDecoder().decode(Conversation.self, from: data)
            }

            // 按更新时间降序排序
            conversations.sort { $0.updatedAt > $1.updatedAt }

            print("Conversations loaded successfully.")
        } catch {
            print("Failed to load conversations: \(error)")
            conversations = []
        }
    }

    // MARK: - 保存会话

    private func saveConversation(_ conversation: Conversation) {
        guard let fileURL = fileURL(for: conversation) else { return }

        do {
            let data = try JSONEncoder().encode(conversation)
            try data.write(to: fileURL)
            print("Conversation saved successfully: \(conversation.id)")
        } catch {
            print("Failed to save conversation: \(error)")
        }
        conversations.sort { $0.updatedAt > $1.updatedAt }
    }

    // MARK: - 公共方法

    func addConversation(_ conversation: Conversation) {
        conversations.insert(conversation, at: 0)  // 新会话插入到最前
        saveConversation(conversation)
    }

    func deleteConversation(by id: UUID) {
        guard let conversation = conversations.first(where: { $0.id == id }),
            let fileURL = fileURL(for: conversation)
        else { return }

        do {
            try FileManager.default.removeItem(at: fileURL)
            conversations.removeAll { $0.id == id }
            print("Conversation deleted successfully: \(id)")
        } catch {
            print("Failed to delete conversation: \(error)")
        }
    }

    func updateConversation(_ updatedConversation: Conversation, insertOnFailure: Bool = false) {
        if let index = conversations.firstIndex(where: { $0.id == updatedConversation.id }) {
            conversations[index] = updatedConversation
            conversations.sort { $0.updatedAt > $1.updatedAt }
            saveConversation(updatedConversation)
        } else if insertOnFailure {
            addConversation(updatedConversation)
        }
    }
    
    
    func removeAllConversations() {
        guard let directory = conversationsDirectory else { return }
        do {
            try FileManager.default.removeItem(at: directory)
            conversations = []
            print("All conversations removed successfully.")
        } catch {
            print("Failed to remove all conversations: \(error)")
        }
    }
}
