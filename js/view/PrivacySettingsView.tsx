import React, { useState, useEffect } from "react";
import { View, Text, SafeAreaView, StyleSheet , StatusBar, Image, TouchableOpacity, SectionList} from 'react-native';
import ActionBarView from '../components/ActionBarView.tsx';

const PrivacySettingsView: React.FC = () => {

    return (
        <SafeAreaView style={styles.container}>
            <ActionBarView title={'隐私设置'} color={'#000'} backgroundColor={'#fff'}/>
            {/* <SectionList style={styles.listContainer}
            sections={data}
            keyExtractor={(item, index) => item.showName}
            renderItem={({item, section}) => (
            <TouchableOpacity onPress={() => {
               
            }}>
                <View style={styles.sectionContainer}>
                    <Text style={styles.sectionTitle}>{item.showName}</Text>
                    <View style={styles.sectionRight}>
                    <Text style={[styles.sectionDetail]}>{item.detail}</Text>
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
            /> */}
        </SafeAreaView>
    );
}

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


export default PrivacySettingsView;
