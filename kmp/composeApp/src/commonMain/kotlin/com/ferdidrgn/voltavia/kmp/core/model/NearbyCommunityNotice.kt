package com.ferdidrgn.voltavia.kmp.core.model

enum class NoticeTone { Info, Warning, Error }

data class NearbyCommunityNotice(
    val message: String,
    val tone: NoticeTone,
)
