package com.example.exam

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import android.view.View
import com.google.android.material.button.MaterialButton
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.text.substringAfterLast
import kotlin.to

class DialogHelpPopup : AppCompatActivity() {

    // 타임스탬프: 2025-11-26 14:07 이런 형태로 반환
    private fun nowTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }

    //  나를 띄운 액티비티 이름 (마지막 클래스명만)
    private fun getCallerActivityName(): String {
        val calling = callingActivity
        // ex) com.example.minigamepart.BaseQuizActivity → BaseQuizActivity
        return calling?.className?.substringAfterLast(".") ?: "Unknown"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dialog_help_popup) // dialog_help_popup.xml 연결

        // 상단 상태바 + 하단 내비게이션바 숨기기 (구 버전 호환 방식)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)

        // Firebase Realtime Database 참조 (help 디렉토리)
        val db = FirebaseDatabase.getInstance()
        val helpRef = db.getReference("help")

        // 이 팝업을 띄운 액티비티 이름 가져오기
        val callerActivityName = getCallerActivityName()

        val btnCancel = findViewById<MaterialButton>(R.id.btnCancel)
        btnCancel.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val btnAdminHelp = findViewById<MaterialButton>(R.id.btnAdminHelp)
        btnAdminHelp.setOnClickListener {
            val data = mapOf(
                "timestamp" to nowTimestamp()
            )
            helpRef.child("adminHelp").push().setValue(data)

            onBackPressedDispatcher.onBackPressed()
        }

        val btnNoSound = findViewById<MaterialButton>(R.id.btnNoSound)
        btnNoSound.setOnClickListener {
            val data = mapOf(
                "timestamp" to nowTimestamp()
            )
            helpRef.child("noSound").push().setValue(data)

            onBackPressedDispatcher.onBackPressed()
        }

        val btnTemiStopped = findViewById<MaterialButton>(R.id.btnTemiStopped)
        btnTemiStopped.setOnClickListener {
            val data = mapOf(
                "timestamp" to nowTimestamp()
            )
            helpRef.child("temiStopped").push().setValue(data)

            onBackPressedDispatcher.onBackPressed()
        }

        val btnScreenNotWorking = findViewById<MaterialButton>(R.id.btnScreenNotWorking)
        btnScreenNotWorking.setOnClickListener {
            val data = mapOf(
                "timestamp" to nowTimestamp()
            )
            helpRef.child("screenNotWorking").push().setValue(data)

            onBackPressedDispatcher.onBackPressed()
        }
    }
}
