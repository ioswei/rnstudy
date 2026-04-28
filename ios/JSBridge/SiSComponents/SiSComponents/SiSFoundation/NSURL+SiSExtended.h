//
//  NSURL+SiSExtended.h
//  SiSSecure
//
//  Created by SiSYPHE on 4/16/15.
//  Copyright (c) 2015 SiSYPHE. All rights reserved.
//

#import <Foundation/Foundation.h>

@interface NSURL (SiSExtended)

- (NSArray<NSString *> *)sisQueryComponents;
- (NSDictionary<NSString *, NSString *> *)sisQueryDictionary;

- (NSURL *)sisURLByAppendingQuery:(NSString *)query API_AVAILABLE(ios(7.0));
- (NSURL *)sisURLByAppendingQueryComponents:(NSArray<NSString *> *)queryComponents API_AVAILABLE(ios(7.0));
- (NSURL *)sisURLByAppendingQueryComponentDictionary:(NSDictionary<NSString *, NSString *> *)queryComponentDictionary API_AVAILABLE(ios(7.0));

- (NSURL *)sisURLByDeletingQueryNames:(NSArray<NSString *> *)queryNames API_AVAILABLE(ios(7.0));

@end
