package com.example.videosaver

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var urlBox: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 38, 28, 28)
            setBackgroundColor(0xFFF7F8FA.toInt())
        }
        fun label(text: String, size: Float, color: Int) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color)
        }
        root.addView(label("Video Saver", 29f, 0xFF172033.toInt()))
        root.addView(label("YouTube · Instagram · X\n원본 화질 유지 / 최대 4K", 15f, 0xFF596579.toInt()).apply { setPadding(0, 10, 0, 20) })
        urlBox = EditText(this).apply {
            hint = "공유 링크 또는 직접 미디어 파일 URL"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine(true)
        }
        root.addView(urlBox, matchWrap())
        root.addView(Button(this).apply { text = "링크 열기"; setOnClickListener { openLink() } }, matchWrap())
        root.addView(Button(this).apply { text = "원본 파일 다운로드 (최대 4K)"; setOnClickListener { downloadSource() } }, matchWrap())
        status = label("직접 제공된 미디어 파일을 원본 그대로 저장합니다. 게시물 링크는 공식 앱/웹에서 열립니다. 플랫폼 제한, 비공개, 로그인, DRM을 우회하지 않습니다.", 14f, 0xFF596579.toInt()).apply { setPadding(0, 18, 0, 0) }
        root.addView(status, matchWrap()); setContentView(root)
        intent?.data?.toString()?.let { urlBox.setText(it) }
        if (intent?.action == Intent.ACTION_SEND) {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { text ->
                Regex("https?://\\S+").find(text)?.value?.let { urlBox.setText(it.trimEnd('.', ',', ')')) }
            }
        }
    }
    private fun matchWrap() = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    private fun openLink() {
        val uri = parseUrl(urlBox.text.toString()) ?: return toast("http/https 링크를 입력해 주세요.")
        try { startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (_: Exception) { toast("링크를 열 수 없습니다.") }
    }
    private fun downloadSource() {
        val uri = parseUrl(urlBox.text.toString()) ?: return toast("올바른 http/https URL을 입력해 주세요.")
        if (isSocialPost((uri.host ?: "").lowercase())) {
            status.text = "게시물 링크는 미디어 파일 URL이 아닙니다. 공식 앱/웹에서 확인하고, 플랫폼이 제공하거나 본인이 권한을 가진 직접 파일 URL을 입력하세요."
            return toast("게시물 페이지는 직접 다운로드할 수 없습니다.")
        }
        val ext = uri.path.orEmpty().substringAfterLast('.', "").lowercase()
        val fileExt = if (ext in setOf("mp4", "mov", "m4v", "webm", "mkv", "mp3", "m4a", "aac", "wav")) ext else "mp4"
        try {
            val request = DownloadManager.Request(uri).setTitle("Video Saver 미디어").setDescription("직접 제공된 파일 · 원본 품질")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "VideoSaver_${System.currentTimeMillis()}.$fileExt")
                .setAllowedOverMetered(true).setAllowedOverRoaming(false)
            (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
            status.text = "다운로드 시작됨. 완료 후 Downloads 폴더에서 확인하세요. 서버가 제공한 파일 그대로 저장합니다."
            toast("다운로드 시작")
        } catch (_: Exception) { status.text = "다운로드 실패. 직접 파일 URL인지 확인하세요."; toast("다운로드 실패") }
    }
    private fun isSocialPost(host: String): Boolean {
        val domains = listOf("youtube.com", "youtu.be", "youtube-nocookie.com", "instagram.com", "instagr.am", "x.com", "twitter.com")
        return domains.any { host == it || host.endsWith(".$it") }
    }
    private fun parseUrl(value: String): Uri? {
        val uri = runCatching { Uri.parse(value.trim()) }.getOrNull()
        return if (uri != null && uri.scheme in listOf("http", "https") && !uri.host.isNullOrBlank()) uri else null
    }
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
