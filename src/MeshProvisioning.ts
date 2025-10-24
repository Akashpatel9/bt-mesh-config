import { NativeModules, NativeEventEmitter, EmitterSubscription } from 'react-native';
import type {
  MeshNetwork,
  ProvisionedNode,
  ProvisioningStateListener,
  ProvisioningFailedListener,
  ProvisioningCompletedListener,
  NetworkLoadedListener,
  NetworkUpdatedListener,
  MeshMessageSentListener,
  MeshMessageReceivedListener,
} from './types';

const { MeshProvisioning: MeshProvisioningNative } = NativeModules;

if (!MeshProvisioningNative) {
  throw new Error(
    'MeshProvisioning native module is not available. Make sure you have linked the native module correctly.'
  );
}

const meshProvisioningEmitter = new NativeEventEmitter(MeshProvisioningNative);

class MeshProvisioningManager {
  private eventSubscriptions: Map<string, EmitterSubscription> = new Map();

  /**
   * Create a new mesh network
   */
  async createMeshNetwork(): Promise<MeshNetwork> {
    return await MeshProvisioningNative.createMeshNetwork();
  }

  /**
   * Get the current mesh network
   */
  async getMeshNetwork(): Promise<MeshNetwork> {
    return await MeshProvisioningNative.getMeshNetwork();
  }

  /**
   * Scan for unprovisioned devices
   */
  async scanForUnprovisionedDevices(): Promise<boolean> {
    return await MeshProvisioningNative.scanForUnprovisionedDevices();
  }

  /**
   * Identify a node before provisioning (attention timer)
   */
  async identifyNode(deviceUuid: string): Promise<boolean> {
    return await MeshProvisioningNative.identifyNode(deviceUuid);
  }

  /**
   * Start provisioning process for a device
   */
  async startProvisioning(deviceUuid: string): Promise<boolean> {
    return await MeshProvisioningNative.startProvisioning(deviceUuid);
  }

  /**
   * Get all provisioned nodes in the network
   */
  async getProvisionedNodes(): Promise<ProvisionedNode[]> {
    return await MeshProvisioningNative.getProvisionedNodes();
  }

  /**
   * Export mesh network to JSON string
   */
  async exportMeshNetwork(): Promise<string> {
    return await MeshProvisioningNative.exportMeshNetwork();
  }

  /**
   * Import mesh network from JSON string
   */
  async importMeshNetwork(networkData: string): Promise<boolean> {
    return await MeshProvisioningNative.importMeshNetwork(networkData);
  }

  // Event Listeners

  /**
   * Listen to provisioning state changes
   */
  addProvisioningStateListener(listener: ProvisioningStateListener): EmitterSubscription {
    const subscription = meshProvisioningEmitter.addListener(
      'onProvisioningStateChanged',
      listener
    );
    this.eventSubscriptions.set('onProvisioningStateChanged', subscription);
    return subscription;
  }

  /**
   * Listen to provisioning failures
   */
  addProvisioningFailedListener(listener: ProvisioningFailedListener): EmitterSubscription {
    const subscription = meshProvisioningEmitter.addListener(
      'onProvisioningFailed',
      listener
    );
    this.eventSubscriptions.set('onProvisioningFailed', subscription);
    return subscription;
  }

  /**
   * Listen to provisioning completion
   */
  addProvisioningCompletedListener(
    listener: ProvisioningCompletedListener
  ): EmitterSubscription {
    const subscription = meshProvisioningEmitter.addListener(
      'onProvisioningCompleted',
      listener
    );
    this.eventSubscriptions.set('onProvisioningCompleted', subscription);
    return subscription;
  }

  /**
   * Listen to network loaded event
   */
  addNetworkLoadedListener(listener: NetworkLoadedListener): EmitterSubscription {
    const subscription = meshProvisioningEmitter.addListener('onNetworkLoaded', listener);
    this.eventSubscriptions.set('onNetworkLoaded', subscription);
    return subscription;
  }

  /**
   * Listen to network updated event
   */
  addNetworkUpdatedListener(listener: NetworkUpdatedListener): EmitterSubscription {
    const subscription = meshProvisioningEmitter.addListener('onNetworkUpdated', listener);
    this.eventSubscriptions.set('onNetworkUpdated', subscription);
    return subscription;
  }

  /**
   * Listen to mesh message sent event
   */
  addMeshMessageSentListener(listener: MeshMessageSentListener): EmitterSubscription {
    const subscription = meshProvisioningEmitter.addListener('onMeshMessageSent', listener);
    this.eventSubscriptions.set('onMeshMessageSent', subscription);
    return subscription;
  }

  /**
   * Listen to mesh message received event
   */
  addMeshMessageReceivedListener(listener: MeshMessageReceivedListener): EmitterSubscription {
    const subscription = meshProvisioningEmitter.addListener(
      'onMeshMessageReceived',
      listener
    );
    this.eventSubscriptions.set('onMeshMessageReceived', subscription);
    return subscription;
  }

  /**
   * Remove a specific event listener
   */
  removeListener(subscription: EmitterSubscription): void {
    subscription.remove();
  }

  /**
   * Remove all event listeners
   */
  removeAllListeners(): void {
    this.eventSubscriptions.forEach((subscription) => {
      subscription.remove();
    });
    this.eventSubscriptions.clear();
  }
}

export default new MeshProvisioningManager();

