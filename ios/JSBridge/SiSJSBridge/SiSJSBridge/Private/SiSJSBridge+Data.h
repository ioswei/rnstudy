//
//  SiSJSBridge+Data.h
//  SiSSecure
//
//  Created by SiSYPHE on 5/14/15.
//  Copyright (c) 2015 SiSYPHE. All rights reserved.
//

#import "SiSJSBridge.h"

/**
 * SiSJSBridge 数据共享
 */
@interface SiSJSBridge (Data)

- (void)setObject:(id)object forKey:(NSString *)key completion:(void(^)(NSError *error))completion;
- (void)fetchObjectForKey:(NSString *)key completion:(void(^)(id object, NSError* error))completion;

@end
