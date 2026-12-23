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
    private int language = 0;
    private int theme = 0;
    private LinearLayout content;

    private final String[] languageNames = {
        "Русский", "Дореформенный", "Старославянский", "Церковнославянский"
    };
    private final String[] themeNames = {
        "Пергаментная", "Тёмная", "Ночная", "Монастырская"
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
            case 1: return new int[]{0xFF202329, 0xFFE8E1D2, 0xFFB7A58A, 0xFF303640, 0xFFF4EBDD, 0xFFC5A66B};
            case 2: return new int[]{0xFF111827, 0xFFE4EAF4, 0xFF9EABC2, 0xFF1D293B, 0xFFF0F4FA, 0xFF91A9D0};
            case 3: return new int[]{0xFFE9E6D8, 0xFF344638, 0xFF69765C, 0xFFF7F4E9, 0xFF394536, 0xFF8A7650};
            default: return new int[]{0xFFF5EFE2, 0xFF46533B, 0xFF88785C, 0xFFFFFCF5, 0xFF403A30, 0xFF9B7946};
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
        return t;
    }

    private Button makeButton(String label, int bg, int fg) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(fg);
        b.setAllCaps(false);
        b.setBackground(shape(bg, 18, 0));
        b.setPadding(dp(12), dp(4), dp(12), dp(4));
        return b;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        language = prefs.getInt(LANG_KEY, -1);
        theme = prefs.getInt(THEME_KEY, 0);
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
        int[] c = palette();
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(28));
        root.setBackgroundColor(c[0]);
        scroll.addView(root);

        TextView title = text("Господу Посланіе", 28, c[1]);
        title.setTypeface(Typeface.SERIF, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView greeting = text("Мир вам! Добро пожаловать в молитвослов.\nВыберите категорию и найдите молитву, близкую вашему сердцу.", 16, c[2]);
        greeting.setTypeface(Typeface.SERIF);
        greeting.setGravity(Gravity.CENTER);
        greeting.setPadding(dp(10), dp(10), dp(10), dp(14));
        root.addView(greeting);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.VERTICAL);
        Button languageButton = makeButton("Язык: " + languageNames[language] + "  ·  Изменить", c[3], c[4]);
        languageButton.setOnClickListener(v -> chooseLanguage(false));
        controls.addView(languageButton, new LinearLayout.LayoutParams(-1, -2));
        Button themeButton = makeButton("Тема: " + themeNames[theme] + "  ·  Изменить", c[3], c[4]);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(8);
        controls.addView(themeButton, tp);
        themeButton.setOnClickListener(v -> chooseTheme());
        root.addView(controls);

        content = root;
        for (int i = 0; i < categories[language].length; i++) addCategory(i, c);
        setContentView(scroll);
    }

    private void addCategory(int index, int[] c) {
        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(14), dp(12), dp(14), dp(5));
        section.setBackground(shape(c[3], 22, c[2]));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(18);
        content.addView(section, sp);

        TextView heading = text(categories[language][index], 21, c[1]);
        heading.setTypeface(Typeface.SERIF, Typeface.BOLD);
        heading.setPadding(dp(2), dp(2), dp(2), dp(9));
        section.addView(heading);

        for (int j = 0; j < 2; j++) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(13), dp(14), dp(10));
            card.setBackground(shape(c[0], 18, c[2]));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.bottomMargin = dp(9);
            section.addView(card, cp);

            TextView prayer = text(prayers[language][index][j], 17, c[4]);
            prayer.setTypeface(Typeface.SERIF);
            prayer.setLineSpacing(dp(2), 1.0f);
            card.addView(prayer);

            Button prayButton = makeButton("Вознести 🕯", c[5], Color.WHITE);
            prayButton.setOnClickListener(v ->
                Toast.makeText(MainActivity.this, "Молитва вознесена 🕯", Toast.LENGTH_SHORT).show()
            );
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
            bp.gravity = Gravity.END;
            bp.topMargin = dp(7);
            card.addView(prayButton, bp);
        }
    }
}
