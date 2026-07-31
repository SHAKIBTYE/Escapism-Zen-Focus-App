package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DarkZenAmber
import com.example.ui.theme.DarkZenBg
import com.example.ui.theme.DarkZenTextPrimary
import com.example.ui.theme.DarkZenTextSecondary
import com.example.ui.theme.SerifFamily
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onboardingComplete: Boolean,
    onNavigateToHome: () -> Unit,
    onNavigateToOnboarding: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "splashAlpha"
    )

    val currentOnboardingComplete by rememberUpdatedState(onboardingComplete)
    val currentOnNavigateToHome by rememberUpdatedState(onNavigateToHome)
    val currentOnNavigateToOnboarding by rememberUpdatedState(onNavigateToOnboarding)

    LaunchedEffect(Unit) {
        visible = true
        delay(5000L) // Exactly 5000ms hold as per PRD
        if (currentOnboardingComplete) {
            currentOnNavigateToHome()
        } else {
            currentOnNavigateToOnboarding()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkZenBg)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.alpha(alpha)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_escapism_logo),
                contentDescription = "Escapism Logo",
                modifier = Modifier.size(120.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Escapism",
                fontFamily = SerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = DarkZenTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Save time. Avoid distractions.",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 14.sp,
                color = DarkZenTextSecondary
            )
        }

        CircularProgressIndicator(
            color = DarkZenAmber,
            strokeWidth = 2.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .size(32.dp)
                .alpha(alpha)
        )
    }
}
