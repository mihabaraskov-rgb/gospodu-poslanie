package ru.gospodu.poslanie;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String PREFS = "prayerbook_settings";
    private static final String LANG_KEY = "language";
    private static final String THEME_KEY = "theme";
    private static final String FONT_KEY = "font";
    private int language = 0;
    private int theme = 0;
    private int font = 0;
    private LinearLayout content;
    private boolean[] expanded = new boolean[5];
    private boolean specialThanksExpanded = false;

    private final String[] languageNames = {
        "Русский", "Дореформенный", "Старославянский", "Церковнославянский"
    };
    private final String[] themeNames = {
        "Монастырская", "Тёмная"
    };
    private final String[] fontNames = {
        "Книжный", "Современный", "Лёгкий", "Компактный", "Выразительный", "Моноширинный"
    };
    private final String[] fontFamilies = {
        "serif", "sans-serif", "sans-serif-light", "sans-serif-condensed", "sans-serif-medium", "monospace"
    };

    private final String[][] categories = {
        {"Утренние молитвы", "Молитвы на день", "О близких", "В трудный час", "Вечерние молитвы"},
        {"Утреннія молитвы", "Молитвы на день", "О ближнихъ", "Въ трудный часъ", "Вечернія молитвы"},
        {"Молитвы заутра", "Молитвы дне", "О ближних", "В час напасти", "Молитвы вечера"},
        {"Молитвы утренния", "Молитвы дневныя", "О ближних", "В час скорби", "Молитвы вечерния"}
    };

    private final String[][][] prayers = {
        {
            {"Господи, благодарю Тебя за новый день. Направь мои мысли и поступки к добру, даруй мир сердцу и мудрость во всём.",
             "Господи, благослови начало моего дня. Помоги мне быть внимательным, терпеливым и благодарным."},
            {"Господи, будь со мною во всех делах сегодняшних. Сохрани от ошибок и научи поступать по совести.",
             "Отче Небесный, даруй силы для добрых трудов и мирное сердце среди забот."},
            {"Господи, храни моих родных и друзей. Даруй им здравие, утешение и Свою благую помощь.",
             "Милосердный Боже, благослови тех, кого я люблю. Научи меня заботиться о них с любовью и терпением."},
            {"Господи, когда мне трудно, укрепи моё сердце. Помоги не терять надежды и увидеть верный путь.",
             "Боже милостивый, даруй мне спокойствие, рассудительность и силы пройти через испытание."},
            {"Господи, благодарю Тебя за всё пережитое сегодня. Прости мои ошибки и даруй тихий, мирный сон.",
             "В руки Твои предаю этот день и наступающую ночь. Сохрани меня и всех моих близких."}
        },
        {
            {"Господи, благодарю Тебя за новый день. Направь мои мысли и поступки к добру, даруй миръ сердцу и мудрость во всёмъ.",
             "Господи, благослови начало моего дня. Помоги мнѣ быть внимательнымъ, терпѣливымъ и благодарнымъ."},
            {"Господи, будь со мною во всѣхъ дѣлахъ сегодняшнихъ. Сохрани отъ ошибокъ и научи поступать по совѣсти.",
             "Отче Небесный, даруй силы для добрыхъ трудовъ и мирное сердце среди заботъ."},
            {"Господи, храни моихъ родныхъ и друзей. Даруй имъ здравіе, утѣшеніе и Свою благую помощь.",
             "Милосердный Боже, благослови тѣхъ, кого я люблю. Научи меня заботиться о нихъ съ любовію и терпѣніемъ."},
            {"Господи, когда мнѣ трудно, укрѣпи моё сердце. Помоги не терять надежды и узрѣть вѣрный путь.",
             "Боже милостивый, даруй мнѣ спокойствіе, разсудительность и силы пройти черезъ испытаніе."},
            {"Господи, благодарю Тебя за всё пережитое сегодня. Прости мои ошибки и даруй тихій, мирный сонъ.",
             "Въ руки Твои предаю сей день и наступающую ночь. Сохрани меня и всѣхъ моихъ близкихъ."}
        },
        {
            {"Господи, благодарю Тя за день сей. Настави мя на путь добра и сохрани сердце мое в мире.",
             "Господи, благослови начало дня моего; даруй ми разум чист и помысл благ."},
            {"Господи, буди со мною во всех делех моих. Научи мя творити добро и поступати по правде.",
             "Отче Небесный, подаждь ми силы на труды благия и терпение во всяком деле."},
            {"Господи, помози родным моим и ближним. Даруй им мир, здравие и милость Твою.",
             "Боже благий, благослови любящих мя и научи мя заботитися о них."},
            {"Господи, в час труден укрепи мя. Не остави мя без надежды и покажи путь правый.",
             "Боже милостивый, даруй ми тишину душевную, мудрость и терпение."},
            {"Благодарю Тя, Господи, за вся благая дне сего. Прости прегрешения моя и даруй мирный сон.",
             "В руце Твои предаю вечер сей и нощь грядущую. Сохрани мя и ближних моих."}
        },
        {
            {"Господи Вседержителю, благодарю Тя за дарование дне сего. Настави мя на путь благий и укрепи в делании добра.",
             "Благослови, Господи, начало дня моего; даруй ми сердце мирно, помышления чистыя и разумение."},
            {"Господи, пребуди со мною во всех делех моих. Сохрани мя от неправды и настави творити волю Твою.",
             "Отче Небесный, подаждь ми силы на труды благия и терпение во всяком деле."},
            {"Господи милостивый, помяни сродники моя и други. Даруй им здравие, мир и Твою благую помощь.",
             "Боже благий, благослови любящих мя и научи мя служити им любовию и смирением."},
            {"Господи, в скорби моей укрепи мя. Не остави сердца моего без надежды и укажи путь правый.",
             "Боже милосердый, даруй ми тишину душевную, мудрость и терпение в испытании."},
            {"Благодарю Тя, Господи, за вся благая и трудная дне сего. Прости согрешения моя и даруй мирный сон.",
             "В руце Твои предаю вечер сей и нощь грядущую. Сохрани мя и ближних моих."}
        }
    };

    private int[] palette() {
        switch (theme) {
            case 1: return new int[]{0xFF17191B, 0xFFE8E1D2, 0xFFB7A58A, 0xFF25292D, 0xFFF4EBDD, 0xFFC5A66B, 0xFF34383B};
            default: return new int[]{0xFF11180F, 0xFFE9E0C6, 0xFFC8C0A5, 0xFF45482E, 0xFFE7DFC2, 0xFFBDA66A, 0xFF343B29};
        }
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius, int strokeColor) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (strokeColor != 0) d.setStroke(dp(1), strokeColor);
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setShadowLayer(0, 0, 0, Color.TRANSPARENT);
        return t;
    }

    private Button makeButton(String label, int bg, int fg) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(fg);
        b.setShadowLayer(0, 0, 0, Color.TRANSPARENT);
        b.setTypeface(Typeface.create(fontFamilies[font], Typeface.NORMAL));
        b.setAllCaps(false);
        b.setBackground(shape(bg, 18, 0));
        b.setPadding(dp(12), dp(4), dp(12), dp(4));
        return b;
    }

    private void hideSystemBars() {
        getWindow().getDecorView().setSystemUiVisibility(
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
            | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        hideSystemBars();
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        language = prefs.getInt(LANG_KEY, -1);
        theme = prefs.getInt(THEME_KEY, 0);
        font = prefs.getInt(FONT_KEY, 0);
        if (font < 0 || font >= fontNames.length) font = 0;
        if (theme < 0 || theme >= themeNames.length) {
            theme = 0;
            prefs.edit().putInt(THEME_KEY, theme).apply();
        }
        if (language < 0 || language >= languageNames.length) {
            chooseLanguage(true);
        } else {
            showMainScreen();
        }
    }

    private void chooseLanguage(boolean firstRun) {
        new AlertDialog.Builder(this)
            .setTitle(firstRun ? "Выберите язык молитв" : "Язык молитв")
            .setSingleChoiceItems(languageNames, language, (dialog, which) -> {
                language = which;
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putInt(LANG_KEY, language).apply();
                dialog.dismiss();
                showMainScreen();
            })
            .setCancelable(!firstRun)
            .show();
    }

    private void chooseFont() {
        new AlertDialog.Builder(this)
            .setTitle("Шрифт приложения")
            .setSingleChoiceItems(fontNames, font, (dialog, which) -> {
                font = which;
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putInt(FONT_KEY, font).apply();
                dialog.dismiss();
                showSettingsScreen();
            })
            .setNegativeButton("Отмена", null)
            .show();
    }

    private void chooseTheme() {
        new AlertDialog.Builder(this)
            .setTitle("Цветовая тема")
            .setSingleChoiceItems(themeNames, theme, (dialog, which) -> {
                theme = which;
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putInt(THEME_KEY, theme).apply();
                dialog.dismiss();
                showMainScreen();
            })
            .setNegativeButton("Отмена", null)
            .show();
    }

    private void showMainScreen() {
        showPrayerScreen();
    }

    private void showPrayerScreen() {
        int[] c = palette();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), 0, dp(18), dp(12));
        page.setBackgroundColor(c[0]);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(42), dp(18), dp(28));
        root.setBackgroundColor(c[0]);
        scroll.addView(root, new ScrollView.LayoutParams(-1, -2));
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView title = text("Господу Посланіе", 30, c[1]);
        title.setTypeface(Typeface.create(fontFamilies[font], Typeface.BOLD));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView greeting = text("Мир вам! Добро пожаловать в молитвослов.\nВыберите категорию и найдите молитву, близкую вашему сердцу.", 16, c[2]);
        greeting.setTypeface(Typeface.create(fontFamilies[font], Typeface.NORMAL));
        greeting.setGravity(Gravity.CENTER);
        greeting.setPadding(dp(10), dp(10), dp(10), dp(14));
        root.addView(greeting);

        Button themeButton = makeButton("Тема: " + themeNames[theme] + "  ·  Изменить", c[3], c[4]);
        themeButton.setOnClickListener(v -> chooseTheme());
        root.addView(themeButton, new LinearLayout.LayoutParams(-1, -2));

        content = root;
        for (int i = 0; i < categories[language].length; i++) addCategory(i, c);
        page.addView(makeNavigation(false, c), new LinearLayout.LayoutParams(-1, -2));
        setContentView(page);
    }

    private void addSpecialThanks(int[] c) {
        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(14), dp(12), dp(14), dp(10));
        section.setBackground(shape(c[3], 22, c[6]));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(14);
        content.addView(section, sp);

        TextView heading = text((specialThanksExpanded ? "⌄  " : "›  ") + "Особая благодарность", 22, c[1]);
        heading.setTypeface(Typeface.create(fontFamilies[font], Typeface.BOLD));
        heading.setPadding(dp(2), dp(4), dp(2), dp(9));
        heading.setOnClickListener(v -> {
            specialThanksExpanded = !specialThanksExpanded;
            showPrayerScreen();
        });
        section.addView(heading);

        if (!specialThanksExpanded) return;

        TextView thanks = text(
            "Кодеры: Чат жпт.\n" +
            "Главный еблан, который ничего не делал, кроме как выёбывался на Чат ЖПТ: Огрызок.\n" +
            "Далбаёбы, которые попали по блату:\n" +
            "Данил (Еблан)\n" +
            "Богдан (Особый экземпляр)\n" +
            "Игорь (Ишак)",
            17, c[4]
        );
        thanks.setTypeface(Typeface.create(fontFamilies[font], Typeface.NORMAL));
        thanks.setLineSpacing(dp(4), 1.0f);
        thanks.setIncludeFontPadding(false);
        section.addView(thanks);
    }

    private void showSettingsScreen() {
        int[] c = palette();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(42), dp(18), dp(12));
        page.setBackgroundColor(c[0]);

        TextView title = text("Настройки", 28, c[1]);
        title.setTypeface(Typeface.create(fontFamilies[font], Typeface.BOLD));
        title.setGravity(Gravity.CENTER);
        page.addView(title);

        Button languageButton = makeButton("Язык молитв: " + languageNames[language] + "  ·  Изменить", c[3], c[4]);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(20);
        page.addView(languageButton, lp);
        languageButton.setOnClickListener(v -> chooseLanguage(false));

        Button fontButton = makeButton("Шрифт: " + fontNames[font] + "  ·  Изменить", c[3], c[4]);
        LinearLayout.LayoutParams fontLp = new LinearLayout.LayoutParams(-1, -2);
        fontLp.topMargin = dp(12);
        page.addView(fontButton, fontLp);
        fontButton.setOnClickListener(v -> chooseFont());

        content = page;
        addSpecialThanks(c);

        page.addView(new android.view.View(this), new LinearLayout.LayoutParams(1, 0, 1));
        page.addView(makeNavigation(true, c), new LinearLayout.LayoutParams(-1, -2));
        setContentView(page);
    }

    private LinearLayout makeNavigation(boolean settingsSelected, int[] c) {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setPadding(dp(8), dp(6), dp(8), dp(6));
        nav.setBackground(shape(c[3], 18, c[6]));

        Button prayersTab = makeButton("Молитвы", settingsSelected ? c[3] : c[5], settingsSelected ? c[4] : Color.WHITE);
        Button settingsTab = makeButton("Настройки", settingsSelected ? c[5] : c[3], settingsSelected ? Color.WHITE : c[4]);
        prayersTab.setElevation(0f);
        settingsTab.setElevation(0f);
        prayersTab.setStateListAnimator(null);
        settingsTab.setStateListAnimator(null);
        nav.addView(prayersTab, new LinearLayout.LayoutParams(0, dp(48), 1));
        LinearLayout.LayoutParams settingsLp = new LinearLayout.LayoutParams(0, dp(48), 1);
        settingsLp.leftMargin = dp(8);
        nav.addView(settingsTab, settingsLp);
        prayersTab.setOnClickListener(v -> showPrayerScreen());
        settingsTab.setOnClickListener(v -> showSettingsScreen());
        return nav;
    }

    private void addCategory(int index, int[] c) {
        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(14), dp(12), dp(14), dp(5));
        section.setBackground(shape(c[3], 22, c[6]));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(14);
        content.addView(section, sp);

        TextView heading = text((expanded[index] ? "⌄  " : "›  ") + categories[language][index], 22, c[1]);
        heading.setTypeface(Typeface.create(fontFamilies[font], Typeface.BOLD));
        heading.setPadding(dp(2), dp(4), dp(2), dp(9));
        heading.setOnClickListener(v -> {
            expanded[index] = !expanded[index];
            showPrayerScreen();
        });
        section.addView(heading);

        if (!expanded[index]) return;

        for (int j = 0; j < 2; j++) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(13), dp(14), dp(13));
            card.setBackground(shape(c[0], 18, c[6]));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.bottomMargin = dp(9);
            section.addView(card, cp);

            TextView prayer = text(prayers[language][index][j], 18, c[4]);
            prayer.setTypeface(Typeface.create(fontFamilies[font], Typeface.NORMAL));
            prayer.setLineSpacing(dp(4), 1.0f);
            prayer.setIncludeFontPadding(false);
            card.addView(prayer);
        }
    }
}
