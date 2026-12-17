package com.idzero.vegawallpaper

import android.annotation.SuppressLint
import android.graphics.Canvas
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView

class HtmlLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = HtmlWallpaperEngine()

    inner class HtmlWallpaperEngine : Engine() {
        private var webView: WebView? = null
        private val handler = Handler(Looper.getMainLooper())
        private var visible = false
        private var widthPx = 1080
        private var heightPx = 1920

        private val drawRunner = object : Runnable {
            override fun run() {
                drawFrame()
                if (visible) {
                    handler.postDelayed(this, 16L)
                }
            }
        }

        @SuppressLint("SetJavaScriptEnabled")
        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)

            handler.post {
                val wv = WebView(applicationContext).apply {
                    setBackgroundColor(Color.parseColor("#020403"))
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        allowFileAccess = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                    }
                    loadUrl("file:///android_asset/index.html")
                }
                layoutWebView(wv, widthPx, heightPx)
                webView = wv
            }
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder,
            format: Int,
            width: Int,
            height: Int
        ) {
            super.onSurfaceChanged(holder, format, width, height)
            widthPx = width
            heightPx = height
            handler.post {
                webView?.let { layoutWebView(it, width, height) }
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            handler.removeCallbacks(drawRunner)
            if (visible) {
                handler.post { webView?.onResume() }
                handler.post(drawRunner)
            } else {
                handler.post { webView?.onPause() }
            }
        }

        override fun onTouchEvent(event: MotionEvent) {
            super.onTouchEvent(event)
            val copy = MotionEvent.obtain(event)
            handler.post {
                webView?.dispatchTouchEvent(copy)
                copy.recycle()
            }
        }

        private fun layoutWebView(wv: WebView, w: Int, h: Int) {
            val wSpec = View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY)
            val hSpec = View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)
            wv.measure(wSpec, hSpec)
            wv.layout(0, 0, w, h)
        }

        private fun drawFrame() {
            val holder = surfaceHolder ?: return
            val wv = webView ?: return
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    wv.draw(canvas)
                }
            } catch (_: Throwable) {
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Throwable) {
                    }
                }
            }
        }

        override fun onDestroy() {
            handler.removeCallbacks(drawRunner)
            handler.post {
                webView?.destroy()
                webView = null
            }
            super.onDestroy()
        }
    }
}
