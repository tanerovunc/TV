package com.example.kumanda

import android.app.Activity
import android.os.Bundle
import android.util.Base64
import android.widget.*
import okhttp3.*

class MainActivity : Activity() {
    private var ws: WebSocket? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val ipInput = EditText(this).apply { hint = "TV IP (Örn: 192.168.1.35)" }
        val btnBaglan = Button(this).apply { text = "BAĞLAN" }
        
        val tuslar = mapOf(
            "SES +" to "KEY_VOLUP",
            "SES -" to "KEY_VOLDOWN",
            "KANAL +" to "KEY_CHUP",
            "KANAL -" to "KEY_CHDOWN",
            "KAPAT" to "KEY_POWER"
        )

        val anaEkran = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 50, 50, 50)
            addView(ipInput)
            addView(btnBaglan)
        }

        tuslar.forEach { (ad, kod) ->
            anaEkran.addView(Button(this).apply {
                text = ad
                setOnClickListener {
                    ws?.send("""{"method":"ms.remote.control","params":{"Cmd":"Click","DataOfCmd":"$kod","Option":"false","TypeOfRemote":"SendRemoteKey"}}""")
                }
            })
        }

        btnBaglan.setOnClickListener {
            val ip = ipInput.text.toString().trim()
            val isim = Base64.encodeToString("Kumanda".toByteArray(), Base64.NO_WRAP)
            val istek = Request.Builder().url("ws://$ip:8001/api/v2/channels/samsung.remote.control?name=$isim").build()
            ws = OkHttpClient().newWebSocket(istek, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    runOnUiThread { Toast.makeText(this@MainActivity, "Bağlandı! TV'den onaylayın.", Toast.LENGTH_SHORT).show() }
                }
            })
        }

        setContentView(anaEkran)
    }
}
