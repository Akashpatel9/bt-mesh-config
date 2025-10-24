package com.rnproject.ble

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattService
import android.content.Context
import android.util.Log
import no.nordicsemi.android.ble.BleManager
import no.nordicsemi.android.ble.callback.DataReceivedCallback
import java.util.*

class BleMeshManager(context: Context) : BleManager(context) {

    private val TAG = "BleMeshManager"

    companion object {
        // Mesh Provisioning Service UUID
        val MESH_PROVISIONING_UUID: UUID = UUID.fromString("00001827-0000-1000-8000-00805F9B34FB")
        // Mesh Provisioning Data In (write)
        private val MESH_PROVISIONING_DATA_IN: UUID = UUID.fromString("00002ADB-0000-1000-8000-00805F9B34FB")
        // Mesh Provisioning Data Out (notify)
        private val MESH_PROVISIONING_DATA_OUT: UUID = UUID.fromString("00002ADC-0000-1000-8000-00805F9B34FB")

        // Mesh Proxy Service UUID  
        val MESH_PROXY_UUID: UUID = UUID.fromString("00001828-0000-1000-8000-00805F9B34FB")
        // Mesh Proxy Data In (write)
        private val MESH_PROXY_DATA_IN: UUID = UUID.fromString("00002ADD-0000-1000-8000-00805F9B34FB")
        // Mesh Proxy Data Out (notify)
        private val MESH_PROXY_DATA_OUT: UUID = UUID.fromString("00002ADE-0000-1000-8000-00805F9B34FB")

        private const val MTU_SIZE_DEFAULT = 23
        private const val MTU_SIZE_MAX = 517
    }

    private var meshProvisioningDataInCharacteristic: BluetoothGattCharacteristic? = null
    private var meshProvisioningDataOutCharacteristic: BluetoothGattCharacteristic? = null
    private var meshProxyDataInCharacteristic: BluetoothGattCharacteristic? = null
    private var meshProxyDataOutCharacteristic: BluetoothGattCharacteristic? = null

    private var isProvisioningComplete = false
    private var isDeviceReady = false

    var onDataReceived: ((ByteArray) -> Unit)? = null
    var onDeviceReady: (() -> Unit)? = null

    override fun log(priority: Int, message: String) {
        Log.println(priority, TAG, message)
    }

    override fun getGattCallback(): BleManagerGattCallback {
        return object : BleManagerGattCallback() {

            override fun isRequiredServiceSupported(gatt: BluetoothGatt): Boolean {
                // Check for Mesh Proxy Service first (for already provisioned devices)
                val meshProxyService: BluetoothGattService? = gatt.getService(MESH_PROXY_UUID)
                if (meshProxyService != null) {
                    isProvisioningComplete = true
                    meshProxyDataInCharacteristic = meshProxyService.getCharacteristic(MESH_PROXY_DATA_IN)
                    meshProxyDataOutCharacteristic = meshProxyService.getCharacteristic(MESH_PROXY_DATA_OUT)

                    return meshProxyDataInCharacteristic != null &&
                            meshProxyDataOutCharacteristic != null &&
                            hasNotifyProperty(meshProxyDataOutCharacteristic) &&
                            hasWriteNoResponseProperty(meshProxyDataInCharacteristic)
                }

                // Check for Mesh Provisioning Service (for unprovisioned devices)
                val meshProvisioningService: BluetoothGattService? = gatt.getService(MESH_PROVISIONING_UUID)
                if (meshProvisioningService != null) {
                    isProvisioningComplete = false
                    meshProvisioningDataInCharacteristic = meshProvisioningService.getCharacteristic(MESH_PROVISIONING_DATA_IN)
                    meshProvisioningDataOutCharacteristic = meshProvisioningService.getCharacteristic(MESH_PROVISIONING_DATA_OUT)

                    return meshProvisioningDataInCharacteristic != null &&
                            meshProvisioningDataOutCharacteristic != null &&
                            hasNotifyProperty(meshProvisioningDataOutCharacteristic) &&
                            hasWriteNoResponseProperty(meshProvisioningDataInCharacteristic)
                }
                return false
            }

            override fun initialize() {
                // Request maximum MTU
                requestMtu(MTU_SIZE_MAX).enqueue()

                // Callback for data received
                val dataReceivedCallback = DataReceivedCallback { device, data ->
                    log(Log.DEBUG, "Data received: ${data.size()} bytes")
                    onDataReceived?.invoke(data.value!!)
                }

                // Set up notifications on the appropriate characteristic
                val characteristic = if (isProvisioningComplete) {
                    meshProxyDataOutCharacteristic
                } else {
                    meshProvisioningDataOutCharacteristic
                }

                setNotificationCallback(characteristic).with(dataReceivedCallback)
                enableNotifications(characteristic).enqueue()
            }

            override fun onServicesInvalidated() {
                // Reset MTU and characteristics on disconnection
                overrideMtu(MTU_SIZE_DEFAULT)
                isDeviceReady = false
                isProvisioningComplete = false
                meshProvisioningDataInCharacteristic = null
                meshProvisioningDataOutCharacteristic = null
                meshProxyDataInCharacteristic = null
                meshProxyDataOutCharacteristic = null
            }

            override fun onDeviceReady() {
                super.onDeviceReady()
                isDeviceReady = true
                log(Log.INFO, "Device is ready")
                onDeviceReady?.invoke()
            }
        }
    }

    /**
     * Send provisioning PDU to device
     */
    fun sendProvisioningPdu(pdu: ByteArray) {
        if (meshProvisioningDataInCharacteristic != null) {
            writeCharacteristic(
                meshProvisioningDataInCharacteristic,
                pdu,
                BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
            ).enqueue()
        } else {
            log(Log.ERROR, "Provisioning DATA_IN characteristic is null!")
        }
    }

    /**
     * Send proxy PDU to device
     */
    fun sendProxyPdu(pdu: ByteArray) {
        if (meshProxyDataInCharacteristic != null) {
            writeCharacteristic(
                meshProxyDataInCharacteristic,
                pdu,
                BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
            ).enqueue()
        } else {
            log(Log.ERROR, "Proxy DATA_IN characteristic is null!")
        }
    }

    /**
     * Check if device is ready
     */
    fun isDeviceReady(): Boolean {
        return isDeviceReady
    }

    /**
     * Check if provisioning is complete
     */
    fun isProvisioningComplete(): Boolean {
        return isProvisioningComplete
    }

    /**
     * Get current MTU size
     */
    fun getMtuSize(): Int {
        return mtu ?: MTU_SIZE_DEFAULT
    }

    private fun hasNotifyProperty(characteristic: BluetoothGattCharacteristic?): Boolean {
        return characteristic?.properties?.and(BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0
    }

    private fun hasWriteNoResponseProperty(characteristic: BluetoothGattCharacteristic?): Boolean {
        return characteristic?.properties?.and(BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0
    }
}

