//
//  SiSJSBridge+Data.m
//  SiSSecure
//
//  Created by SiSYPHE on 5/14/15.
//  Copyright (c) 2015 SiSYPHE. All rights reserved.
//

#import "SiSJSBridge+Data.h"
#import "SiSJSBridge+Private.h"

@implementation SiSJSBridge (Data)

- (void)setObject:(id)object forKey:(NSString *)key completion:(void (^)(NSError *))completion
{
    if ([key length] > 0) {
        if ([NSJSONSerialization isValidJSONObject:object]) {
            NSData *JSONData = [NSJSONSerialization dataWithJSONObject:object options:kNilOptions error:NULL];
            NSString *JSONString = [[[NSString alloc] initWithData:JSONData encoding:NSUTF8StringEncoding] autorelease];
            if (JSONString) {
                NSString *setData_js = [NSString stringWithFormat:
                                        @"sispyhe.data.%@ = %@;",
                                        key, JSONString];
                [self evaluateJavaScript:setData_js completionHandler:^(id result, NSError *error) {
                    if (completion) {
                        completion(error);
                    }
                }];
            }
        }
    }
}

- (void)fetchObjectForKey:(NSString *)key completion:(void (^)(id, NSError *))completion
{
    if ([key length] > 0) {
        NSString *getData_js = [NSString stringWithFormat:
                                @"JSON.stringify(sispyhe.data.%@);", key];
        [self evaluateJavaScript:getData_js completionHandler:^(NSString *JSONString, NSError *error) {
            NSData *JSONData = [JSONString dataUsingEncoding:NSUTF8StringEncoding];
            if (JSONData) {
                id object = [NSJSONSerialization JSONObjectWithData:JSONData options:kNilOptions error:nil];
                if (completion) {
                    completion(object, error);
                }
            } else {
                if (completion) {
                    completion(nil, error);
                }
            }
        }];
    } else {
        if (completion) {
            completion(nil, nil);
        }
    }
}

@end
