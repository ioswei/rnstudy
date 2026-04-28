import React from 'react';
import {
  FlatList,
  SafeAreaView,
  StyleSheet,
  Text,
  View,
  Image,
  TouchableOpacity,
} from 'react-native';

import ActionBarView from '../components/ActionBarView.tsx';
import RouteInterface from '../../native_modules/RouteModule.ts';
import Router from '../components/Router.ts';
import FunctionInterface from '../../native_modules/FunctionModule.ts';
import ProtocolType from '../components/ProtocolType.ts';

type ItemEntity = {
  id: string,
  title: string,
  describe: string,
  rightIcon: NodeRequire,
  route: string,
}

type HelpFeedBackViewModel = {
  itemList: ItemEntity[],
}

const viewModel: HelpFeedBackViewModel = {
  itemList: [
    { id: '0', title: '常见问题', describe: '', rightIcon: require('../resource/drawable/arrow_right_default.png'), route: Router.webContainer },
    { id: '1', title: '意见反馈', describe: '', rightIcon: require('../resource/drawable/arrow_right_default.png'), route: Router.feedback },
    { id: '2', title: '联系客服', describe: '023-63256028', rightIcon: require('../resource/drawable/arrow_right_default.png'), route: '' },
  ],
};



// 列表item内容组件
const Item: React.FC<ItemEntity> = (itemEntity: ItemEntity) => {

  // 点击事件回调
  const onPress = () => {
    if (itemEntity.id === '0') {
      FunctionInterface.getH5Protocol(ProtocolType.LogoutProtocol, (url) => {
        RouteInterface.navigate(itemEntity.route, {
          title: itemEntity.title,
          url: encodeURIComponent(url),
        });
      });
    } else if (itemEntity.id === '1') {
      RouteInterface.navigate(itemEntity.route, {});
    } else if (itemEntity.id === '2') {
      FunctionInterface.call(itemEntity.describe);
    }
  };

  return (
    <TouchableOpacity onPress={onPress}>
      <View style={styles.sectionContainer}>
        <Text style={styles.itemTitle}>
          {itemEntity.title}
        </Text>
        <Text style={styles.itemDescribe}>
          {itemEntity.describe}
        </Text>
        <Image source={itemEntity.rightIcon as any} style={styles.itemIcon} />
      </View>
    </TouchableOpacity>
  );
};

// 分隔符组件
const ItemSeparator = () => (
  <View style={{ height: 0.5, backgroundColor: '#F0F0F0', marginHorizontal: 16 }} />
);

// 组件内容
function HelpFeedBackView(): React.JSX.Element {

  const backgroundStyle = {
    backgroundColor: '#FFFFFF',
    marginTop: 8,
  };

  return (
    <View>
      <SafeAreaView>
        <ActionBarView title={'关于我们'} color={'#000'} backgroundColor={'#fff'} />
        <FlatList
          ItemSeparatorComponent={ItemSeparator}
          style={backgroundStyle}
          data={viewModel.itemList}
          renderItem={({ item }) =>
            <Item {...item} />
          }
          keyExtractor={item => item.id}
        />
      </SafeAreaView>
    </View>
  );
}

const styles = StyleSheet.create({
  sectionContainer: {
    paddingHorizontal: 16,
    height: 62,
    flexDirection: 'row',
    alignItems: 'center',
  },
  sectionTitle: {
    fontSize: 14,
    fontWeight: '600',
  },
  itemTitle: {
    fontSize: 14,
    color: '#000000',
    flex: 1,
  },
  itemDescribe: {
    fontSize: 14,
    paddingEnd: 8,
  },
  itemIcon: {
    width: 20,
    height: 20,
    tintColor: '#333',
  },
});

export default HelpFeedBackView;
