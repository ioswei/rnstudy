//
//  ZCDocumentLookController.m
//  SobotKit
//
//  Created by zhangxy on 2018/11/9.
//  Copyright © 2018年 zhichi. All rights reserved.
//

#import "ZCDocumentLookController.h"
#import "ZCLibGlobalDefine.h"
#import "ZCUIColorsDefine.h"
#import "ZCUICore.h"
#import "ZCUIImageTools.h"

@interface ZCDocumentLookController () <UIDocumentInteractionControllerDelegate, NSURLSessionDataDelegate>

@property (nonatomic, strong) UIDocumentInteractionController *documentInteractionController;
@property (nonatomic, strong) UIButton *btnDown;
@property (nonatomic, strong) UILabel *labSize;
@property (nonatomic, strong) UILabel *labLookTip;
@property (nonatomic, strong) UIView *viewProgress;
@property (nonatomic, strong) UIImageView *imgProgress;


//文件总大小
@property (nonatomic, assign) long long fileSize;
//本地已经下载了多少
@property (nonatomic, assign) long long currentSize;
//输出流
//不管输入流还是输出流, 参考对象都是内存
@property (nonatomic ,strong) NSOutputStream *output;
//本地下载文件的存放路径
@property (nonatomic, copy) NSString *localFilePath;

@property (strong, nonatomic) NSURLSession *session;


@end

@implementation ZCDocumentLookController

- (void)viewDidLoad {
    [super viewDidLoad];
    // Do any additional setup after loading the view.
    
    if ([ZCUICore getUICore].kitInfo.navcBarHidden) {
        self.navigationController.navigationBarHidden = YES;
    }
    
    if(!self.navigationController.navigationBarHidden){
        [self setNavigationBarStyle];
        self.title = ZCSTLocalString(@"文件预览");
    }else{
        [self createTitleView];
        [self.titleLabel setText:ZCSTLocalString(@"文件预览")];
        self.moreButton.hidden = YES;
    }
    
    
    
    
    
    
    UIImageView *imgView = [[UIImageView alloc] initWithFrame:CGRectMake(ScreenWidth/2-68/2, 60 + NavBarHeight, 68, 80)];
    [imgView setContentMode:UIViewContentModeScaleAspectFit];
    [imgView setBackgroundColor:UIColor.clearColor];
    [imgView setImage:[ZCUITools getFileIcon:_message.richModel.richmoreurl fileType:_message.richModel.fileType]];
    
    UILabel *labName = [[UILabel alloc] initWithFrame:CGRectMake(20, CGRectGetMaxY(imgView.frame)+30, ScreenWidth - 40, 0)];
    [labName setFont:ZCUIFontBold20];
    [labName setTextColor:UIColorFromThemeColor(ZCTextMainColor)];
    [labName setTextAlignment:NSTextAlignmentCenter];
    labName.numberOfLines = 0;
    [labName setText:_message.richModel.msg];
    [self autoHeightOfLabel:labName with:ScreenWidth - 40];
    
    
    _labSize = [[UILabel  alloc] initWithFrame:CGRectMake(0, CGRectGetMaxY(labName.frame) + 10, ScreenWidth, 21)];
    [_labSize setTextColor:UIColorFromThemeColor(ZCTextSubColor)];
    [_labSize setTextAlignment:NSTextAlignmentCenter];
    [_labSize setFont:ZCUIFont14];
    
    
    _viewProgress = [[UIView alloc] initWithFrame:CGRectMake(20, CGRectGetMaxY(_labSize.frame) + 20, ScreenWidth - 40, 15)];
    [_viewProgress setBackgroundColor:UIColor.clearColor];
    
    [self addProgressView];
    _viewProgress.hidden = YES;
    
    _btnDown = [UIButton buttonWithType:UIButtonTypeCustom];
    [_btnDown setTitle:ZCSTLocalString(@"立即下载") forState:0];
    [_btnDown setBackgroundColor:[ZCUITools zcgetDocumentBtnDownColor]];
    [_btnDown setTitleColor:UIColorFromThemeColor(ZCKeepWhiteColor) forState:0];
    _btnDown.layer.cornerRadius = 22.0;
    _btnDown.layer.masksToBounds = YES;
    _btnDown.tag = BUTTON_EVALUATION;
    [_btnDown setFrame:CGRectMake(38, CGRectGetMaxY(_labSize.frame) + 100, ScreenWidth - 38*2, 44)];
    [_btnDown addTarget:self action:@selector(buttonClick:) forControlEvents:UIControlEventTouchUpInside];
    
    
    
    _labLookTip = [[UILabel  alloc] initWithFrame:CGRectMake(0, CGRectGetMaxY(_btnDown.frame) + 10, ScreenWidth, 18)];
    [_labLookTip setTextColor:UIColorFromThemeColor(ZCTextMainColor)];
    [_labLookTip setTextAlignment:NSTextAlignmentCenter];
    [_labLookTip setFont:ZCUIFont12];
    [_labLookTip setText:ZCSTLocalString(@"智齿暂时无法打开此类文件，可使用其他应用打开浏览")];
    _labLookTip.hidden = YES;
    
    [self.view addSubview:imgView];
    [self.view addSubview:labName];
    [self.view addSubview:_labSize];
    [self.view addSubview:_viewProgress];
    [self.view addSubview:_btnDown];
//    [self.view addSubview:_labLookTip];
    
    
    //拿到cache目录的路径
    
    NSString *dataPath = zcLibGetDocumentsFilePath(@"/sobot/");
    // 创建目录
    zcLibCheckPathAndCreate(dataPath);
    
    //拼接文件的路径
    self.localFilePath = [dataPath stringByAppendingPathComponent:_message.richModel.msg];
    dispatch_async(dispatch_get_global_queue(0, 0), ^{
        //从服务器获取文件的总大小
        [self getServerFileSize];
        [self getLocalFileSize];
        
        [self changeDownStatus];
    });
}

