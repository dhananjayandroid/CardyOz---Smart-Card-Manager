package com.apprerum.creditcardtracker.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.apprerum.creditcardtracker.BuildConfig

@Composable
fun AdBanner(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                // Use Test ID for debug builds, Production ID for release
                // Test Ad Unit ID: ca-app-pub-3940256099942544/6300978111
                adUnitId = if (BuildConfig.DEBUG) {
                    BuildConfig.ADMOB_BANNER_ID_TEST
                } else {
                    BuildConfig.ADMOB_BANNER_ID_PROD
                }
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}
