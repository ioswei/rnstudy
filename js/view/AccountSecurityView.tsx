import React, { useState, useEffect } from "react";
import { View, Text, SafeAreaView, StyleSheet, SectionList, StatusBar, Image, TouchableOpacity, Platform,} from 'react-native';
import ActionBarView from '../components/ActionBarView.tsx';
import Route from "../../native_modules/RouteModule.ts";
import FunctionModule from "../../native_modules/FunctionModule.ts";
import Router from "../components/Router.ts";

function getSectionsData() {
  return [
    {
        title: '实名认证',
        data: [{showName: '账号实名认证',
          detail: "",
          isGray: false
        }]
    },
    {
      title: '账号',
      data: [
        {
          showName: '修改密码',
          detail: "",
          isGray: false
        },
        {
          showName: '修改手机号',
          detail: '189899000',
          isGray: false
        },
        {
          showName: '绑定微信',
            detail: '未绑定',
            isGray: false
          },
      ]
    },
    {
      title: '安全',
      data: [
        {
          showName: '注销账号',
          detail: '',
         isGray: false
       }
      ]
    },
  ];
}

function getDetailColor(isGray: boolean): string {
  if (isGray) {
    return '#C1C1C1';
  }
  return '#333333';
}

function displayRealNameAuthenticationInfo(bind: boolean): string {
  if (Platform.OS === 'ios') {
    if (bind)  {
      return '已认证';
    }
    return '未认证';
  }
  return '未认证';
}

function displayPWDSateInfo(bind: boolean): string {
  if (Platform.OS === 'ios') {
    if (bind)  {
      return '已设置';
    }
    return '未设置';
  }
  return '未设置';
}

function displayBindSateInfo(bind: boolean): string {
  if (Platform.OS === 'ios') {
    if (bind)  {
      return '已绑定';
    }
    return '未绑定';
  }
  return '未绑定';
}


const AccountSecurityView: React.FC = () => {

  const [data, setData] = useState(getSectionsData());
  //刷新数据
  const refreshData = () => {
    //从原生获取数据
    FunctionModule.getAccountSecurityData((callback: any) => {
      data[0].data[0].detail = displayRealNameAuthenticationInfo(callback.realNameAuthenticationState == 'true');
      data[0].data[0].isGray =callback.realNameAuthenticationState != 'true';

      data[1].data[0].detail = displayPWDSateInfo(callback.passwordState == 'true');
      data[1].data[0].isGray = callback.passwordState != 'true';

      data[1].data[1].detail = displayBindSateInfo(callback.weChat == 'true');
      data[1].data[1].isGray = callback.weChat != 'true';

      if (Platform.OS === 'ios') {
        if (data[1].data.length == 3) {
          let item = {
            showName: '绑定苹果',
              detail: '未绑定',
              isGray: false
            };
          data[1].data.push(item);
        }
        data[1].data[2].detail = displayBindSateInfo(callback.apple == 'true');
        data[1].data[2].isGray = callback.apple != 'true';
      }
    });
  };
  refreshData();
  return (
        <SafeAreaView style={styles.container}>
            <ActionBarView title={'账号安全'} color={'#000'} backgroundColor={'#fff'}/>
            <SectionList style={styles.listContainer}
            sections={data}
            keyExtractor={(item, index) => item.showName}
            renderItem={({item, section}) => (
              <TouchableOpacity onPress={() => {
                if (item.showName == '账号实名认证') {
                  if (Platform.OS === 'ios') {
                    Route.navigate(Router.realName, {});
                  }
                } else if (item.showName == "修改密码") {
                  if (Platform.OS === 'ios') {
                    Route.navigate(Router.modifyPassword, {});
                  }
                } else if (item.showName == "修改手机号") {
                  if (Platform.OS === 'ios') {
                    Route.navigate(Router.modifyMobile, {});
                  }
                } else if (item.showName == "绑定微信") {
                  FunctionModule.accountSecurityBindWeChat((callback: any) => {
                    refreshData();
                  });
                } else if (item.showName == "绑定苹果") {
                  FunctionModule.accountSecurityBindApple((callback: any) => {
                    refreshData();
                   });
                } else if (item.showName == '注销账号') {
                  FunctionModule.cancelAccount();
                }
            }}>
              <View style={styles.sectionContainer}>
                    <Text style={styles.sectionTitle}>{item.showName}</Text>
                    <View style={styles.sectionRight}>
                    <Text style={[styles.sectionDetail,{color: getDetailColor(item.isGray)}]}>{item.detail}</Text>
                      <Image source={{ uri: 'ic_setting_arrow' }} style={styles.sectionArrow}/>
                    </View>
                    <View style={styles.sectionLine}></View>
                </View>
            </TouchableOpacity>

            )}
            //header
            renderSectionHeader={({section: {title}}) => (
                <View style={styles.header}>
                <Text style={styles.headerTitle}>{title}</Text>
                </View>
            )}
            //分割线
            ItemSeparatorComponent={() => <View style={{ height: 1, backgroundColor: '#F0F0F0' , marginHorizontal: 16,}} />}
            />
        </SafeAreaView>
    );
}

export default AccountSecurityView;

const styles = StyleSheet.create({
  container: {
    flex: 1,
    paddingTop: StatusBar.currentHeight,
  },
  listContainer: {
    backgroundColor: '#FAFAFA',
  },
  header: {
    backgroundColor: '#FAFAFA',
    justifyContent: 'center',
    height: 30
  },
  headerTitle: {
    fontSize: 12,
    color: '#7A7A7A',
    marginHorizontal: 16,
  },
  sectionContainer: {
    backgroundColor: '#ffffff',
    justifyContent: 'space-between',
    flexDirection: 'row',
    paddingTop: 16,
    paddingBottom: 16
  },
  sectionTitle: {
    marginHorizontal: 16,
    fontSize: 14,
    flex: 1
  },
  sectionRight: {
    marginHorizontal: 16,
    justifyContent: 'flex-end',
    alignItems: 'center',
    flexDirection: 'row'
  },
  sectionArrow: {
    width: 16,
    height: 16,
  },
  sectionDetail: {
    fontSize: 12,
    color: '#333333',
  },
  sectionLine: {
    backgroundColor: '#F0F0F0',
    paddingBottom: 0,
    height: 1
  },
});
