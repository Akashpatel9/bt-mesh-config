package com.rnproject.meshprovisioning

import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.util.Log
import com.facebook.react.bridge.*
import com.facebook.react.modules.core.DeviceEventManagerModule
import no.nordicsemi.android.mesh.*
import no.nordicsemi.android.mesh.provisionerstates.ProvisioningState
import no.nordicsemi.android.mesh.provisionerstates.UnprovisionedMeshNode
import no.nordicsemi.android.mesh.transport.ControlMessage
import no.nordicsemi.android.mesh.transport.MeshMessage
import no.nordicsemi.android.mesh.transport.ProvisionedMeshNode
import java.util.*

class MeshProvisioningModule(reactContext: ReactApplicationContext) : 
    ReactContextBaseJavaModule(reactContext), 
    MeshProvisioningStatusCallbacks,
    MeshStatusCallbacks,
    MeshManagerCallbacks {

    private val TAG = "MeshProvisioningModule"
    private var meshManagerApi: MeshManagerApi? = null
    private var meshNetwork: MeshNetwork? = null
    private var networkCreationPromise: Promise? = null
    
    // BLE Scanner
    private var bluetoothLeScanner: BluetoothLeScanner? = null
    private var isScanning = false
    private val scannedDevices = mutableMapOf<String, WritableMap>()
    private var scanPromise: Promise? = null
    
    companion object {
        // Mesh Provisioning Service UUID
        val MESH_PROVISIONING_UUID: UUID = UUID.fromString("00001827-0000-1000-8000-00805F9B34FB")
        // Mesh Proxy Service UUID  
        val MESH_PROXY_UUID: UUID = UUID.fromString("00001828-0000-1000-8000-00805F9B34FB")
        private const val SCAN_DURATION = 10000L // 10 seconds
    }
    
    override fun getName(): String {
        return "MeshProvisioning"
    }

    // Required for NativeEventEmitter - DO NOT REMOVE
    @ReactMethod
    fun addListener(eventName: String?) {
        // Keep: Required for RN built-in Event Emitter Calls
    }

    @ReactMethod
    fun removeListeners(count: Int?) {
        // Keep: Required for RN built-in Event Emitter Calls
    }

    init {
        // Don't initialize in constructor - will be initialized on first use
    }

    private fun ensureMeshManagerInitialized() {
        if (meshManagerApi == null) {
            try {
                Log.d(TAG, "Initializing MeshManagerApi...")
                meshManagerApi = MeshManagerApi(reactApplicationContext)
                meshManagerApi?.setMeshManagerCallbacks(this)
                meshManagerApi?.setProvisioningStatusCallbacks(this)
                meshManagerApi?.setMeshStatusCallbacks(this)
                
                // Ensure default Project and Place exist
                ensureDefaultProjectAndPlace()
                
                // Try to load existing network (will fail silently if none exists)
                try {
                    meshManagerApi?.loadMeshNetwork()
                } catch (e: Exception) {
                    Log.d(TAG, "No existing network found (this is normal on first run)")
                }
                
                Log.d(TAG, "MeshManagerApi initialized successfully")
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing mesh manager: ${e.message}", e)
                throw e
            }
        }
    }
    
    private fun ensureDefaultProjectAndPlace() {
        try {
            // Check if default project exists
            var project = meshManagerApi?.getProjectExistByName("Default Project")
            if (project == null) {
                Log.d(TAG, "Creating default project...")
                // Project(projectId, projectName, projectImage)
                project = Project(1, "Default Project", "")
                meshManagerApi?.insertProject(project!!)
            }
            
            // Check if default place exists
            var place = meshManagerApi?.getPlaceExistByName("Default Place", project?.projectId ?: 1)
            if (place == null) {
                Log.d(TAG, "Creating default place...")
                // Place(placeId, placeName, passPhrase, memoryRetention, placeImage, projectId)
                place = Place(1, "Default Place", "", 0, "", project?.projectId ?: 1)
                meshManagerApi?.insertPlace(place!!)
            }
            
            Log.d(TAG, "Default project and place ready")
        } catch (e: Exception) {
            Log.e(TAG, "Error ensuring default project/place: ${e.message}", e)
        }
    }

    @ReactMethod
    fun createMeshNetwork(promise: Promise) {
        try {
            ensureMeshManagerInitialized()
            
            meshNetwork = meshManagerApi?.meshNetwork
            
            // If network already exists, return it
            if (meshNetwork != null) {
                val result = Arguments.createMap()
                result.putString("uuid", meshNetwork?.meshUUID)
                result.putString("name", meshNetwork?.meshName ?: "Mesh Network")
                Log.d(TAG, "Mesh network already exists: ${meshNetwork?.meshUUID}")
                promise.resolve(result)
                return
            }
            
            // Create a new mesh network with the default place
            Log.d(TAG, "Creating new mesh network...")
            
            // Get the default place
            val place = meshManagerApi?.getPlaceExistByName("Default Place", 1)
            if (place != null) {
                // This will create a new network and trigger onNetworkLoaded callback
                networkCreationPromise = promise
                meshManagerApi?.createMeshNetwork(place)
            } else {
                promise.reject("ERROR", "Default place not found")
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error creating mesh network: ${e.message}", e)
            promise.reject("ERROR", "Failed to create mesh network: ${e.message}", e)
            networkCreationPromise = null
        }
    }

    @ReactMethod
    fun getMeshNetwork(promise: Promise) {
        try {
            ensureMeshManagerInitialized()
            
            meshNetwork = meshManagerApi?.meshNetwork
            if (meshNetwork != null) {
                val result = Arguments.createMap()
                result.putString("uuid", meshNetwork?.meshUUID)
                result.putString("name", meshNetwork?.meshName)
                result.putInt("provisionedNodesCount", meshNetwork?.nodes?.size ?: 0)
                promise.resolve(result)
            } else {
                promise.reject("ERROR", "No mesh network available")
            }
        } catch (e: Exception) {
            promise.reject("ERROR", e.message, e)
        }
    }

    @ReactMethod
    fun scanForUnprovisionedDevices(promise: Promise) {
        try {
            ensureMeshManagerInitialized()
            
            if (isScanning) {
                promise.reject("ERROR", "Scan already in progress")
                return
            }
            
            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
            if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
                promise.reject("ERROR", "Bluetooth is not enabled")
                return
            }
            
            bluetoothLeScanner = bluetoothAdapter.bluetoothLeScanner
            if (bluetoothLeScanner == null) {
                promise.reject("ERROR", "BLE scanner not available")
                return
            }
            
            scanPromise = promise
            scannedDevices.clear()
            
            // Start scanning
            startBleScan()
            
            // Stop scanning after duration
            Handler(Looper.getMainLooper()).postDelayed({
                stopBleScan()
            }, SCAN_DURATION)
            
        } catch (e: Exception) {
            Log.e(TAG, "Error in scanForUnprovisionedDevices: ${e.message}", e)
            promise.reject("ERROR", e.message, e)
            isScanning = false
        }
    }
    
    private fun startBleScan() {
        try {
            isScanning = true
            Log.d(TAG, "Starting BLE scan for mesh provisioning devices...")
            
            // Create scan filter for Mesh Provisioning Service
            val scanFilter = ScanFilter.Builder()
                .setServiceUuid(ParcelUuid(MESH_PROVISIONING_UUID))
                .build()
            
            val scanSettings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()
            
            bluetoothLeScanner?.startScan(
                listOf(scanFilter),
                scanSettings,
                scanCallback
            )
            
            Log.d(TAG, "BLE scan started successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting BLE scan: ${e.message}", e)
            isScanning = false
            scanPromise?.reject("ERROR", "Failed to start BLE scan: ${e.message}")
            scanPromise = null
        }
    }
    
    private fun stopBleScan() {
        try {
            if (isScanning) {
                Log.d(TAG, "Stopping BLE scan...")
                bluetoothLeScanner?.stopScan(scanCallback)
                isScanning = false
                
                // Return results
                val devicesArray = Arguments.createArray()
                scannedDevices.values.forEach { device ->
                    devicesArray.pushMap(device)
                }
                
                val result = Arguments.createMap()
                result.putBoolean("success", true)
                result.putString("message", "Scan completed")
                result.putInt("devicesFound", scannedDevices.size)
                result.putArray("devices", devicesArray)
                
                Log.d(TAG, "Scan completed. Found ${scannedDevices.size} devices")
                scanPromise?.resolve(result)
                scanPromise = null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping BLE scan: ${e.message}", e)
        }
    }
    
    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            try {
                val device = result.device
                val deviceAddress = device.address
                
                // Skip if already found
                if (scannedDevices.containsKey(deviceAddress)) {
                    return
                }
                
                val deviceName = result.scanRecord?.deviceName ?: device.name ?: "Unknown Device"
                val rssi = result.rssi
                
                Log.d(TAG, "Found device: $deviceName ($deviceAddress) RSSI: $rssi")
                
                // Create device info
                val deviceInfo = Arguments.createMap()
                deviceInfo.putString("address", deviceAddress)
                deviceInfo.putString("name", deviceName)
                deviceInfo.putInt("rssi", rssi)
                deviceInfo.putString("uuid", deviceAddress) // Use address as UUID for now
                
                scannedDevices[deviceAddress] = deviceInfo
                
                // Emit event for real-time updates
                val eventData = Arguments.createMap()
                eventData.putMap("device", deviceInfo)
                sendEvent("onDeviceDiscovered", eventData)
                
            } catch (e: Exception) {
                Log.e(TAG, "Error processing scan result: ${e.message}", e)
            }
        }
        
        override fun onBatchScanResults(results: MutableList<ScanResult>) {
            results.forEach { result ->
                onScanResult(ScanSettings.CALLBACK_TYPE_ALL_MATCHES, result)
            }
        }
        
        override fun onScanFailed(errorCode: Int) {
            Log.e(TAG, "BLE scan failed with error code: $errorCode")
            isScanning = false
            scanPromise?.reject("ERROR", "BLE scan failed with error code: $errorCode")
            scanPromise = null
        }
    }

    @ReactMethod
    fun identifyNode(deviceUuid: String, promise: Promise) {
        try {
            ensureMeshManagerInitialized()
            
            val uuid = UUID.fromString(deviceUuid)
            meshManagerApi?.identifyNode(uuid)
            promise.resolve(true)
        } catch (e: Exception) {
            promise.reject("ERROR", e.message, e)
        }
    }

    @ReactMethod
    fun startProvisioning(deviceUuid: String, promise: Promise) {
        try {
            ensureMeshManagerInitialized()
            
            // Get unprovisioned node from mesh manager
            // This is a simplified version - you'll need to track unprovisioned nodes
            promise.resolve(true)
        } catch (e: Exception) {
            promise.reject("ERROR", e.message, e)
        }
    }

    @ReactMethod
    fun getProvisionedNodes(promise: Promise) {
        try {
            ensureMeshManagerInitialized()
            
            meshNetwork = meshManagerApi?.meshNetwork
            val nodes = meshNetwork?.nodes
            val nodesArray = Arguments.createArray()
            
            nodes?.forEach { node ->
                val nodeMap = Arguments.createMap()
                nodeMap.putString("uuid", node.uuid)
                nodeMap.putString("name", node.nodeName)
                nodeMap.putInt("unicastAddress", node.unicastAddress)
                nodeMap.putBoolean("configured", node.isConfigured)
                nodesArray.pushMap(nodeMap)
            }
            
            promise.resolve(nodesArray)
        } catch (e: Exception) {
            promise.reject("ERROR", e.message, e)
        }
    }

    @ReactMethod
    fun exportMeshNetwork(promise: Promise) {
        try {
            ensureMeshManagerInitialized()
            
            val exportedData = meshManagerApi?.exportMeshNetwork()
            if (exportedData != null) {
                promise.resolve(exportedData)
            } else {
                promise.reject("ERROR", "Failed to export network")
            }
        } catch (e: Exception) {
            promise.reject("ERROR", e.message, e)
        }
    }

    @ReactMethod
    fun importMeshNetwork(networkData: String, promise: Promise) {
        try {
            ensureMeshManagerInitialized()
            
            meshManagerApi?.importMeshNetworkJson(networkData)
            promise.resolve(true)
        } catch (e: Exception) {
            promise.reject("ERROR", e.message, e)
        }
    }

    private fun sendEvent(eventName: String, params: WritableMap?) {
        reactApplicationContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit(eventName, params)
    }

    // MeshProvisioningStatusCallbacks implementation
    override fun onProvisioningStateChanged(
        meshNode: UnprovisionedMeshNode?,
        state: ProvisioningState.States?,
        data: ByteArray?
    ) {
        val params = Arguments.createMap()
        params.putString("state", state?.name)
        params.putString("deviceUuid", meshNode?.deviceUuid?.toString())
        sendEvent("onProvisioningStateChanged", params)
    }

    override fun onProvisioningFailed(
        meshNode: UnprovisionedMeshNode?,
        state: ProvisioningState.States?,
        data: ByteArray?
    ) {
        val params = Arguments.createMap()
        params.putString("state", state?.name)
        params.putString("deviceUuid", meshNode?.deviceUuid?.toString())
        sendEvent("onProvisioningFailed", params)
    }

    override fun onProvisioningCompleted(
        meshNode: ProvisionedMeshNode?,
        state: ProvisioningState.States?,
        data: ByteArray?
    ) {
        val params = Arguments.createMap()
        params.putString("state", state?.name)
        params.putString("uuid", meshNode?.uuid)
        params.putString("name", meshNode?.nodeName)
        params.putInt("unicastAddress", meshNode?.unicastAddress ?: 0)
        sendEvent("onProvisioningCompleted", params)
    }

    // MeshStatusCallbacks implementation
    override fun onTransactionFailed(dst: Int, hasIncompleteTimerExpired: Boolean) {
        val params = Arguments.createMap()
        params.putInt("destination", dst)
        params.putBoolean("hasIncompleteTimerExpired", hasIncompleteTimerExpired)
        sendEvent("onTransactionFailed", params)
    }

    override fun onUnknownPduReceived(src: Int, accessPayload: ByteArray?) {
        // Handle unknown PDU
    }

    override fun onBlockAcknowledgementProcessed(dst: Int, message: ControlMessage) {
        // Handle block acknowledgement processed
    }

    override fun onBlockAcknowledgementReceived(src: Int, message: ControlMessage) {
        // Handle block acknowledgement received
    }

    override fun onMeshMessageProcessed(dst: Int, meshMessage: MeshMessage) {
        val params = Arguments.createMap()
        params.putInt("destination", dst)
        sendEvent("onMeshMessageSent", params)
    }

    override fun onMeshMessageReceived(src: Int, meshMessage: MeshMessage) {
        val params = Arguments.createMap()
        params.putInt("source", src)
        sendEvent("onMeshMessageReceived", params)
    }

    override fun onMessageDecryptionFailed(meshLayer: String?, errorMessage: String?) {
        val params = Arguments.createMap()
        params.putString("layer", meshLayer)
        params.putString("error", errorMessage)
        sendEvent("onMessageDecryptionFailed", params)
    }

    // MeshManagerCallbacks implementation
    override fun onNetworkLoaded(meshNetwork: MeshNetwork?) {
        this.meshNetwork = meshNetwork
        Log.d(TAG, "onNetworkLoaded called, meshNetwork = ${meshNetwork?.meshUUID}")
        
        if (meshNetwork != null) {
            val params = Arguments.createMap()
            params.putString("uuid", meshNetwork.meshUUID)
            sendEvent("onNetworkLoaded", params)
            
            // Resolve the network creation promise if pending
            if (networkCreationPromise != null) {
                val result = Arguments.createMap()
                result.putString("uuid", meshNetwork.meshUUID)
                result.putString("name", meshNetwork.meshName ?: "Mesh Network")
                Log.d(TAG, "Network loaded/created successfully: ${meshNetwork.meshUUID}")
                networkCreationPromise?.resolve(result)
                networkCreationPromise = null
            }
        } else {
            Log.w(TAG, "onNetworkLoaded called with null network")
        }
    }

    override fun onNetworkUpdated(meshNetwork: MeshNetwork?) {
        this.meshNetwork = meshNetwork
        if (meshNetwork != null) {
            val params = Arguments.createMap()
            params.putString("uuid", meshNetwork.meshUUID)
            sendEvent("onNetworkUpdated", params)
        }
    }

    override fun onNetworkLoadFailed(error: String?) {
        Log.d(TAG, "onNetworkLoadFailed: $error")
        val params = Arguments.createMap()
        params.putString("error", error ?: "Unknown error")
        sendEvent("onNetworkLoadFailed", params)
        
        // This is expected when no network exists yet - not an error condition
        // The app should handle this by creating a network when needed
    }

    override fun onNetworkImported(meshNetwork: MeshNetwork?) {
        this.meshNetwork = meshNetwork
        
        if (meshNetwork != null) {
            val params = Arguments.createMap()
            params.putString("uuid", meshNetwork.meshUUID)
            sendEvent("onNetworkImported", params)
            
            // Resolve the network creation promise if pending
            if (networkCreationPromise != null) {
                val result = Arguments.createMap()
                result.putString("uuid", meshNetwork.meshUUID)
                result.putString("name", meshNetwork.meshName ?: "Mesh Network")
                Log.d(TAG, "Network imported successfully: ${meshNetwork.meshUUID}")
                networkCreationPromise?.resolve(result)
                networkCreationPromise = null
            }
        } else {
            Log.w(TAG, "onNetworkImported called with null network")
            if (networkCreationPromise != null) {
                networkCreationPromise?.reject("ERROR", "Network import returned null")
                networkCreationPromise = null
            }
        }
    }

    override fun onNetworkImportFailed(error: String?) {
        val params = Arguments.createMap()
        params.putString("error", error)
        sendEvent("onNetworkImportFailed", params)
        
        // Reject the network creation promise if pending
        if (networkCreationPromise != null) {
            Log.e(TAG, "Network import failed: $error")
            networkCreationPromise?.reject("ERROR", "Failed to import mesh network: $error")
            networkCreationPromise = null
        }
    }

    override fun sendProvisioningPdu(meshNode: UnprovisionedMeshNode?, pdu: ByteArray?) {
        // Send PDU over BLE - would need BLE manager implementation
        Log.d(TAG, "sendProvisioningPdu called")
    }

    override fun onMeshPduCreated(pdu: ByteArray?) {
        // Send PDU over BLE - would need BLE manager implementation
        Log.d(TAG, "onMeshPduCreated called")
    }

    override fun getMtu(): Int {
        return 23 // Default MTU, should be updated based on actual BLE connection
    }
}
