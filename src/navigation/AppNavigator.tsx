import React from 'react';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { NavigationContainer } from '@react-navigation/native';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import Icon from 'react-native-vector-icons/MaterialCommunityIcons';

import NetworkScreen from '../screens/NetworkScreen';
import ScannerScreen from '../screens/ScannerScreen';
import DeviceControlScreen from '../screens/DeviceControlScreen';

export type RootStackParamList = {
  MainTabs: undefined;
  Scanner: undefined;
  DeviceControl: {
    nodeUuid: string;
    nodeName: string;
    unicastAddress: number;
  };
};

export type TabParamList = {
  Network: undefined;
};

const Stack = createNativeStackNavigator<RootStackParamList>();
const Tab = createBottomTabNavigator<TabParamList>();

function MainTabs() {
  return (
    <Tab.Navigator
      screenOptions={{
        tabBarActiveTintColor: '#4A90E2',
        tabBarInactiveTintColor: '#999',
        headerShown: true,
        headerStyle: {
          backgroundColor: '#4A90E2',
        },
        headerTintColor: '#fff',
        headerTitleStyle: {
          fontWeight: 'bold',
        },
      }}>
      <Tab.Screen
        name="Network"
        component={NetworkScreen}
        options={{
          title: 'Devices',
          tabBarIcon: ({ color, size }) => (
            <Icon name="devices" size={size} color={color} />
          ),
        }}
      />
    </Tab.Navigator>
  );
}

export default function AppNavigator() {
  return (
    <NavigationContainer>
      <Stack.Navigator
        screenOptions={{
          headerStyle: {
            backgroundColor: '#4A90E2',
          },
          headerTintColor: '#fff',
          headerTitleStyle: {
            fontWeight: 'bold',
          },
        }}>
        <Stack.Screen
          name="MainTabs"
          component={MainTabs}
          options={{ headerShown: false }}
        />
        <Stack.Screen
          name="Scanner"
          component={ScannerScreen}
          options={{ title: 'Scan for Devices' }}
        />
        <Stack.Screen
          name="DeviceControl"
          component={DeviceControlScreen}
          options={({ route }) => ({ title: route.params.nodeName })}
        />
      </Stack.Navigator>
    </NavigationContainer>
  );
}

