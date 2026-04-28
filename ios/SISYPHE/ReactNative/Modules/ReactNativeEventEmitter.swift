//
//  UserCenterModule.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/9/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Combine
import React

class EventEmitter: NSObject {
    // Shared Instance.
    static var shared = EventEmitter()

    override init() {
        super.init()
        registerUserCenterNotification()
    }

    // ReactNativeEventEmitter is instantiated by React Native with the bridge.
    private var eventEmitter: ReactNativeEventEmitter?

    // When React Native instantiates the emitter it is registered here.
    func registerEventEmitter(eventEmitter: ReactNativeEventEmitter) {
        self.eventEmitter = eventEmitter
    }

    func dispatch(name: String, body: [String: Any]? = nil) {
        logger.info("[RN Event Emitter]: send event - \(name)")
        eventEmitter?.sendEvent(withName: name, body: body)
    }

    /// All Events which must be support by React Native.
    lazy var allEvents: [String] = ["UserStateChanged", "onResume"]

    // MARK: - UserCenter Notification

    private var userInfoChangedCancellable: Cancellable?
    private var userCenterLoginForbidenCancellable: Cancellable?
    private var userCenterLogoutCancellable: Cancellable?
    private var userCenterLoginCancellable: Cancellable?

    private func registerUserCenterNotification() {
        userCenterLoginCancellable = NotificationCenter.default.publisher(for: SiSYPHEAuth.UserCenterNotificationKey.userLoginInfo.name).sink { [weak self] _ in
            self?.dispatch(
                name: "UserStateChanged",
                body: [
                    "state": "login",
                    "user": SiSYPHEAuth.userModel?.jsonString ?? ""
                ]
            )
        }
        userCenterLogoutCancellable = NotificationCenter.default.publisher(for: SiSYPHEAuth.UserCenterNotificationKey.userLogout.name).sink { [weak self] _ in
            self?.dispatch(name: "UserStateChanged", body: ["state": "logout"])
        }
        userCenterLoginForbidenCancellable = NotificationCenter.default.publisher(for: SiSYPHEAuth.UserCenterNotificationKey.userCenterLoginForbiden.name).sink { [weak self] _ in
            self?.dispatch(name: "UserStateChanged", body: ["state": "expired"])
        }
        userInfoChangedCancellable = NotificationCenter.default.publisher(for: SiSYPHEAuth.UserCenterNotificationKey.userInfoChanged.name).sink { [weak self] _ in
            self?.dispatch(
                name: "UserStateChanged",
                body: [
                    "state": "infoChanged",
                    "user": SiSYPHEAuth.userModel?.jsonString ?? ""
                ]
            )
        }
    }
}

@objc(ReactNativeEventEmitter)
open class ReactNativeEventEmitter: RCTEventEmitter {
    override init() {
        super.init()
        EventEmitter.shared.registerEventEmitter(eventEmitter: self)
    }

    /// Base overide for RCTEventEmitter.
    ///
    /// - Returns: all supported events
    @objc
    override open func supportedEvents() -> [String] {
        EventEmitter.shared.allEvents
    }

    @objc
    override public static func requiresMainQueueSetup() -> Bool {
        true
    }
}
