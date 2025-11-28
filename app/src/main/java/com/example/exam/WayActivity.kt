package com.example.exam

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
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

    // 🔹 Directions 전체를 바라보는 레퍼런스
    private lateinit var directionsRef: DatabaseReference
    private var directionsListener: ValueEventListener? = null

    private lateinit var tvTitle: TextView   // activity_way.xml 안의 @+id/tvTitle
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
    private val lastStatusMap = mutableMapOf<String, Int>()

    // 🔹 이미지 슬라이드 전용 핸들러/러너블
    private val slideHandler = Handler(Looper.getMainLooper())
    private val slideRunnable = object : Runnable {
        override fun run() {
            if (!this@WayActivity.isFinishing && !this@WayActivity.isDestroyed) {
                imgEnergy.setImageResource(energyImages[currentImageIndex])
                currentImageIndex = (currentImageIndex + 1) % energyImages.size
                slideHandler.postDelayed(this, 3_000L)
            }
        }
    }

    // 🔹 감지할 장소 이름 리스트 (Directions 아래 child 이름들)
    private val targetPlaces = listOf(
        "화장실",
        "메인홀",
        "입구",
        "출구",
        "데이터보안활용융합",
        "미래자동차",
        "실감미디어",
        "에너지신산업",
        "인공지능",
        "지능형로봇",
        "차세대통신",
        "이차전지",
        "바이오헬스",
        "빅데이터",
        "차세대디스플레이",
        "차세대반도체",
        "그린바이오",
        "사물인터넷",
        "반도체소부장",
        "에코업",
        "첨단소재나노융합",
        "항공드론"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_way)

        tvTitle = findViewById(R.id.tvTitle)
        imgEnergy = findViewById(R.id.imgEnergy)

        val db = FirebaseDatabase.getInstance(DB_URL)

        // 🔹 이제는 Directions 전체를 바라보도록 변경
        directionsRef = db.getReference("Directions")
    }

    override fun onStart() {
        super.onStart()

        // 🔹 이미지 슬라이드 시작
        slideHandler.post(slideRunnable)

        directionsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (hasReturnedToMain) return  // 이미 진짜 도착 처리된 뒤면 더 안 봄

                var movingPlace: String? = null
                var arrivedPlace: String? = null

                for (place in targetPlaces) {
                    val childSnap = snapshot.child(place)
                    if (!childSnap.exists()) continue

                    val intVal: Int =
                        childSnap.getValue(Int::class.java)
                            ?: childSnap.getValue(String::class.java)?.toIntOrNull()
                            ?: continue

                    val lastVal = lastStatusMap[place]

                    // 🔹 1이면 "이동 중" (가장 우선)
                    if (intVal == 1) {
                        movingPlace = place
                        lastStatusMap[place] = 1
                        break   // 가장 먼저 발견된 이동중만 표시
                    }

                    // 🔹 0인데, 바로 직전에 1이었다면 → 이제 막 도착한 것
                    if (intVal == 0 && lastVal == 1) {
                        arrivedPlace = place
                        lastStatusMap[place] = 0
                        break
                    }

                    // 그 외 값(처음부터 0이었던 것 등)은 그냥 상태만 기록
                    lastStatusMap[place] = intVal
                }

                // 화면 반영
                movingPlace?.let { place ->
                    tvTitle.text = "$place (으)로\n이동 중입니다."
                }

                arrivedPlace?.let { place ->
                    hasReturnedToMain = true
                    tvTitle.text = "$place 에\n도착했습니다."

                    handler.postDelayed({
                        val intent = Intent(this@WayActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    }, 5_000L)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // 필요시 에러 처리
            }
        }

        directionsRef.addValueEventListener(directionsListener as ValueEventListener)
    }

    override fun onStop() {
        super.onStop()

        // 🔹 리스너 제거
        directionsListener?.let { directionsRef.removeEventListener(it) }
        directionsListener = null

        // 🔹 도착 후 메인으로 돌아가는 딜레이 제거
        handler.removeCallbacksAndMessages(null)

        // 🔹 이미지 슬라이드 정지
        slideHandler.removeCallbacks(slideRunnable)
    }
}
