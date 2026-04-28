//
//  NotificationService.swift
//  NotificationService
//
//  Created by trimaximus on 2022/1/17.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import UserNotifications
import  GTExtensionSDK

class NotificationService: UNNotificationServiceExtension {

    var contentHandler: ((UNNotificationContent) -> Void)?
    var bestAttemptContent: UNMutableNotificationContent?

    override func didReceive(_ request: UNNotificationRequest, withContentHandler contentHandler: @escaping (UNNotificationContent) -> Void) {
        self.contentHandler = contentHandler
        self.bestAttemptContent = (request.content.mutableCopy() as? UNMutableNotificationContent)
        GeTuiExtSdk.handelNotificationServiceRequest(request) { [weak self] attachments, errors in
            guard let contentHandler = self?.contentHandler, let bestAttemptContent = self?.bestAttemptContent else {
                return
            }
            if let attachments = attachments as? [UNNotificationAttachment], !attachments.isEmpty {
                bestAttemptContent.attachments = attachments
            }
            contentHandler(bestAttemptContent)
        }
    }
    
    override func serviceExtensionTimeWillExpire() {
        GeTuiExtSdk.destory()
        if let contentHandler = contentHandler, let bestAttemptContent =  bestAttemptContent {
            contentHandler(bestAttemptContent)
        }
    }

}
