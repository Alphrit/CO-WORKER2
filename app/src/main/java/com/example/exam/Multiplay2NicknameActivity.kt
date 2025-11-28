package com.example.exam

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.Toast
import android.widget.TextView                          // ← 추가
import com.example.exam.BaseQuizActivity
import com.example.exam.R
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class Multiplay2NicknameActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.multiplay2_nickname) // multiplay2.xml 연결

        // 상단 상태바 + 하단 내비게이션바 숨기기 (구 버전 호환 방식)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)


        val playerEditText = findViewById<EditText>(R.id.player)
        val startbutton = findViewById<MaterialCardView>(R.id.startbutton)
        startbutton.isEnabled = false

        // ← 추가: "준비 완료"로 바꿀 TextView
        val startText = findViewById<TextView>(R.id.starttext)

        // 1) EditText에 포커스 강제로 주기
        playerEditText.requestFocus()

        // 2) 키보드가 뜨도록 소프트 입력 모드 설정
        window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN or
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
        )

        playerEditText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                startbutton.isEnabled = !s.isNullOrBlank()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        // ★ 여기부터: cancel=true 감시만 추가 (나머지 로직 건드리지 않음)
        val cancelDb = FirebaseDatabase.getInstance(
            "https://exam-afefa-default-rtdb.firebaseio.com"
        )
        val cancelRef = cancelDb.getReference("session").child("cancel")

        cancelRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val cancelled = snapshot.getValue(Boolean::class.java) ?: false
                if (cancelled) {
                    // 취소되면 다시 false로 되돌려 놓고
                    cancelRef.setValue(false)

                    // 메인 화면으로 이동
                    val intent = Intent(this@Multiplay2NicknameActivity, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finishAffinity()
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
        // ★ 여기까지가 추가된 부분

        // ★ p1Ready, p2Ready 둘 다 true일 때 BaseQuizActivity로 넘어가는 감시 리스너
        var hasStarted = false
        val sessionRefAll = cancelDb.getReference("session")
        sessionRefAll.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (hasStarted) return

                val p1Ready = snapshot.child("p1Ready").getValue(Boolean::class.java) ?: false
                val p2Ready = snapshot.child("p2Ready").getValue(Boolean::class.java) ?: false

                if (p1Ready && p2Ready) {
                    val matchIdFromDb = snapshot.child("matchId").getValue(String::class.java)
                    if (matchIdFromDb.isNullOrBlank()) return

                    val nickname = playerEditText.text.toString().trim()

                    hasStarted = true

                    val intent = Intent(this@Multiplay2NicknameActivity, BaseQuizActivity::class.java)
                    intent.putExtra("nickname", nickname)
                    intent.putExtra("isMultiplay", true)
                    intent.putExtra("isPlayer1", false)
                    intent.putExtra("matchId", matchIdFromDb)
                    startActivity(intent)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        startbutton.setOnClickListener {
            val nickname = playerEditText.text.toString().trim()

            val db = FirebaseDatabase.getInstance(
                "https://exam-afefa-default-rtdb.firebaseio.com"
            )
            val sessionRef = db.getReference("session").child("matchId")

            // 플레이어1이 저장해 둔 matchId를 한 번 읽어서 사용
            sessionRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val matchIdFromDb = snapshot.getValue(String::class.java)

                    if (matchIdFromDb.isNullOrBlank()) {
                        Toast.makeText(
                            this@Multiplay2NicknameActivity,
                            "플레이어1이 아직 준비 중입니다. 잠시 후 다시 눌러주세요.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }

                    // ★ 여기서 matchId가 존재하는 것만 확인하고,
                    //    플레이어2 준비 완료 표시만 한다.
                    db.getReference("session").child("p2Ready").setValue(true)

                    // ★ 여기 추가: 버튼 누르면 텍스트를 "준비 완료"로 변경
                    startText?.text = "준비 완료"
                }

                override fun onCancelled(error: DatabaseError) { }
            })
        }
    }
}
