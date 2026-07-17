package com.example.chatbluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var bluetoothAdapter: BluetoothAdapter
    private lateinit var listView: ListView

    private val permisosBluetooth = arrayOf(
        Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.BLUETOOTH_SCAN
    )

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ActivityCompat.requestPermissions(this, permisosBluetooth, 1)

        listView = findViewById(R.id.listaDispositivos)

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

        // Encender Bluetooth si está apagado
        if (!bluetoothAdapter.isEnabled) {
            val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            startActivity(intent)
        }

        // Iniciar servidor
        BluetoothService.startServer(bluetoothAdapter)

        // Obtener dispositivos emparejados
        val pairedDevices: Set<BluetoothDevice> = bluetoothAdapter.bondedDevices
        val list = pairedDevices.map { "${it.name}\n${it.address}" }

        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, list)

        listView.setOnItemClickListener { _, _, position, _ ->
            val device = pairedDevices.elementAt(position)
            BluetoothService.connectToDevice(device)

            startActivity(Intent(this, ChatActivity::class.java))
        }
    }
}
