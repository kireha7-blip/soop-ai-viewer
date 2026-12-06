package kr.soopaiviewer.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** UI prototype. No SOOP login, live chat connection, or message transmission is implemented yet. */
class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var mode: TextView
    private lateinit var draft: TextView
    private lateinit var eventLog: TextView
    private var approvedCount = 0
    private var isRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 28, 36, 24)
            setBackgroundColor(0xFFF5F5FA.toInt())
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        content.addView(text("SOOP AI 시청자", 27, true, 0xFF20203A.toInt()))
        content.addView(text("수힛 전용 · suhee0051", 16, true, 0xFF5B5BD6.toInt()))
        content.addView(text("개발 프로토타입 0.1.0", 12, false, 0xFF777788.toInt()))
        content.addView(gap(18))
        content.addView(panel("연결 상태", "SOOP 미연결 · API 권한 확인 전"))
        content.addView(panel("대상 방송", "수힛 (suhee0051)\n방송 상태: 아직 확인하지 않음"))
        status = text("현재 모드: 대기", 15, true, 0xFF333344.toInt())
        content.addView(status)
        mode = text("전송 정책: 승인 후 전송", 14, false, 0xFF555566.toInt())
        content.addView(mode)
        content.addView(gap(12))

        content.addView(actionButton("시뮬레이션 시작") {
            isRunning = true
            status.text = "현재 모드: 시뮬레이션 실행 중 (실제 방송 연결 아님)"
            appendLog("테스트 모드를 시작했습니다.")
        })
        content.addView(actionButton("테스트 답변 만들기") {
            if (!isRunning) {
                Toast.makeText(this, "먼저 시뮬레이션을 시작해 주세요.", Toast.LENGTH_SHORT).show()
            } else {
                draft.text = "AI 제안: 오늘 방송 분위기 좋네요 😄 다음 얘기도 기대할게요!\n\n※ 예시 문장입니다. 실제 채팅을 읽거나 전송하지 않았습니다."
                appendLog("테스트 답변 초안을 생성했습니다.")
            }
        })
        content.addView(gap(8))
        content.addView(text("전송 전 검토", 18, true, 0xFF222233.toInt()))
        draft = text("아직 생성된 답변이 없습니다.", 15, false, 0xFF333344.toInt())
        content.addView(panelView(draft))
        content.addView(actionButton("승인 테스트 (실제 전송 안 함)") {
            if (draft.text.startsWith("AI 제안:")) {
                approvedCount++
                appendLog("승인 버튼 테스트 완료 ($approvedCount회). 실제 SOOP 전송은 하지 않았습니다.")
                Toast.makeText(this, "승인 흐름 테스트 완료 · 실제 전송 없음", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "먼저 테스트 답변을 만들어 주세요.", Toast.LENGTH_SHORT).show()
            }
        })
        content.addView(actionButton("즉시 정지 / 대기") {
            isRunning = false
            status.text = "현재 모드: 대기 (정지됨)"
            appendLog("사용자가 정지했습니다.")
        })
        content.addView(gap(12))
        content.addView(text("활동 기록", 18, true, 0xFF222233.toInt()))
        eventLog = text("아직 기록이 없습니다.", 13, false, 0xFF555566.toInt())
        content.addView(panelView(eventLog))
        content.addView(gap(12))
        content.addView(text("주의: 현재 빌드는 화면·승인 흐름을 확인하는 프로토타입입니다. SOOP 로그인, 방송 감지, 실시간 채팅 수신 및 실제 전송은 아직 연결되지 않았습니다.", 12, false, 0xFF9B3B3B.toInt()))

        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun text(value: String, size: Int, bold: Boolean, color: Int) = TextView(this).apply {
        text = value; textSize = size.toFloat(); setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setPadding(0, 8, 0, 8)
    }

    private fun panel(title: String, body: String): TextView = panelView(text("$title\n$body", 14, false, 0xFF333344.toInt()))

    private fun panelView(child: TextView): TextView {
        child.setPadding(22, 18, 22, 18)
        child.setBackgroundColor(0xFFFFFFFF.toInt())
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.setMargins(0, 8, 0, 8)
        child.layoutParams = lp
        return child
    }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label; isAllCaps = false; gravity = Gravity.CENTER
        setOnClickListener { action() }
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.setMargins(0, 5, 0, 5); layoutParams = lp
    }

    private fun gap(dp: Int) = TextView(this).apply { height = (dp * resources.displayMetrics.density).toInt() }

    private fun appendLog(message: String) {
        val old = if (::eventLog.isInitialized && eventLog.text != "아직 기록이 없습니다.") eventLog.text.toString() else ""
        if (::eventLog.isInitialized) eventLog.text = ("• $message\n" + old).trim()
    }
}