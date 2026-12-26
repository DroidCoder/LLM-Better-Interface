
package com.druk.llamacpp

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Cross-process parcelable mirroring the C++ `SamplerParams` struct.
 *
 * Sent over AIDL when the app creates a generation session in the
 * `:llama` process. Field names and meanings match the JNI signature
 * of `NativeLlamaModel.createSession`.
 */
@Parcelize
data class SamplerParams(
    val contextSize: Int,
    val temperature: Float,
    val topP: Float,
    val repetitionPenalty: Float,
    val topK: Int,
    val minP: Float,
    val seed: Int,
    val thinkingBudget: Int,
    val systemPrompt: String,
    /** KV-cache quantization: 0 = F16, 1 = Q8_0, 2 = Q4_0. */
    val kvCacheType: Int = 0,
    /** Experimental self-MTP speculative decoding. */
    val speculativeEnabled: Boolean = false,
    /** Max draft tokens per MTP verify step. */
    val specNDraft: Int = 0,
    /** Number of previous tokens considered by penalty samplers. */
    val penaltyLastN: Int = 256,
    /** Penalty proportional to how often a token appeared. */
    val frequencyPenalty: Float = 0f,
    /** Penalty applied once a token has appeared at least once. */
    val presencePenalty: Float = 0f
) : Parcelable
