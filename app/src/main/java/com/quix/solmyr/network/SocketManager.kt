package com.quix.solmyr.network

import android.util.Log
import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONObject
import java.net.URI

class SocketManager(private val onTasksUpdated: (List<Int>) -> Unit) {
    private var socket: Socket? = null
    private val TAG = "SocketManager"

    fun connect() {
        try {
            val uri = URI.create(RetrofitClient.getBaseUrl())
            val options = IO.Options().apply {
                reconnection = true
                reconnectionAttempts = Int.MAX_VALUE
                reconnectionDelay = 1000
                reconnectionDelayMax = 5000
                timeout = 10000
            }

            socket = IO.socket(uri, options)

            socket?.on(Socket.EVENT_CONNECT) {
                Log.d(TAG, "Socket connected")
            }

            socket?.on(Socket.EVENT_DISCONNECT) {
                Log.d(TAG, "Socket disconnected")
            }

            socket?.on(Socket.EVENT_CONNECT_ERROR) { args ->
                Log.e(TAG, "Connection error: ${args.joinToString()}")
            }

            // Listen for task updates from server
            socket?.on("tasks:updated") { args ->
                try {
                    Log.d(TAG, "Tasks updated event received")
                    // Trigger refresh of tasks from API
                    onTasksUpdated(emptyList())
                } catch (e: Exception) {
                    Log.e(TAG, "Error handling tasks:updated", e)
                }
            }

            // Listen for task claimed (pending approval)
            socket?.on("task:claimed") { args ->
                try {
                    val data = args[0] as JSONObject
                    val taskId = data.getInt("taskId")
                    Log.d(TAG, "Task claimed (pending approval): $taskId")
                    onTasksUpdated(emptyList()) // Refresh tasks
                } catch (e: Exception) {
                    Log.e(TAG, "Error handling task:claimed", e)
                }
            }

            // Listen for task approval
            socket?.on("task:approved") { args ->
                try {
                    val data = args[0] as JSONObject
                    val taskId = data.getInt("taskId")
                    Log.d(TAG, "Task approved: $taskId")
                    onTasksUpdated(emptyList()) // Refresh tasks
                } catch (e: Exception) {
                    Log.e(TAG, "Error handling task:approved", e)
                }
            }

            // Listen for task rejection
            socket?.on("task:rejected") { args ->
                try {
                    val data = args[0] as JSONObject
                    val taskId = data.getInt("taskId")
                    Log.d(TAG, "Task rejected: $taskId")
                    onTasksUpdated(emptyList()) // Refresh tasks
                } catch (e: Exception) {
                    Log.e(TAG, "Error handling task:rejected", e)
                }
            }

            // Listen for task uncompletion events
            socket?.on("task:uncompleted") { args ->
                try {
                    val data = args[0] as JSONObject
                    val taskId = data.getInt("taskId")
                    Log.d(TAG, "Task uncompleted: $taskId")
                    onTasksUpdated(emptyList()) // Refresh tasks
                } catch (e: Exception) {
                    Log.e(TAG, "Error handling task:uncompleted", e)
                }
            }

            // Listen for device unlock events
            socket?.on("device:unlocked") { args ->
                Log.d(TAG, "Device unlocked event received")
            }

            // Listen for device lock events
            socket?.on("device:locked") { args ->
                Log.d(TAG, "Device locked event received")
            }

            // Listen for device reset events
            socket?.on("device:reset") { args ->
                Log.d(TAG, "Device reset event received")
                onTasksUpdated(emptyList()) // Refresh tasks
            }

            socket?.connect()
        } catch (e: Exception) {
            Log.e(TAG, "Error setting up socket", e)
        }
    }

    fun disconnect() {
        socket?.disconnect()
        socket?.off()
        socket = null
    }

    fun registerDevice(deviceId: String, deviceName: String) {
        val data = JSONObject().apply {
            put("deviceId", deviceId)
            put("deviceName", deviceName)
        }
        socket?.emit("device:register", data)
        Log.d(TAG, "Emitted device:register")
    }

    fun emitTaskCompleted(deviceId: String, taskId: Int) {
        val data = JSONObject().apply {
            put("deviceId", deviceId)
            put("taskId", taskId)
        }
        socket?.emit("task:completed", data)
        Log.d(TAG, "Emitted task:completed for taskId: $taskId")
    }

    fun emitTaskUncompleted(deviceId: String, taskId: Int) {
        val data = JSONObject().apply {
            put("deviceId", deviceId)
            put("taskId", taskId)
        }
        socket?.emit("task:uncompleted", data)
        Log.d(TAG, "Emitted task:uncompleted for taskId: $taskId")
    }

    fun isConnected(): Boolean = socket?.connected() ?: false
}
