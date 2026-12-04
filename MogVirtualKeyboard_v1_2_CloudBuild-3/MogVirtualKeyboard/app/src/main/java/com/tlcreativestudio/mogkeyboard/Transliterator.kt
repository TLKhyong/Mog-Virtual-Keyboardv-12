package com.tlcreativestudio.mogkeyboard

import android.content.Context
import org.json.JSONObject

/**
 * Mog Roman-to-Arakanese Unicode transliterator.
 * Longest-match parsing is used for digraphs/trigraphs.
 * Special suffix shortcuts: ; = asat, ^ = creaky mark, : = high tone, ~ = anusvara.
 */
class Transliterator(context: Context) {
    private val consonants = linkedMapOf<String, String>()
    private val independentVowels = linkedMapOf<String, String>()
    private val vowelSigns = linkedMapOf<String, String>()
    private val medials = linkedMapOf<String, String>()
    private val stacked = linkedMapOf<String, String>()
    private val specialInput = linkedMapOf<String, String>()
    private val words = mutableListOf<Pair<String, String>>()

    init {
        val root = JSONObject(context.assets.open("roman_map.json").bufferedReader().use { it.readText() })
        loadMap(root.optJSONObject("consonants"), consonants)
        loadMap(root.optJSONObject("independent_vowels"), independentVowels)
        loadMap(root.optJSONObject("vowel_signs"), vowelSigns)
        loadMap(root.optJSONObject("medials"), medials)
        loadMap(root.optJSONObject("stacked_consonants"), stacked)
        loadMap(root.optJSONObject("special_input"), specialInput)

        val dict = JSONObject(context.assets.open("dictionary.json").bufferedReader().use { it.readText() })
        val arr = dict.optJSONArray("words")
        if (arr != null) for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i)
            words += item.getString("roman").lowercase() to item.getString("script")
        }
    }

    private fun loadMap(obj: JSONObject?, target: MutableMap<String, String>) {
        if (obj == null) return
        val it = obj.keys()
        while (it.hasNext()) {
            val key = it.next()
            target[key.lowercase()] = obj.getString(key)
        }
    }

    private fun longestMatch(input: String, index: Int, keys: Collection<String>): String? =
        keys.sortedByDescending { it.length }.firstOrNull {
            index + it.length <= input.length &&
            input.regionMatches(index, it, 0, it.length, ignoreCase = true)
        }

    fun convert(input: String): String {
        val s = input.lowercase()
        val out = StringBuilder()
        var i = 0

        while (i < s.length) {
            if (s[i].isWhitespace()) {
                out.append(s[i]); i++; continue
            }

            // Special marks can be entered as standalone suffix shortcuts.
            val specialAtStart = longestMatch(s, i, specialInput.keys)
            if (specialAtStart != null) {
                out.append(specialInput[specialAtStart])
                i += specialAtStart.length
                continue
            }

            val independent = longestMatch(s, i, independentVowels.keys)
            val stack = longestMatch(s, i, stacked.keys)
            val consonant = longestMatch(s, i, consonants.keys)

            if (stack != null) {
                out.append(stacked[stack])
                i += stack.length
                appendSpecialSuffixes(s, out, i).also { i = it }
                continue
            }

            if (consonant == null) {
                if (independent != null) {
                    out.append(independentVowels[independent])
                    i += independent.length
                } else {
                    out.append(s[i]); i++
                }
                appendSpecialSuffixes(s, out, i).also { i = it }
                continue
            }

            out.append(consonants[consonant])
            i += consonant.length

            val medial = longestMatch(s, i, medials.keys)
            if (medial != null) {
                out.append(medials[medial])
                i += medial.length
            }

            val vowel = longestMatch(s, i, vowelSigns.keys)
            if (vowel != null) {
                out.append(vowelSigns[vowel])
                i += vowel.length
            }

            i = appendSpecialSuffixes(s, out, i)
        }
        return out.toString()
    }

    private fun appendSpecialSuffixes(input: String, out: StringBuilder, start: Int): Int {
        var i = start
        while (i < input.length) {
            val mark = longestMatch(input, i, specialInput.keys) ?: break
            out.append(specialInput[mark])
            i += mark.length
        }
        return i
    }

    fun suggestions(prefix: String): List<Pair<String, String>> =
        words.filter { it.first.startsWith(prefix.lowercase()) }.take(5)
}
