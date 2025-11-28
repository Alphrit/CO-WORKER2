package com.example.exam

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*
import com.example.exam.R

class MainActivity : AppCompatActivity() {

    companion object {
        private const val DB_URL = "https://exam-afefa-default-rtdb.firebaseio.com"

        private const val KEY_REST = "화장실"
        private const val KEY_DOORWAY = "입구"
        private const val KEY_INFO_DESK = "출구"

        private val LOCATION_DISPLAY_NAMES = mapOf(
            KEY_REST to "화장실",
            KEY_DOORWAY to "입구",
            KEY_INFO_DESK to "출구"
        )
    }

    private lateinit var directionsRef: DatabaseReference
    private var directionsListener: ValueEventListener? = null
    private var alreadyStartedWay = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val db = FirebaseDatabase.getInstance(DB_URL)
        directionsRef = db.getReference("Directions")

        directionsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (alreadyStartedWay) return

                // 우리가 감지하고 싶은 키들 목록
                val keysToCheck = listOf(KEY_REST, KEY_DOORWAY, KEY_INFO_DESK)

                for (key in keysToCheck) {
                    val child = snapshot.child(key)
                    if (!child.exists()) continue

                    val intVal: Int? =
                        child.getValue(Int::class.java)
                            ?: child.getValue(String::class.java)?.toIntOrNull()

                    if (intVal == 1) {
                        alreadyStartedWay = true

                        val targetName = LOCATION_DISPLAY_NAMES[key] ?: "목표 위치"

                        val intent = Intent(this@MainActivity, WayActivity::class.java).apply {
                            putExtra("targetKey", key)       // 필요하면 나중에 사용
                            putExtra("targetName", targetName) // tvTitle2 에 표시할 이름
                        }
                        startActivity(intent)
                        break
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // 에러 로직 필요하면 여기 추가
            }
        }

        directionsListener?.let {
            directionsRef.addValueEventListener(it)
        }

        // session/mode 감지하여 ACTIVATE_MULTIPLAY 시 Multiplay2NicknameActivity 실행
        val sessionRef = db.getReference("session/mode")

        sessionRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val mode = snapshot.getValue(String::class.java) ?: return

                if (mode == "ACTIVATE_MULTIPLAY") {

                    // 1) 상태를 바로 초기화
                    sessionRef.setValue("IDLE")  // 또는 "", null 원하는 값으로

                    // 2) Activity 실행
                    val intent = Intent(this@MainActivity, Multiplay2NicknameActivity::class.java)
                    startActivity(intent)
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        directionsListener?.let { directionsRef.removeEventListener(it) }
    }
}