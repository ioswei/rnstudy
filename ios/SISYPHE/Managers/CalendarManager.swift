//
//  CalendarManager.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/27.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import EventKit
import UIKit

final class CalendarManager: NSObject {
    static let shared = CalendarManager()
    
    override private init() {
        super.init()
    }
    
    private func requestCalendarAccess(completion: @escaping (EKEventStore, Bool, Error?) -> Void) {
        let eventStore = EKEventStore()
        if #available(iOS 17.0, *) {
            // iOS 17+ 使用新方法
            eventStore.requestFullAccessToEvents { granted, error in
                DispatchQueue.main.async {
                    completion(eventStore, granted, error)
                }
            }
        } else {
            // iOS 16 及以下使用旧方法
            eventStore.requestAccess(to: .event) { granted, error in
                DispatchQueue.main.async {
                    completion(eventStore, granted, error)
                }
            }
        }
    }
    
    func addEventToCalendar(_ title: String,
                            startDate: Date,
                            endDate: Date,
                            location: String,
                            notes: String,
                            url: URL? = nil,
                            completion: @escaping (Bool) -> Void) {
        requestCalendarAccess { eventStore, granted, error in
            if granted && error == nil {
                let event = EKEvent(eventStore: eventStore)
                event.title = title
                event.startDate = startDate
                event.endDate = endDate
                event.location = location
                event.notes = notes
                event.url = url
                event.calendar = eventStore.defaultCalendarForNewEvents
                /// 开始前5分钟提醒
                let alarm = EKAlarm(relativeOffset: -300)
                event.addAlarm(alarm)
                
                do {
                    try eventStore.save(event, span: .thisEvent)
                    DispatchQueue.main.async {
                        completion(true)
                    }
                } catch {
                    debugPrint("Error saving event in calendar")
                    DispatchQueue.main.async {
                        completion(false)
                    }
                }
            } else {
                debugPrint("Error saving event in calendar")
                DispatchQueue.main.async {
                    completion(false)
                }
            }
        }
    }
    
    func removeEventFromCalendar(_ title: String,
                                 startDate: Date,
                                 endDate: Date,
                                 location: String,
                                 notes: String,
                                 completion: @escaping (Bool) -> Void) {
        requestCalendarAccess { eventStore, granted, error in
            if granted && error == nil {
                let predicate = eventStore.predicateForEvents(withStart: startDate, end: endDate, calendars: nil)
                let events = eventStore.events(matching: predicate)
                for event in events {
                    if event.title == title && event.location == location && event.notes == notes {
                        do {
                            try eventStore.remove(event, span: .thisEvent)
                            DispatchQueue.main.async {
                                completion(true)
                            }
                        } catch {
                            debugPrint("Error removing event from calendar")
                            DispatchQueue.main.async {
                                completion(false)
                            }
                        }
                    }
                }
            } else {
                debugPrint("Error removing event from calendar")
                DispatchQueue.main.async {
                    completion(false)
                }
            }
        }
    }
}