-(void)addProgressView{
    CGFloat pw = _viewProgress.bounds.size.width;
    CGFloat ph = _viewProgress.bounds.size.height;
    UIImageView *bgView = [[UIImageView alloc] initWithFrame:CGRectMake(0, ph/2 - 2, pw, 4)];
    [bgView setBackgroundColor:[ZCUITools zcgetCommentButtonLineColor]];
    bgView.layer.cornerRadius = 2.0;
    bgView.layer.masksToBounds = YES;
    [_viewProgress addSubview:bgView];
    
    
    _imgProgress = [[UIImageView alloc] initWithFrame:CGRectMake(0, ph/2 - 2, 1, 4)];
    [_imgProgress setBackgroundColor:[ZCUITools zcgetDocumentLookImgProgressColor]];
    _imgProgress.layer.cornerRadius = 2.0;
    _imgProgress.layer.masksToBounds = YES;
    [_viewProgress addSubview:_imgProgress];
    
    
    UIButton *btnCancel = [UIButton buttonWithType:UIButtonTypeCustom];
    [btnCancel setBackgroundColor:UIColor.clearColor];
    [btnCancel setImage:[ZCUITools zcuiGetBundleImage:@"zcicon_close_down"] forState:0];
    btnCancel.layer.cornerRadius = 2.0;
    btnCancel.layer.masksToBounds = YES;
    [btnCancel setFrame:CGRectMake(pw - 15, 0,15, 15)];
    btnCancel.tag = BUTTON_CLOSE;
    [btnCancel addTarget:self action:@selector(buttonClick:) forControlEvents:UIControlEventTouchUpInside];
    
    [_viewProgress addSubview:btnCancel];
}


