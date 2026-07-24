package com.churchkoncho.app.util;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.text.style.UnderlineSpan;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkdownUtils {

    public static SpannableStringBuilder render(String text, int textColor, int codeColor, int linkColor) {
        if (text == null || text.isEmpty()) return new SpannableStringBuilder("");

        SpannableStringBuilder sb = new SpannableStringBuilder(text);

        applyPattern(sb, Pattern.compile("\\*\\*(.+?)\\*\\*"), 1, new StyleSpan(android.graphics.Typeface.BOLD));
        applyPattern(sb, Pattern.compile("\\*(.+?)\\*"), 1, new StyleSpan(android.graphics.Typeface.ITALIC));
        applyPattern(sb, Pattern.compile("__(.+?)__"), 1, new UnderlineSpan());
        applyPattern(sb, Pattern.compile("~~(.+?)~~"), 1, new android.text.style.StrikethroughSpan());

        applyPattern(sb, Pattern.compile("`([^`]+)`"), 1,
                new TypefaceSpan("monospace"),
                new AbsoluteSizeSpan(13, true),
                new ForegroundColorSpan(codeColor));

        applyPattern(sb, Pattern.compile("```([\\s\\S]*?)```"), 0,
                new TypefaceSpan("monospace"),
                new AbsoluteSizeSpan(13, true),
                new ForegroundColorSpan(codeColor));

        applyPattern(sb, Pattern.compile("\\[([^\\]]+)\\]\\([^)]+\\)"), 1,
                new ForegroundColorSpan(linkColor),
                new UnderlineSpan());

        applyPattern(sb, Pattern.compile("^(#{1,6})\\s+(.+)$", Pattern.MULTILINE), 2,
                new StyleSpan(android.graphics.Typeface.BOLD),
                new RelativeSizeSpan(1.3f));

        applyPattern(sb, Pattern.compile("^(\\*\\s|\\-\\s|\\d+\\.\\s)(.+)$", Pattern.MULTILINE), 2,
                new ForegroundColorSpan(linkColor));

        return sb;
    }

    private static void applyPattern(SpannableStringBuilder sb, Pattern pattern, int group, Object... spans) {
        Matcher matcher = pattern.matcher(sb.toString());
        int lastEnd = 0;
        while (matcher.find()) {
            int start = matcher.start(group);
            int end = matcher.end(group);
            for (Object span : spans) {
                sb.setSpan(span, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
    }
}
