import { AppRegistry } from 'react-native';
import Module from './js/components/Module';
import UserHome from './js/view/UserHome';
import Settings from './js/view/Settings';
import AboutUsView from './js/view/AboutUsView';

AppRegistry.registerComponent(Module.UserHome, () => UserHome);
AppRegistry.registerComponent(Module.Settings, () => Settings);
AppRegistry.registerComponent(Module.AboutUsView, () => AboutUsView);
