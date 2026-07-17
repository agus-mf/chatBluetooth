package com.example.chatbluetooth

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.*

class ChatActivity : AppCompatActivity() {

    private lateinit var layoutChat: LinearLayout
    private lateinit var txtMensaje: EditText
    private lateinit var btnEnviar: Button
    private lateinit var scroll: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chat)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        layoutChat = findViewById(R.id.layoutMensajes)
        txtMensaje = findViewById(R.id.txtMensaje)
        btnEnviar = findViewById(R.id.btnEnviar)
        scroll = findViewById(R.id.scrollChat)

        BluetoothService.onMessageReceived = { msg ->
            runOnUiThread {
                agregarMensaje("Amigo: $msg")
            }
        }

        btnEnviar.setOnClickListener {
            val msg = txtMensaje.text.toString()
            if (msg.isNotEmpty()) {
                BluetoothService.sendMessage(msg)
                agregarMensaje("Yo: $msg")
                txtMensaje.setText("")
            }
        }



    }
    private fun agregarMensaje(texto: String) {
        val tv = TextView(this)
        tv.text = texto
        tv.textSize = 18f
        layoutChat.addView(tv)

        scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
    }
}