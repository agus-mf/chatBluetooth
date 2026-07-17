package com.example.chatbluetooth

import android.bluetooth.*
import android.util.Log
import java.io.IOException
import java.util.*

object BluetoothService {

    private val APP_UUID: UUID =
        UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private var serverThread: ServerThread? = null
    private var clientThread: ClientThread? = null
    private var connectedThread: ConnectedThread? = null

    var onMessageReceived: ((String) -> Unit)? = null

    // ------------------- SERVIDOR --------------------
    fun startServer(adapter: BluetoothAdapter) {
        serverThread = ServerThread(adapter)
        serverThread?.start()
    }

    private class ServerThread(private val adapter: BluetoothAdapter) : Thread() {

        private val serverSocket: BluetoothServerSocket? =
            adapter.listenUsingRfcommWithServiceRecord("ChatBT", BluetoothService.APP_UUID)

        override fun run() {
            var socket: BluetoothSocket?

            while (true) {
                socket = serverSocket?.accept()

                if (socket != null) {
                    manageConnection(socket)
                    try {
                        serverSocket?.close()
                    } catch (e: IOException) {
                        Log.e("BT", "Error al cerrar serverSocket", e)
                    }
                    break
                }
            }
        }
    }

    // ------------------- CLIENTE --------------------
    fun connectToDevice(device: BluetoothDevice) {
        clientThread = ClientThread(device)
        clientThread?.start()
    }

    private class ClientThread(private val device: BluetoothDevice) : Thread() {

        private val socket: BluetoothSocket? =
            device.createRfcommSocketToServiceRecord(APP_UUID)

        override fun run() {
            try {
                socket?.connect()
                manageConnection(socket!!)
            } catch (e: IOException) {
                Log.e("BT", "Error al conectar", e)
                try {
                    socket?.close()
                } catch (closeError: IOException) {
                    Log.e("BT", "Error al cerrar socket", closeError)
                }
            }
        }
    }

    // ------------------- CONEXIÓN --------------------
    private fun manageConnection(socket: BluetoothSocket) {
        connectedThread = ConnectedThread(socket)
        connectedThread?.start()
    }

    fun sendMessage(msg: String) {
        connectedThread?.write(msg.toByteArray())
    }

    private class ConnectedThread(private val socket: BluetoothSocket) : Thread() {
        private val input = socket.inputStream
        private val output = socket.outputStream

        override fun run() {
            val buffer = ByteArray(1024)
            var bytes: Int

            while (true) {
                try {
                    bytes = input.read(buffer)
                    if (bytes > 0) {
                        val receivedMsg = String(buffer, 0, bytes)
                        onMessageReceived?.invoke(receivedMsg)
                    }
                } catch (e: IOException) {
                    Log.e("BT", "Error al recibir datos", e)
                    break
                }
            }
        }

        fun write(bytes: ByteArray) {
            try {
                output.write(bytes)
            } catch (e: IOException) {
                Log.e("BT", "Error al enviar datos", e)
            }
        }
    }
}
