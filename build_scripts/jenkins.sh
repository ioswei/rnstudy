# Android 和 iOS
# 仅Android
# 仅iOS

echo ${ANDROID_CHANNEL}
echo ${iOS_CHANNEL}
cd ${WORKSPACE}/build_scripts

if [ ${BUILD_CONFIG} = "All" ]; then
    (sh -ex build_ios.sh 2>&1 | sed 's/^/[iOS] /') &
    PID_IOS=$!
    (sh -ex build_android.sh 2>&1 | sed 's/^/[Android] /') &
    PID_ANDROID=$!

    wait $PID_IOS
    IOS_EXIT_STATUS=${PIPESTATUS[0]}
    wait $PID_ANDROID
    ANDROID_EXIT_STATUS=${PIPESTATUS[0]}

    export IOS_EXIT_STATUS
    export ANDROID_EXIT_STATUS

    # 如果 iOS 构建失败了，发送企微消息通知
#    if [ $IOS_EXIT_STATUS -ne 0 ]; then
#        echo "iOS 构建失败了"
        # curl "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=42345a07-837c-4def-8282-f9eb3afc81d9" \
        #     -H 'Content-Type: application/json' \
        #     -d '
        # {
        #     "msgtype": "markdown",
        #     "markdown": {
        #         "content": "**【sisyphe-ios】【'"${IOS_CHANNEL}"'】【'${BUILD_NUMBER}'】打包失败**"
        #     }
        # }
        # ' || true
#    fi

    # 如果 Android 构建失败了，发送企微消息通知
#    if [ $ANDROID_EXIT_STATUS -ne 0 ]; then
#        echo "Android 构建失败了"
        # curl "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=42345a07-837c-4def-8282-f9eb3afc81d9" \
        #     -H 'Content-Type: application/json' \
        #     -d '
        # {
        #     "msgtype": "markdown",
        #     "markdown": {
        #         "content": "**【sisyphe-android】【'"${ANDROID_CHANNEL}"'】【'${BUILD_NUMBER}'】打包失败**"
        #     }
        # }
        # ' || true
#    fi

#    if [ $IOS_EXIT_STATUS -ne 0 ] && [ $ANDROID_EXIT_STATUS -ne 0 ]; then
#        echo "iOS 和 Android 构建都失败了"
#        exit 1
#    fi
elif [ ${BUILD_CONFIG} = "Android" ]; then
    echo "Starting build_android.sh"
    sh -ex build_android.sh 2>&1 | sed 's/^/[Android] /'
    echo "Finished build_android.sh"
    ANDROID_EXIT_STATUS=${PIPESTATUS[0]}
    export ANDROID_EXIT_STATUS
#    if [ $ANDROID_EXIT_STATUS -ne 0 ]; then
#        echo "Android 构建失败了"
        # curl "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=42345a07-837c-4def-8282-f9eb3afc81d9" \
        #     -H 'Content-Type: application/json' \
        #     -d '
        # {
        #     "msgtype": "markdown",
        #     "markdown": {
        #         "content": "**【sisyphe-android】【'"${ANDROID_CHANNEL}"'】【'${BUILD_NUMBER}'】打包失败**"
        #     }
        # }
        # ' || true
        exit 1
#    fi
elif [ ${BUILD_CONFIG} = "iOS" ]; then
    echo "Starting build_ios.sh"
    sh -ex build_ios.sh 2>&1 | sed 's/^/[iOS] /'
    echo "Finished build_ios.sh"
#    IOS_EXIT_STATUS=${PIPESTATUS[0]}
#    export IOS_EXIT_STATUS
#    if [ $IOS_EXIT_STATUS -ne 0 ]; then
#        echo "iOS 构建失败了"
        # curl "https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=42345a07-837c-4def-8282-f9eb3afc81d9" \
        #     -H 'Content-Type: application/json' \
        #     -d '
        # {
        #     "msgtype": "markdown",
        #     "markdown": {
        #         "content": "**【sisyphe-ios】【'"${iOS_CHANNEL}"'】【'${BUILD_NUMBER}'】打包失败**"
        #     }
        # }
        # ' || true
#        exit 1
#    fi
else
    echo "未选择 BUILD_CONFIG"
    exit 1
fi
