package de.utrost.textr

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.Window
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Keep native layout and accessibility node payloads bounded even for a 5 MiB source. */
internal class AccessibleSourcePages(private val source: String) {
    private val boundaries = buildList {
        add(0)
        var start = 0
        while (start < source.length) {
            var end = (start + PAGE_SIZE).coerceAtMost(source.length)
            if (end < source.length) {
                if (Character.isLowSurrogate(source[end])) end--
                if (source[end - 1] == '\r' && source[end] == '\n') end--
                // Prefer a line break without generating many short pages.
                for (offset in end - 1 downTo start + PAGE_SIZE / 2) {
                    if (source[offset] == '\n' || source[offset] == '\r' && source[offset + 1] != '\n') {
                        end = offset + 1
                        break
                    }
                }
            }
            add(end)
            start = end
        }
        if (source.isEmpty()) add(0)
    }

    val count get() = boundaries.size - 1
    operator fun get(page: Int) = source.substring(boundaries[page], boundaries[page + 1])

    companion object {
        const val PAGE_SIZE = 4_000
    }
}

internal class AccessibleSourceDialog(
    context: Context,
    source: String,
    dark: Boolean,
    fontSize: Int,
    lineSpacing: Int,
    restored: Bundle?,
    shareLabel: Int,
    share: () -> Unit,
) : Dialog(context) {
    private val pages = AccessibleSourcePages(source)
    private var page = (restored?.getInt("page") ?: 0).coerceIn(0, pages.count - 1)
    private val textColor = Color.parseColor(if (dark) "#E3E9E5" else "#202923")
    private val surfaceColor = Color.parseColor(if (dark) "#171C1A" else "#FAFAF7")
    private val status = TextView(context).apply {
        setTextColor(textColor)
        accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
    }
    private val text = TextView(context).apply {
        id = R.id.accessible_source_text
        setTextColor(textColor)
        textSize = fontSize.toFloat()
        typeface = Typeface.MONOSPACE
        setLineSpacing(0f, lineSpacing / 100f)
        setTextIsSelectable(true)
        isSaveEnabled = false
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
    }
    private val scroll = ScrollView(context).apply { addView(text) }
    private val previous = action(R.string.accessible_source_previous) { showPage(page - 1) }
    private val next = action(R.string.accessible_source_next) { showPage(page + 1) }
    private val body = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        fitsSystemWindows = true
        importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        setBackgroundColor(surfaceColor)
        val padding = (12 * resources.displayMetrics.density).toInt()
        setPadding(padding, padding, padding, padding)
        addView(TextView(context).apply {
            setText(R.string.accessible_source_title)
            textSize = 20f
            setTextColor(textColor)
            isAccessibilityHeading = true
        })
        addView(status)
        addView(scroll, LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f))
        if (pages.count > 1) addView(actionRow(previous, next))
        addView(actionRow(action(shareLabel) { dismiss(); share() }, action(R.string.done) { dismiss() }))
    }

    init {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setTitle(R.string.accessible_source_title)
        showPage(page)
        setOnShowListener {
            window?.setLayout(MATCH_PARENT, MATCH_PARENT)
            scroll.post { scroll.scrollTo(0, restored?.getInt("scroll") ?: 0) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(body)
    }

    private fun action(label: Int, onClick: () -> Unit) = Button(context).apply {
        setText(label)
        isAllCaps = false
        setOnClickListener { onClick() }
    }

    private fun actionRow(vararg buttons: Button) = LinearLayout(context).apply {
        for (button in buttons) addView(button, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
    }

    private fun showPage(index: Int) {
        page = index.coerceIn(0, pages.count - 1)
        text.text = pages[page]
        status.text = when {
            text.text.isEmpty() -> context.getString(R.string.accessible_source_empty)
            pages.count > 1 -> context.getString(R.string.accessible_source_page, page + 1, pages.count)
            else -> ""
        }
        status.visibility = if (status.text.isEmpty()) View.GONE else View.VISIBLE
        previous.isEnabled = page > 0
        next.isEnabled = page < pages.count - 1
        scroll.scrollTo(0, 0)
    }

    fun readingState() = Bundle().apply {
        putInt("page", page)
        putInt("scroll", scroll.scrollY)
    }
}
