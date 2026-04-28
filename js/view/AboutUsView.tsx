import React, { useEffect, useState } from 'react';
import { FlatList, Image, Platform, SafeAreaView, StyleSheet, Text, TouchableOpacity, View } from 'react-native';
// import ActionBarView from '../components/ActionBarView.tsx';
import RouteInterface from '../../native_modules/RouteModule.ts';
import RouteModule from '../../native_modules/RouteModule.ts';
import FunctionInterface from '../../native_modules/FunctionModule.ts';
import FunctionModule from '../../native_modules/FunctionModule.ts';
import Router from '../components/Router.ts';
import ProtocolType from '../components/ProtocolType.ts';
import Http from '../network/http/Http.ts';
import { CheckUpdateResponse } from '../network/response/CheckUpdateResponse.ts';
import Api from '../network/api/system/Api.ts';
import Module from '../components/Module.ts';
import ActionBarView from "../components/ActionBarView.tsx";

type ItemType = {
    id: string;
    title: string;
    icon: string;
    route: string,
    protocolType?: string,
}

type AboutUsViewModelType = {
    itemNameList: ItemType[];
    recordNumber: string,
    copyrightNumber: string,
    ascription: string,
};

const AboutUsViewModel: AboutUsViewModelType = {
    itemNameList: [
        {
            id: '0',
            title: '用户协议',
            icon: '',
            route: Router.webContainer,
            protocolType: ProtocolType.UserProtocol,
        },
        { id: '1', title: '隐私政策', icon: '', route: Router.webContainer, protocolType: ProtocolType.UserPrivacy },
        {
            id: '2',
            title: '第三方共享信息清单',
            icon: '',
            route: Router.webContainer,
            protocolType: ProtocolType.ThirdSdk,
        },
        {
            id: '3',
            title: '收集个人信息清单',
            icon: '',
            route: Router.webContainer,
            protocolType: ProtocolType.PersonSdk,
        },
        {
            id: '4',
            title: '账号注销须知',
            icon: '',
            route: Router.webContainer,
            protocolType: ProtocolType.LogoutProtocol,
        },
        { id: '5', title: '社区公约', icon: '', route: Router.webContainer, protocolType: ProtocolType.Community },
        { id: '6', title: '公司证照', icon: '', route: Router.license },
        { id: '7', title: '检查更新', icon: '', route: '' },
    ],
    recordNumber: 'ICP备案号：渝ICP备20001350号-2A',
    copyrightNumber: 'Copyright©2019-2024',
    ascription: '重庆西西弗网络有限公司 版权所有',
};

const getVersion = async (): Promise<string> => {
    return new Promise((res, _) => {
        FunctionInterface.getVersion((version) => {
            res(version);
        });
    });
};

const checkUpdateResponse = async (version: string, platform: number) => Http.get<CheckUpdateResponse>(Api.checkVersion, {
    'versionNo': version,
    'platform': platform,
});

const Item: React.FC<ItemType> = (itemType: ItemType) => {

    const handlePress = async () => {
        if (itemType.protocolType != null) {
            FunctionInterface.getH5Protocol(itemType.protocolType, (url) => {
                RouteInterface.navigate(itemType.route, {
                    title: itemType.title,
                    url: encodeURIComponent(url),
                });
            });
        } else {
            if (itemType.route) {
                RouteInterface.navigate(itemType.route, {});
            } else {
                let platform: number;
                if (Platform.OS === 'ios') {
                    platform = 1;
                } else {
                    platform = 2;
                }
                const version = await getVersion();
                const result = await checkUpdateResponse(version, platform);
                FunctionModule.openUpdateDialog(JSON.stringify(result));
            }
        }
    };

    return (
        <TouchableOpacity onPress={handlePress}>
            <View style={styles.item}>
                <Text style={styles.itemText}>{itemType.title}</Text>
                {itemType.icon === '' ?
                    <Image source={require('../resource/drawable/arrow_right_default.png')} style={styles.itemIcon} /> :
                    <Text style={styles.itemIconText}>{itemType.icon}</Text>}
            </View>
        </TouchableOpacity>
    );
};

const AboutUsView: React.FC = () => {
    const [data, setData] = useState<AboutUsViewModelType>(AboutUsViewModel);

    const updateIcon = (version: string) => {
        setData(prevData => {
            const next = {
                ...prevData,
            };
            const targetIndex = prevData.itemNameList.findIndex(item => item.id === '7');
            next.itemNameList[targetIndex].icon = version;
            return next;
        });
    };

    useEffect(() => {
        FunctionInterface.getVersion((version) => {
            updateIcon(version);
        });
        return () => {

        };
    }, []);

    return (
        <View style={styles.root}>
            <SafeAreaView style={styles.container}>
                <View style={{
                    backgroundColor: '#f0f0f0',
                }} />

                <ActionBarView title={'关于我们'} color={'#000'} backgroundColor={'#fff'} />


                <TouchableOpacity onPress={() => {
                    RouteModule.push(Module.HelpFeedBack, null);
                }}>
                    <View style={{ width: '100%', alignItems: 'center' }}>
                        <Image source={require('../resource/drawable/about_logo.webp')}
                            style={styles.logo} />
                    </View>
                </TouchableOpacity>

                <FlatList
                    style={styles.scrollView}
                    data={data.itemNameList}
                    renderItem={({ item }) =>
                        <Item {...item} />
                    }
                    keyExtractor={item => item.id} />

                <View style={{ flexDirection: 'column' }}>
                    <TouchableOpacity onPress={() => {
                        RouteInterface.navigate(Router.webContainer, {
                            title: 'ICP/IP地址/域名信息备案管理系统',
                            url: encodeURIComponent('https://beian.miit.gov.cn/'),
                        });
                    }}>
                        <View style={{ flexDirection: 'row', justifyContent: 'center' }}>
                            <Text
                                style={[styles.extraTitle]}>{data.recordNumber}</Text>
                            <Image source={require('../resource/drawable/arrow_right_default.png')}
                                style={{
                                    width: 12,
                                    height: 12,
                                    justifyContent: 'center',
                                    marginTop: 1.1,
                                    marginStart: 2,
                                    tintColor: '#7a7a7a',
                                }} />
                        </View>
                    </TouchableOpacity>

                    <Text style={styles.extraTitle}>{data.copyrightNumber}</Text>
                    <Text style={[styles.extraTitle, { marginBottom: 12 }]}>{data.ascription}</Text>
                </View>
            </SafeAreaView>
        </View>
    );
};

const styles = StyleSheet.create(
    {
        root: {
            flex: 1,
            flexDirection: 'column',
            backgroundColor: '#f0f0f0',
        },
        container: {
            flex: 1,
        },
        scrollView: {
            flex: 1,
        },
        logo: {
            width: 96,
            height: 96,
            backgroundColor: '#046626',
            marginVertical: 20,
            borderRadius: 999,
        },
        item: {
            flex: 1,
            flexDirection: 'row',
            height: 56,
            alignItems: 'center',
            backgroundColor: 'white',
            marginBottom: 1,
            paddingHorizontal: 16,
        },
        itemText: {
            flex: 1,
            fontSize: 13,
            color: '#000',
        },
        itemIcon: {
            width: 20,
            height: 20,
            tintColor: '#333',
        },
        itemIconText: {
            fontSize: 12,
            color: '#333',
        },
        extraTitle: {
            textAlign: 'center',
            fontSize: 11,
            color: '#7a7a7a',
            marginBottom: 6,
        },
    }
);

export default AboutUsView;