// button点击事件
-(IBAction)buttonClick:(UIButton *) sender{
    if(sender.tag == BUTTON_BACK){
        if(self.navigationController != nil ){
            [self.navigationController popViewControllerAnimated:YES];
        }else{
            [self dismissViewControllerAnimated:YES completion:^{
                
            }];
        }
    }
    
    if(sender.tag == BUTTON_MORE){
        NSURL *url = [NSURL fileURLWithPath:self.localFilePath];
        _documentInteractionController = [UIDocumentInteractionController
                                          interactionControllerWithURL:url];
        [_documentInteractionController setDelegate:self];

        [_documentInteractionController presentOptionsMenuFromRect:self.view.bounds inView:self.view animated:YES];
//        [_documentInteractionController presentPreviewAnimated:YES];
    }
    
    // 下载
    if(sender.tag == BUTTON_EVALUATION){
        _btnDown.hidden = YES;
        _viewProgress.hidden = NO;
        _labLookTip.hidden = YES;
        
        [self downloadFile];
    }
    
    if(sender.tag == BUTTON_CLOSE){
        // 取消下载
        [self.session invalidateAndCancel];
        
        _labLookTip.hidden = YES;
        _viewProgress.hidden = YES;
        _btnDown.hidden = NO;
        [_btnDown setTitle:ZCSTLocalString(@"立即下载") forState:0];
        _btnDown.tag = BUTTON_EVALUATION;
    }
}

- (void)documentInteractionControllerDidEndPreview:(UIDocumentInteractionController *)controller {
    
}

- (void)documentInteractionControllerDidDismissOpenInMenu:(UIDocumentInteractionController *)controller {
    
}

- (void)documentInteractionControllerDidDismissOptionsMenu:(UIDocumentInteractionController *)controller {
    
}

- (UIViewController *)documentInteractionControllerViewControllerForPreview:(UIDocumentInteractionController *)controller {
    return self;
}



-(void)changeDownStatus{
    dispatch_async(dispatch_get_main_queue(), ^{
        //本地文件已经存在并且是下载完成的,那么就不去下载
        if(self.currentSize == self.fileSize || [self.message.richModel.richmoreurl hasPrefix:@"file:///"]){
            
            self.viewProgress.hidden = YES;
            self.btnDown.hidden = NO;
            self.labLookTip.hidden = NO;
            
            self.btnDown.tag = BUTTON_MORE;
            
            [self.labSize setText:[NSString stringWithFormat:ZCSTLocalString(@"文件大小:%.2fKB"),self.fileSize*1.0/1024]];
            [self.labSize setFont:ZCUIFont14];
            
            [self.btnDown setTitle:ZCSTLocalString(@"用其他应用打开") forState:0];
            return ;
        }else{
            if(self.viewProgress.isHidden){
                [self.labSize setText:[NSString stringWithFormat:ZCSTLocalString(@"文件大小:%.2fKB"),self.fileSize*1.0/1024]];
            }else{
                [self.labSize setText:[NSString stringWithFormat:ZCSTLocalString(@"正在下载中...(%.2fKB/%.2fKB)"),(self.currentSize*1.0)/1024,self.fileSize*1.0/1024]];
            }
            [self.labSize setFont:ZCUIFont14];
            
            CGRect f = self.imgProgress.frame;
            f.size.width = (ScreenWidth - 40) * (self.currentSize*1.0/self.fileSize);
            self.imgProgress.frame = f;
        }
    });
}



//获取本地沙盒已经下载的文件的大小
- (void)getLocalFileSize{
    //操作本地文件的管理器
    NSFileManager *manager = [NSFileManager defaultManager];
    
    //attributesOfItemAtPath 返回给定路径文件的属性(大小, 时间)
    NSDictionary *dict = [manager attributesOfItemAtPath:self.localFilePath error:NULL];
    //给当前文件的大小的变量赋值
    //fileSize 返回本地文件的大小
    self.currentSize = dict.fileSize;
//    NSLog(@"获取本地文件大小之后:%lld",self.currentSize);
}

//获取文件的总大小(从服务器上获取)
- (void)getServerFileSize{
    //1. url
    NSURL *url = [NSURL URLWithString:zcUrlEncodedString(_message.richModel.richmoreurl)];
    //2.request
    NSMutableURLRequest *request = [NSMutableURLRequest requestWithURL:url];
    //设置HEAD请求方法
    request.HTTPMethod = @"HEAD";
    
    //HEAD请求可以用同步的方法
    dispatch_semaphore_t semaphore = dispatch_semaphore_create(0);
    NSURLSessionTask *dataTask = [[NSURLSession sharedSession] dataTaskWithRequest:request completionHandler:^(NSData * _Nullable data, NSURLResponse * _Nullable response, NSError * _Nullable error) {
        if (!error && data) {
            self.fileSize = response.expectedContentLength;
        }
        dispatch_semaphore_signal(semaphore);
    }];
    [dataTask resume];
    dispatch_semaphore_wait(semaphore, DISPATCH_TIME_FOREVER);
}


