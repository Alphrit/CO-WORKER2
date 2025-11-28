package com.example.exam

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView   // 👈 추가
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*
import java.util.Locale
import java.util.TimeZone
import java.util.Calendar
import java.text.SimpleDateFormat

class WayActivity : AppCompatActivity() {

    companion object {
        private const val DB_URL = "https://exam-afefa-default-rtdb.firebaseio.com"
    }

    private lateinit var restRef: DatabaseReference
    private var restListener: ValueEventListener? = null
    private lateinit var tvTitle: TextView   // activity_way.xml 안의 @+id/tvTitle

    // 🔹 에너지 이미지 슬라이드용 ImageView
    private lateinit var imgEnergy: ImageView

    // 🔹 3초마다 바꿀 이미지 리스트 (img1 ~ img18)
    private val energyImages = intArrayOf(
        R.drawable.img1,
        R.drawable.img2,
        R.drawable.img3,
        R.drawable.img4,
        R.drawable.img5,
        R.drawable.img6,
        R.drawable.img7,
        R.drawable.img8,
        R.drawable.img9,
        R.drawable.img10,
        R.drawable.img11,
        R.drawable.img12,
        R.drawable.img13,
        R.drawable.img14,
        R.drawable.img15,
        R.drawable.img16,
        R.drawable.img17,
        R.drawable.img18
    )

    private var currentImageIndex = 0

    // 🔹 "도착 후 5초 뒤 메인으로" 용 핸들러
    private val handler = Handler(Looper.getMainLooper())
    private var hasReturnedToMain = false    // 여러 번 호출되는 것 방지용

    // 🔹 이미지 슬라이드 전용 핸들러/러너블
    private val slideHandler = Handler(Looper.getMainLooper())
    private val slideRunnable = object : Runnable {
        override fun run() {
            if (!this@WayActivity.isFinishing && !this@WayActivity.isDestroyed) {
                // 현재 이미지 표시
                imgEnergy.setImageResource(energyImages[currentImageIndex])
                // 다음 인덱스로 이동 (18 이후에는 다시 0으로)
                currentImageIndex = (currentImageIndex + 1) % energyImages.size
                // 3초 후 다시 실행
                slideHandler.postDelayed(this, 3_000L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_way)

        tvTitle = findViewById(R.id.tvTitle)

        // 🔹 ImageView 연결
        imgEnergy = findViewById(R.id.imgEnergy)

        val db = FirebaseDatabase.getInstance(DB_URL)
        restRef = db.getReference("Directions").child("화장실")
    }

    override fun onStart() {
        super.onStart()

        // 🔹 이미지 슬라이드 시작
        slideHandler.post(slideRunnable)

        restListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val intVal: Int? =
                    snapshot.getValue(Int::class.java)
                        ?: snapshot.getValue(String::class.java)?.toIntOrNull()

                if (intVal == 0 && !hasReturnedToMain) {
                    hasReturnedToMain = true

                    tvTitle.text = "목적지에\n도착했습니다."

                    handler.postDelayed({
                        val intent = Intent(this@WayActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    }, 5_000)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // 필요하면 에러 처리
            }
        }

        restRef.addValueEventListener(restListener as ValueEventListener)
    }

    override fun onStop() {
        super.onStop()
        restListener?.let { restRef.removeEventListener(it) }
        restListener = null

        // 🔹 도착 후 메인으로 돌아가는 딜레이 제거
        handler.removeCallbacksAndMessages(null)

        // 🔹 이미지 슬라이드 정지
        slideHandler.removeCallbacks(slideRunnable)
    }
}
