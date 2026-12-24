package com.jarvis.topper.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brand & Accent Colors
val JarvisCyan = Color(0xFF00E5FF)         // Primary
val JarvisPurple = Color(0xFFBB86FC)       // Secondary

// Background & Surface Hierarchy
val JarvisDarkBg = Color(0xFF0A0E1A)       // Main background
val JarvisCardBg = Color(0xFF141B2D)       // Card surfaces
val JarvisSurfaceLight = Color(0xFF1E2A45) // Elevated surfaces

// Semantic Status Indicators
val JarvisGreen = Color(0xFF00E676)        // Success / strong
val JarvisOrange = Color(0xFFFF9100)       // Warning / medium
val JarvisRed = Color(0xFFFF1744)          // Critical / weak

// Typography Colors
val JarvisTextPrimary = Color(0xFFE0E6ED)
val JarvisTextSecondary = Color(0xFF8892A4)

// Holographic Glow Overlays
val JarvisGlowCyan = JarvisCyan.copy(alpha = 0.3f)
val JarvisGlowPurple = JarvisPurple.copy(alpha = 0.2f)
