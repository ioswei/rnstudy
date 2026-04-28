#!/bin/sh

#  build_info.sh
#  SISYPHE
#
#  Created by LuoHuanyu on 2024/7/4.
#  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.

# 如果当前不是Debug或者Test模式，则不执行脚本
if [ "${CONFIGURATION}" != "Debug" ] && [ "${CONFIGURATION}" != "Test" ]; then
exit 0
fi

# 获取Git版本、分支、标签和构建时间
git_commit=$(git log -1 --format="%h")
git_branch=$(git symbolic-ref --short -q HEAD)
git_tag=$(git describe --tags --exact-match 2>/dev/null)
# 获取最近10条git提交记录，不要hash，只要提交信息和作者
git_log=$(git log -10 --pretty=format:"%s - %an" --no-merges)
# 获取本地没提交的更改文件信息
git_status=$(git status --porcelain)
# 获取macOS版本，xcode版本，mac名称
macos_version=$(sw_vers -productVersion)
xcode_version=$(xcodebuild -version | head -n 1)
mac_name=$(scutil --get ComputerName)

build_time=$(date +"%Y.%m.%d %H:%M")
git_branch_or_tag="${git_branch:-${git_tag}}"

# 安全地转义变量以用于PlistBuddy命令
escaped_git_branch_or_tag=$(printf "%q" "$git_branch_or_tag")
escaped_git_commit=$(printf "%q" "$git_commit")
escaped_build_time=$(printf "%q" "$build_time")

info_plist="${SRCROOT}/SISYPHE/Resources/Build.plist"

# 使用转义后的变量更新Info.plist
/usr/libexec/PlistBuddy -c "Add :gitBranch string $escaped_git_branch_or_tag" "$info_plist" || /usr/libexec/PlistBuddy -c "Set :gitBranch $escaped_git_branch_or_tag" "$info_plist"
/usr/libexec/PlistBuddy -c "Add :gitCommit string $escaped_git_commit" "$info_plist" || /usr/libexec/PlistBuddy -c "Set :gitCommit $escaped_git_commit" "$info_plist"
/usr/libexec/PlistBuddy -c "Add :buildTime string $escaped_build_time" "$info_plist" || /usr/libexec/PlistBuddy -c "Set :buildTime $escaped_build_time" "$info_plist"
# 最近三条git提交记录
/usr/libexec/PlistBuddy -c "Add :gitLog string $git_log" "$info_plist" || /usr/libexec/PlistBuddy -c "Set :gitLog $git_log" "$info_plist"
# 本地没提交的更改文件信息
/usr/libexec/PlistBuddy -c "Add :gitStatus string $git_status" "$info_plist" || /usr/libexec/PlistBuddy -c "Set :gitStatus $git_status" "$info_plist"
# 更细其他信息
/usr/libexec/PlistBuddy -c "Add :macOS string $macos_version" "$info_plist" || /usr/libexec/PlistBuddy -c "Set :macOS $macos_version" "$info_plist"
/usr/libexec/PlistBuddy -c "Add :xcode string $xcode_version" "$info_plist" || /usr/libexec/PlistBuddy -c "Set :xcode $xcode_version" "$info_plist"
/usr/libexec/PlistBuddy -c "Add :macName string $mac_name" "$info_plist" || /usr/libexec/PlistBuddy -c "Set :macName $mac_name" "$info_plist"

cp "$info_plist" "${BUILT_PRODUCTS_DIR}/${EXECUTABLE_FOLDER_PATH}/Build.plist"
