package com.nuvio.tv.ui.screens.detail

enum class LikeHeartButton(val rating: Int) { Like(8), Heart(10) }

/** Watchly reads MDBList: >= 9 is "loved", 7..8.9 is "liked". */
data class LikeHeartState(val likeLit: Boolean, val heartLit: Boolean) {
    companion object {
        fun from(currentRating: Int?) = LikeHeartState(
            likeLit = currentRating != null && currentRating in 7..8,
            heartLit = currentRating != null && currentRating >= 9
        )
    }
}

/** Rating to send when [button] is pressed; null removes the rating. */
fun nextRating(button: LikeHeartButton, currentRating: Int?): Int? {
    val state = LikeHeartState.from(currentRating)
    return when (button) {
        LikeHeartButton.Like -> if (state.likeLit) null else button.rating
        LikeHeartButton.Heart -> if (state.heartLit) null else button.rating
    }
}
