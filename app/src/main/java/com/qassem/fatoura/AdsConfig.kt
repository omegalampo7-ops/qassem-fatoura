package com.qassem.fatoura

/**
 * The Monetag In-App credentials. They stay empty until the app exists on the Monetag side; while
 * the zone id is empty the SDK is never started, so the app behaves exactly as it did before ads.
 */
object AdsConfig {
  const val NOTIX_APP_ID = ""
  const val NOTIX_TOKEN = ""
  const val INTERSTITIAL_ZONE_ID = ""

  val enabled: Boolean get() = INTERSTITIAL_ZONE_ID.isNotBlank()
}
