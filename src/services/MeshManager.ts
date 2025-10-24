import { NativeModules, NativeEventEmitter, EmitterSubscription } from 'react-native';

const { MeshProvisioning } = NativeModules;
const meshEventEmitter = new NativeEventEmitter(MeshProvisioning);

export interface MeshNetwork {
  uuid: string;
  name: string;
  provisionedNodesCount: number;
}

export interface ProvisionedNode {
  uuid: string;
  name: string;
  unicastAddress: number;
  configured: boolean;
}

export interface ScanResult {
  success: boolean;
  message?: string;
  devicesFound: number;
  devices?: Array<{
    uuid: string;
    name: string;
    rssi: number;
    address: string;
  }>;
}

class MeshManager {
  private eventListeners: EmitterSubscription[] = [];

  // Network Management
  async createMeshNetwork(): Promise<MeshNetwork> {
    return await MeshProvisioning.createMeshNetwork();
  }

  async getMeshNetwork(): Promise<MeshNetwork> {
    return await MeshProvisioning.getMeshNetwork();
  }

  async exportMeshNetwork(): Promise<string> {
    return await MeshProvisioning.exportMeshNetwork();
  }

  async importMeshNetwork(networkData: string): Promise<boolean> {
    return await MeshProvisioning.importMeshNetwork(networkData);
  }

  // Device Scanning and Provisioning
  async scanForUnprovisionedDevices(): Promise<ScanResult> {
    return await MeshProvisioning.scanForUnprovisionedDevices();
  }

  async connectAndProvisionDevice(deviceAddress: string, deviceName: string): Promise<any> {
    return await MeshProvisioning.connectAndProvisionDevice(deviceAddress, deviceName);
  }

  async identifyNode(deviceUuid: string): Promise<boolean> {
    return await MeshProvisioning.identifyNode(deviceUuid);
  }

  async startProvisioning(deviceUuid: string): Promise<boolean> {
    return await MeshProvisioning.startProvisioning(deviceUuid);
  }

  // Node Management
  async getProvisionedNodes(): Promise<ProvisionedNode[]> {
    return await MeshProvisioning.getProvisionedNodes();
  }

  // Event Listeners
  addProvisioningStateListener(callback: (event: any) => void): EmitterSubscription {
    const subscription = meshEventEmitter.addListener('onProvisioningStateChanged', callback);
    this.eventListeners.push(subscription);
    return subscription;
  }

  addProvisioningCompletedListener(callback: (event: any) => void): EmitterSubscription {
    const subscription = meshEventEmitter.addListener('onProvisioningCompleted', callback);
    this.eventListeners.push(subscription);
    return subscription;
  }

  addProvisioningFailedListener(callback: (event: any) => void): EmitterSubscription {
    const subscription = meshEventEmitter.addListener('onProvisioningFailed', callback);
    this.eventListeners.push(subscription);
    return subscription;
  }

  addNetworkLoadedListener(callback: (event: any) => void): EmitterSubscription {
    const subscription = meshEventEmitter.addListener('onNetworkLoaded', callback);
    this.eventListeners.push(subscription);
    return subscription;
  }

  addMessageReceivedListener(callback: (event: any) => void): EmitterSubscription {
    const subscription = meshEventEmitter.addListener('onMeshMessageReceived', callback);
    this.eventListeners.push(subscription);
    return subscription;
  }

  // Generic listener for any event
  addListener(eventName: string, callback: (event: any) => void): EmitterSubscription {
    const subscription = meshEventEmitter.addListener(eventName, callback);
    this.eventListeners.push(subscription);
    return subscription;
  }

  removeListener(subscription: EmitterSubscription): void {
    subscription.remove();
    this.eventListeners = this.eventListeners.filter(s => s !== subscription);
  }

  removeAllListeners(): void {
    this.eventListeners.forEach(subscription => subscription.remove());
    this.eventListeners = [];
  }
}

export default new MeshManager();

