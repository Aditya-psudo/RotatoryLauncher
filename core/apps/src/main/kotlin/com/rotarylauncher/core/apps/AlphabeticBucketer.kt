package com.rotarylauncher.core.apps

import android.icu.text.AlphabeticIndex
import java.util.Locale

class AlphabeticBucketer(
    private val locale: Locale = Locale.getDefault()
) {
    private val index: AlphabeticIndex.ImmutableIndex<*> by lazy {
        val builder = AlphabeticIndex<Unit>(locale)
        if (locale.language != Locale.ENGLISH.language) {
            builder.addLabels(Locale.ENGLISH)
        }
        builder.buildImmutableIndex()
    }

    fun bucketLabels(): List<String> {
        val labels = mutableListOf<String>()
        for (i in 0 until index.bucketCount) {
            val bucket = index.getBucket(i)
            val label = bucket.label
            val type = bucket.labelType
            if (type == AlphabeticIndex.Bucket.LabelType.NORMAL && label.isNotBlank()) {
                labels.add(label)
            }
        }
        if ("#" !in labels) {
            labels.add("#")
        }
        return labels
    }

    fun bucketFor(label: String): String {
        val trimmed = label.trim()
        if (trimmed.isEmpty()) return "#"
        val bucketIdx = index.getBucketIndex(trimmed)
        val bucket = index.getBucket(bucketIdx)
        return when (bucket.labelType) {
            AlphabeticIndex.Bucket.LabelType.NORMAL -> bucket.label.ifBlank { "#" }
            else -> "#"
        }
    }
}
