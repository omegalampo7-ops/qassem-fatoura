package com.qassem.fatoura

import android.app.Application
import co.notix.interstitial.InterstitialLoader
import co.notix.interstitial.NotixInterstitial
import co.notix.push.NotixPush

class App : Application() {
  override fun onCreate() {
    super.onCreate()
    if (!AdsConfig.enabled) return
    try {
      if (AdsConfig.NOTIX_APP_ID.isNotBlank() && AdsConfig.NOTIX_TOKEN.isNotBlank()) {
        NotixPush.init(context = this, notixAppId = AdsConfig.NOTIX_APP_ID, notixToken = AdsConfig.NOTIX_TOKEN)
      }
      interstitialLoader = NotixInterstitial.createLoader(zoneId = AdsConfig.INTERSTITIAL_ZONE_ID)
      interstitialLoader?.startLoading()
    } catch (e: Throwable) {
      // An ad is never allowed to take the app down with it.
      interstitialLoader = null
    }
  }

  companion object {
    var interstitialLoader: InterstitialLoader? = null
      private set

    /** Called at a natural break (after the result is copied), never while numbers are being typed. */
    fun showInterstitialIfReady() {
      val loader = interstitialLoader ?: return
      try {
        loader.doOnNextAvailable { result -> result?.let { NotixInterstitial.show(it) } }
      } catch (e: Throwable) { }
    }
  }
}
