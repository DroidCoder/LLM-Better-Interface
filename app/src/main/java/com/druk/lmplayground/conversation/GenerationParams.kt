
package com.druk.lmplayground.conversation

data class GenerationParams(
    val contextSize: Int = 4096,
    val temperature: Float = 0.8f,
    val topP: Float = 0.95f,
    val repetitionPenalty: Float = 1.0f,
    val topK: Int = 40,
    val minP: Float = 0.05f,
    val seed: Int = -1,
    val thinkingBudget: Int = contextSize / 4,
    val imageMaxTokens: Int = 256,
    val kvCacheType: Int = 1,
    val speculative: Boolean = false,

    // Penalty controls. Defaults preserve the current native sampler behaviour.
    val penaltyLastN: Int = 256,
    val frequencyPenalty: Float = 0f,
    val presencePenalty: Float = 0f
) {
    fun toMap(): Map<String, Float> = mapOf(
        "contextSize" to contextSize.toFloat(),
        "temperature" to temperature,
        "topP" to topP,
        "repetitionPenalty" to repetitionPenalty,
        "topK" to topK.toFloat(),
        "minP" to minP,
        "seed" to seed.toFloat(),
        "thinkingBudget" to thinkingBudget.toFloat(),
        "imageMaxTokens" to imageMaxTokens.toFloat(),
        "kvCacheType" to kvCacheType.toFloat(),
        "speculative" to (if (speculative) 1f else 0f),
        "penaltyLastN" to penaltyLastN.toFloat(),
        "frequencyPenalty" to frequencyPenalty,
        "presencePenalty" to presencePenalty
    )

    companion object {
        const val IMAGE_DETAIL_MIN = 96
        const val IMAGE_DETAIL_MAX = 320
        const val IMAGE_DETAIL_STEP = 32
        const val SPEC_N_DRAFT = 3

        fun fromMap(map: Map<String, Float>): GenerationParams {
            val contextSize = map["contextSize"]?.toInt() ?: 4096
            return GenerationParams(
                contextSize = contextSize,
                temperature = map["temperature"] ?: 0.8f,
                topP = map["topP"] ?: 0.95f,
                repetitionPenalty = map["repetitionPenalty"] ?: 1.0f,
                topK = map["topK"]?.toInt() ?: 40,
                minP = map["minP"] ?: 0.05f,
                seed = map["seed"]?.toInt() ?: -1,
                thinkingBudget = map["thinkingBudget"]?.toInt() ?: (contextSize / 4),
                imageMaxTokens = (map["imageMaxTokens"]?.toInt() ?: 256)
                    .coerceIn(IMAGE_DETAIL_MIN, IMAGE_DETAIL_MAX),
                kvCacheType = map["kvCacheType"]?.toInt() ?: 1,
                speculative = (map["speculative"] ?: 0f) >= 0.5f,
                penaltyLastN = (map["penaltyLastN"]?.toInt() ?: 256)
                    .coerceIn(1, 2048),
                frequencyPenalty = (map["frequencyPenalty"] ?: 0f)
                    .coerceIn(-2f, 2f),
                presencePenalty = (map["presencePenalty"] ?: 0f)
                    .coerceIn(-2f, 2f)
            )
        }
    }
}
