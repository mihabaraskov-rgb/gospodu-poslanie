package ru.gospodu.poslanie;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String PREFS = "prayerbook_settings";
    private static final String LANG_KEY = "language";
    private int language = 0;
    private LinearLayout content;
    private final String[][] categories = {
        {"Утренние молитвы", "Молитвы на день", "О близких", "В трудный час", "Вечерние молитвы"},
        {"Ранкові молитви", "Молитви на день", "За близьких", "У важку годину", "Вечірні молитви"},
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
            {"Господи, дякую Тобі за новий день. Спрямуй мої думки й вчинки до добра, даруй серцю мир і мудрість.",
             "Господи, благослови початок мого дня. Допоможи бути уважним, терплячим і вдячним."},
            {"Господи, будь зі мною в усіх сьогоднішніх справах. Бережи від помилок і навчи чинити по совісті.",
             "Отче Небесний, дай сили для добрих справ і мир у серці серед щоденних турбот."},
            {"Господи, бережи моїх рідних і друзів. Даруй їм здоров'я, розраду та Свою благу допомогу.",
             "Милосердний Боже, благослови тих, кого люблю. Навчи мене дбати про них із любов'ю та терпінням."},
            {"Господи, коли мені важко, зміцни моє серце. Допоможи не втрачати надії та побачити правильний шлях.",
             "Милостивий Боже, даруй спокій, розсудливість і сили пройти через випробування."},
            {"Господи, дякую Тобі за все пережите сьогодні. Прости мої помилки й даруй тихий, мирний сон.",
             "У Твої руки віддаю цей день і прийдешню ніч. Збережи мене та всіх моїх близьких."}
        },
        {
            {"Господи Вседержителю, благодарю Тя за дарование нового дне. Настави мя на путь благий и укрепи в делании добра.",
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
    private final String[] languageNames = {"Русский", "Українська", "Церковнославянский"};

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        language = prefs.getInt(LANG_KEY, -1);
        if (language < 0 || language > 2) {
            chooseLanguage(true);
        } else {
            showMainScreen();
        }
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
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

    private void showMainScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(24));
        root.setBackgroundColor(Color.rgb(247, 244, 235));
        scroll.addView(root);

        TextView title = text("Господу Посланіе", 27, Color.rgb(67, 83, 55));
        title.setTypeface(Typeface.SERIF, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = text("Молитвослов", 15, Color.rgb(120, 105, 78));
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.bottomMargin = dp(12);
        root.addView(subtitle, subParams);

        Button languageButton = new Button(this);
        languageButton.setText("Язык: " + languageNames[language] + "  ·  Изменить");
        languageButton.setOnClickListener(v -> chooseLanguage(false));
        root.addView(languageButton);

        content = root;
        for (int i = 0; i < categories[language].length; i++) {
            addCategory(i);
        }
        setContentView(scroll);
    }

    private void addCategory(int index) {
        TextView heading = text(categories[language][index], 21, Color.rgb(73, 83, 59));
        heading.setTypeface(Typeface.SERIF, Typeface.BOLD);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(20);
        hp.bottomMargin = dp(7);
        content.addView(heading, hp);

        for (int j = 0; j < 2; j++) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.bottomMargin = dp(9);
            content.addView(card, cp);

            TextView prayer = text(prayers[language][index][j], 17, Color.rgb(55, 53, 47));
            prayer.setTypeface(Typeface.SERIF);
            card.addView(prayer);

            Button prayButton = new Button(this);
            prayButton.setText("Вознести 🕯");
            prayButton.setOnClickListener(v ->
                Toast.makeText(MainActivity.this, "Молитва вознесена 🕯", Toast.LENGTH_SHORT).show()
            );
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
            bp.gravity = Gravity.END;
            bp.topMargin = dp(5);
            card.addView(prayButton, bp);
        }
    }
}