//具体下载文件的方法
- (void)downloadFile{
    dispatch_async(dispatch_get_global_queue(0, 0), ^{
        //从服务器获取文件的总大小
        [self getServerFileSize];
        [self getLocalFileSize];
        
        [self changeDownStatus];
        //本地文件已经存在并且是下载完成的,那么就不去下载
        if(self.currentSize == self.fileSize){
//            NSLog(@"文件已下载完成, 请不要重复下载");
            return ;
        }
        
        //如果本地文件比服务器上的文件要大, 说明下载的本地文件有问题,删除本地文件,重新下载
        if (self.currentSize > self.fileSize) {
            //操作本地文件的管理器
            NSFileManager *manager = [NSFileManager defaultManager];
            [manager removeItemAtPath:self.localFilePath error:NULL];
            self.currentSize = 0;
        }
        
        //比较服务器文件的总大小和本地文件的总大小
        //1. url
        NSURL *url = [NSURL URLWithString:zcUrlEncodedString(self.message.richModel.richmoreurl)];
        //2.request
        NSMutableURLRequest *request = [NSMutableURLRequest requestWithURL:url];
        //设置请求头 Range
        NSString *range = [NSString stringWithFormat:@"bytes=%lld-",self.currentSize];
        [request setValue:range forHTTPHeaderField:@"Range"];
        
        // 使用下面的方法 NSURLConnection就会自动去请求数据了
        NSURLSessionDownloadTask *downloadTask = [self.session downloadTaskWithRequest:request];
        [downloadTask resume];
        //运行循环--- 处理一些事件(点击, 触摸, 移动), 定时器, 任务
        //开启子线程的运行循环--- 如果要想子线程运行任务,必须要手动开启运行循环
        [[NSRunLoop currentRunLoop] run];
    });
    
}

#pragma mark - NSURLSessionDownloadDelegate

- (void)URLSession:(NSURLSession *)session dataTask:(NSURLSessionDataTask *)dataTask didReceiveResponse:(NSURLResponse *)response completionHandler:(void (^)(NSURLSessionResponseDisposition))completionHandler {
    self.output = [NSOutputStream outputStreamToFileAtPath:self.localFilePath append:YES];
    [self.output open];
    completionHandler(NSURLSessionResponseAllow);
}

- (void)URLSession:(NSURLSession *)session dataTask:(NSURLSessionDataTask *)dataTask didReceiveData:(NSData *)data {
    self.currentSize += data.length;
    dispatch_async(dispatch_get_main_queue(), ^{
        [self changeDownStatus];
    });
    [self.output write:data.bytes maxLength:data.length];
}

- (void)URLSession:(NSURLSession *)session task:(NSURLSessionTask *)task didCompleteWithError:(NSError *)error {
    [self.output close];
    [self changeDownStatus];
}

#pragma mark - Property lazy load

- (NSURLSession *)session {
    if (!_session) {
        NSURLSessionConfiguration *configuration = [NSURLSessionConfiguration defaultSessionConfiguration];
        _session = [NSURLSession sessionWithConfiguration:configuration delegate:self delegateQueue:nil];
    }
    return _session;
}


/**
 计算Label高度
 
 @param label 要计算的label，设置了值
 @param width label的最大宽度
 @param type 是否从新设置宽，1设置，0不设置
 */
- (CGSize )autoHeightOfLabel:(UILabel *)label with:(CGFloat )width{
    //Calculate the expected size based on the font and linebreak mode of your label
    // FLT_MAX here simply means no constraint in height
    CGSize maximumLabelSize = CGSizeMake(width, FLT_MAX);
    
    CGSize expectedLabelSize = [label sizeThatFits:maximumLabelSize];
    
    //adjust the label the the new height.
    CGRect newFrame = label.frame;
    newFrame.size.height = expectedLabelSize.height;
    label.frame = newFrame;
    [label updateConstraintsIfNeeded];
    
    return expectedLabelSize;
}



@end
