//
//  SiSJSBridge+Observe.h
//  SiSSecure
//
//  Created by SiSYPHE on 5/19/15.
//  Copyright (c) 2015 SiSYPHE. All rights reserved.
//

#import "SiSJSBridge.h"

/**
 * Observe接口相关的属性。
 *
 * 属性的dealloc请在 -deallocForObserving 实现。
 */
@interface SiSJSBridge ()
@end

/**
 * SiSJSBridge Observe (On) 各类入口
 */
@interface SiSJSBridge (Observe)

#pragma mark - Life Cycle

- (void)initForObserving;
- (void)deallocForObserving;
- (void)cancelForObserving;

@end
