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

import java.util.ArrayList;

public class MainActivity extends Activity {
    private static final String PREFS = "prayerbook_settings";
    private static final String LANG_KEY = "language";
    private static final String THEME_KEY = "theme";
    private static final String FONT_KEY = "font";

    // 0 Russian, 1 pre-reform Russian, 2 Old Church Slavonic Cyrillic,
    // 3 Old Church Slavonic Glagolitic, 4 Church Slavonic.
    private int language = 0, theme = 0, font = 0;
    private LinearLayout content;
    private boolean[] expanded = new boolean[10];
    private boolean specialThanksExpanded = false;

    private final String[] languageNames = {
        "Русский", "Дореформенный русский", "Старославянский — кириллица",
        "Старославянский — глаголица", "Церковнославянский"
    };
    // Theme names and the app brand are product UI, not historical source text.
    private final String[] themeNames = {"Монастырская", "Тёмная"};
    private final String appTitle = "Господу Посланіе";
    private Typeface glagoliticTypeface;

    // Graphetic Unicode transliteration of the Old Church Slavonic Cyrillic reading.
    // The source is a transcription of a Glagolitic manuscript, not a modern Russian text.
    private String toGlagolitic(String input) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char ch = Character.toLowerCase(input.charAt(i));
            switch (ch) {
                case 'а': out.append('ⰰ'); break; case 'б': out.append('ⰱ'); break;
                case 'в': out.append('ⰲ'); break; case 'г': out.append('ⰳ'); break;
                case 'д': out.append('ⰴ'); break; case 'е': case 'ѥ': out.append('ⰵ'); break;
                case 'ж': out.append('ⰶ'); break; case 'з': case 'ꙁ': out.append('ⰸ'); break;
                case 'и': out.append('ⰻ'); break; case 'і': out.append('ⰹ'); break; case 'ꙇ': out.append('ⰺ'); break;
                case 'к': out.append('ⰽ'); break; case 'л': out.append('ⰾ'); break;
                case 'м': out.append('ⰿ'); break; case 'н': out.append('ⱀ'); break;
                case 'о': out.append('ⱁ'); break; case 'ѡ': out.append('ⱉ'); break;
                case 'п': out.append('ⱂ'); break; case 'р': out.append('ⱃ'); break;
                case 'с': out.append('ⱄ'); break; case 'т': out.append('ⱅ'); break;
                case 'у': case 'ѹ': case 'ꙋ': out.append('ⱆ'); break; case 'ф': out.append('ⱇ'); break;
                case 'х': out.append('ⱈ'); break; case 'ц': out.append('ⱌ'); break;
                case 'ч': out.append('ⱍ'); break; case 'ш': out.append('ⱎ'); break;
                case 'щ': out.append('ⱋ'); break; case 'ъ': out.append('ⱏ'); break;
                case 'ь': out.append('ⱐ'); break; case 'ы': case 'ꙑ': out.append("ⱏⰺ"); break;
                case 'ѣ': out.append('ⱑ'); break; case 'ѧ': out.append('ⱔ'); break;
                case 'ѩ': out.append('ⱗ'); break; case 'ѫ': out.append('ⱘ'); break;
                case 'ю': out.append('ⱓ'); break;
                case 'я': case 'ꙗ': out.append("ⰹⰰ"); break;
                case 'й': out.append("ⰺ"); break;
                case '҅': case '҆': case '҄': case '꙯': break;
                default: out.append(input.charAt(i)); break;
            }
        }
        return out.toString();
    }

    private Typeface glagoliticFont() {
        if (glagoliticTypeface == null) {
            try { glagoliticTypeface = Typeface.createFromAsset(getAssets(), "fonts/NotoSansGlagolitic-Regular.ttf"); }
            catch (RuntimeException ignored) { glagoliticTypeface = Typeface.DEFAULT; }
        }
        return glagoliticTypeface;
    }
    private final String[] fontNames = {
        "Книжный", "Современный", "Лёгкий", "Компактный", "Выразительный", "Моноширинный"
    };
    private final String[] fontFamilies = {
        "serif", "sans-serif", "sans-serif-light", "sans-serif-condensed",
        "sans-serif-medium", "monospace"
    };

    // UI labels are localized independently of the historical language of prayer texts.
    private final String[][] ui = {
        {"Молитвослов", "Мир вам! Здесь собраны молитвы из традиционных молитвенных текстов.",
         "Тема", "Изменить", "Настройки", "Язык молитв", "Шрифт", "Молитвы",
         "Отмена", "Выберите язык молитв", "Цветовая тема", "Шрифт приложения",
         "Проверенный текст для этого исторического раздела пока не добавлен.",
         "Источник", "Особая благодарность"},
        {"Молитвословъ", "Миръ вамъ! Здѣсь собраны молитвы изъ традиціонныхъ молитвенныхъ текстовъ.",
         "Тема", "Измѣнить", "Настройки", "Языкъ молитвъ", "Шрифтъ", "Молитвы",
         "Отмѣна", "Изберите языкъ молитвъ", "Цвѣтовая тема", "Шрифтъ приложенія",
         "Провѣренный текстъ для сего историческаго раздѣла пока не добавленъ.",
         "Источникъ", "Особая благодарность"},
        {"Молитвослов", "Старославянская кириллица. Внесён текст молитвы Господней по кириллическому списку Саввиной книги; остальные тексты добавляются после сверки.",
         "Тема", "Изменить", "Настройки", "Язык текста", "Шрифт", "Тексты",
         "Отмена", "Выберите вариант письма", "Цветовая тема", "Шрифт приложения",
         "В этом разделе пока внесён один сверенный текст; остальные молитвы добавляются после проверки источников.",
         "Памятник", "Благодарности"},
        {"Молитвослов", "Глаголическое письмо. Молитва Господня дана в современной глаголической транслитерации чтения Codex Zographensis; это не дипломатическое воспроизведение листа.",
         "Тема", "Изменить", "Настройки", "Язык текста", "Шрифт", "Тексты",
         "Отмена", "Выберите вариант письма", "Цветовая тема", "Шрифт приложения",
         "Внесена молитва Господня по чтению Codex Zographensis; отображение выполнено современной Unicode-транслитерацией.",
         "Рукопись", "Благодарности"},
        {"Молитвословъ", "Миръ вамъ! Да будутъ молитвы сія во славу Божію.",
         "Тема", "Изменити", "Наставленія", "Языкъ молитвъ", "Начертаніе", "Молитвы",
         "Отмѣна", "Изберите языкъ молитвъ", "Цвѣтовая тема", "Начертаніе приложенія",
         "Провѣренный текстъ для сего раздѣла пока не внесенъ.",
         "Источникъ", "Особая благодарность"}
    };

    // Editorial navigation labels, not manuscript transcriptions.
    private final String[][] categories = {
        {"Молитва Господня", "Молитва мытаря", "Молитва Святому Духу", "Трисвятое", "Псалом покаяния", "Символ веры", "Молитва Богородице", "Иисусова молитва", "Молитва перед трапезой", "Дополнительные тексты"},
        {"Молитва Господня", "Молитва мытаря", "Молитва Святому Духу", "Трисвятое", "Псаломъ покаянія", "Символъ вѣры", "Молитва Богородицѣ", "Іисусова молитва", "Молитва предъ трапезою", "Дополнительные тексты"},
        {"Молитва Господня", "Молитва мытаря", "Молитва Святому Духу", "Трисвятое", "Псалом покаяния", "Символ веры", "Молитва Богородице", "Иисусова молитва", "Молитва перед трапезой", "Дополнительные тексты"},
        {"Молитва Господня", "Молитва мытаря", "Молитва Святому Духу", "Трисвятое", "Псалом покаяния", "Символ веры", "Молитва Богородице", "Иисусова молитва", "Молитва перед трапезой", "Дополнительные тексты"},
        {"Молитва Господня", "Молитва мытаря", "Молитва ко Святому Духу", "Трисвятое", "Псалом покаянный", "Символ веры", "Молитва Богородице", "Иисусова молитва", "Молитва перед трапезой", "Дополнительные тексты"}
    };

    private static class Prayer {
        String title, text, source;
        Prayer(String title, String text, String source) {
            this.title = title; this.text = text; this.source = source;
        }
    }

    private final ArrayList<Prayer>[] prayerData = new ArrayList[5];

    private void preparePrayerData() {
        for (int i = 0; i < 5; i++) prayerData[i] = new ArrayList<>();
        String source = "Традиционный православный молитвослов; текст сверяется с дореволюционными изданиями.";
        prayerData[0].add(new Prayer("Отче наш", "Отче наш, сущий на небесах! да святится имя Твоё; да приидет Царствие Твоё; да будет воля Твоя и на земле, как на небе. Хлеб наш насущный дай нам на сей день; и прости нам долги наши, как и мы прощаем должникам нашим; и не введи нас в искушение, но избавь нас от лукавого. Ибо Твоё есть Царство и сила и слава во веки. Аминь.", source));
        prayerData[0].add(new Prayer("Молитва мытаря", "Боже, будь милостив ко мне, грешному.", "Евангелие от Луки 18:13."));
        prayerData[0].add(new Prayer("Молитва Святому Духу", "Небесный Царь, Утешитель, Дух истины, пребывающий повсюду и наполняющий всё, Сокровище благ и Податель жизни, приди и поселись в нас, очисти нас от всякой скверны и спаси, Благой, наши души.", "Русский перевод традиционной молитвы «Царю Небесный»."));
        prayerData[0].add(new Prayer("Трисвятое", "Святый Боже, Святый Крепкий, Святый Безсмертный, помилуй нас. (Трижды.)", "Трисвятое; традиционный богослужебный текст."));
        prayerData[0].add(new Prayer("Псалом 50", "Помилуй меня, Боже, по великой милости Твоей и по множеству щедрот Твоих изгладь беззакония мои. Многократно омой меня от беззакония моего и от греха моего очисти меня.", "Русский перевод начала псалма 50 (51)."));
        prayerData[0].add(new Prayer("Символ веры", "Верую в единого Бога Отца, Вседержителя, Творца неба и земли, всего видимого и невидимого. И в единого Господа Иисуса Христа, Сына Божия, Единородного, рождённого от Отца прежде всех веков: Света от Света, Бога истинного от Бога истинного, рождённого, несотворённого, единосущного Отцу, через Которого всё сотворено.", "Русский перевод начала Никео-Цареградского Символа веры."));
        prayerData[0].add(new Prayer("Богородице Дево", "Богородица Дева, радуйся, Благодатная Мария, Господь с Тобою; благословенна Ты между женщинами, и благословен плод чрева Твоего, ибо Ты родила Спасителя душ наших.", "Русский перевод традиционного молитвенного обращения к Богородице."));
        prayerData[0].add(new Prayer("Иисусова молитва", "Господи Иисусе Христе, Сыне Божий, помилуй мя, грешного.", "Традиционная Иисусова молитва."));
        prayerData[0].add(new Prayer("Перед вкушением пищи", "Глаза всех обращены к Тебе, Господи, и Ты даёшь им пищу в своё время. Ты открываешь руку Твою и насыщаешь всё живущее по благоволению.", "Русский перевод Псалма 144:15–16."));

        prayerData[1].add(new Prayer("Отче нашъ", "Отче нашъ, сущій на небесѣхъ! да святится имя Твое; да пріидетъ Царствіе Твое; да будетъ воля Твоя и на земли, яко на небеси. Хлѣбъ нашъ насущный даждь намъ днесь; и остави намъ долги наша, якоже и мы оставляемъ должникомъ нашимъ; и не введи насъ во искушеніе, но избави насъ отъ лукаваго. Аминь.", "Дореформенная орфографическая передача традиционного текста; требует сверки с конкретным изданием."));
        prayerData[1].add(new Prayer("Молитва мытаря", "Боже, милостивъ буди мнѣ грѣшному.", "Евангеліе отъ Луки 18:13; дореформенная орфографическая передача."));
        prayerData[1].add(new Prayer("Царю Небесный", "Царю Небесный, Утѣшителю, Душе истины, Иже вездѣ сый и вся исполняяй, Сокровище благихъ и жизни Подателю, пріиди и вселися въ ны, и очисти ны отъ всякія скверны, и спаси, Блаже, души наша.", "Традиционный богослужебный текст; дореформенная орфографическая передача."));

        // Old Church Slavonic: two distinct manuscript traditions, not later Church Slavonic.
        prayerData[2].add(new Prayer("Отче нашь", 
            "о꙯че нашь · и҅же е҅си на н꙯бсхъ · да с҅титъ сѧ и҅мѧ твое҅ · да придетъ ц҅рствие҅ твое҅ · да бѫдетъ волѣ твоꙗ · ꙗко на н꙯бси и҅ земи · хлѣбъ нашъ наставъшаго дн҅е · даждъ намъ дьньсъ · и҅ о҅стави намъ длъгꙑ нашѧ · ꙗко и҅ мꙑ о҅ставлѣе҅мъ длъжъникомъ нашимъ · и҅ не вьведи насъ въ напасть · нъ и҅збави насъ о҅тъ неприꙗзни · ꙗко твое҅ е҅стъ ц҅рствие҅ · и҅ сила и҅ слава · вь вѣкꙑ · аминъ",
            "Саввина книга, кириллический список, XI век; Мф. 6:9–13. Текст в нормализованной передаче."));
        String zographCyr = "ѡче нашь · иже еси на небесехъ · да святитъ сѧ имѧ твое · да придетъ царствие твое · да бѫдетъ волѣ твоѣ · ѣко на небеси и на земли · хлѣбъ нашь настоѩштꙑи даждь намъ днесь · и отъпусти намъ дльгꙑ нашѧ · ѣко и мы отъпꙋштаемъ дльжьникомъ нашимъ · и не въведи насъ въ напасть · нъ избави нꙑ отъ неприѣзни · ѣко твое естъ царствие · и сила и слава въ вѣкꙑ вѣкомъ аминь";
        prayerData[3].add(new Prayer(toGlagolitic("ѡче нашь"), toGlagolitic(zographCyr),
            "Codex Zographensis, Мф. 6:9–13; чтение передано по опубликованной транскрипции. Глаголическая Unicode-транслитерация; не факсимиле."));
        String csSource = "Церковнославянский молитвенный текст; традиционная богослужебная редакция.";
        prayerData[4].add(new Prayer("Отче нашъ", "Отче нашъ, Иже еси на небесѣхъ, да святится имя Твое, да пріидетъ Царствіе Твое, да будетъ воля Твоя, яко на небеси и на земли. Хлѣбъ нашъ насущный даждь намъ днесь; и остави намъ долги наша, якоже и мы оставляемъ должникомъ нашимъ; и не введи насъ во искушеніе, но избави насъ отъ лукаваго.", csSource));
        prayerData[4].add(new Prayer("Молитва мытаря", "Боже, милостивъ буди мнѣ грѣшному.", "Лк. 18:13; церковнославянский текст."));
        prayerData[4].add(new Prayer("Царю Небесный", "Царю Небесный, Утѣшителю, Душе истины, Иже вездѣ сый и вся исполняяй, Сокровище благихъ и жизни Подателю, пріиди и вселися въ ны, и очисти ны отъ всякія скверны, и спаси, Блаже, души наша.", csSource));
        prayerData[4].add(new Prayer("Трисвятое", "Святый Боже, Святый Крѣпкій, Святый Безсмертный, помилуй насъ. (Трижды.)", csSource));
        prayerData[4].add(new Prayer("Богородице Дѣво", "Богородице Дѣво, радуйся, Благодатная Маріе, Господь съ Тобою: благословена Ты въ женахъ, и благословенъ плодъ чрева Твоего, яко Спаса родила еси душъ нашихъ.", csSource));
    }

    private int[] palette() {
        if (theme == 1) return new int[]{0xFF17191B,0xFFE8E1D2,0xFFB7A58A,0xFF25292D,0xFFF4EBDD,0xFFC5A66B,0xFF34383B};
        return new int[]{0xFF11180F,0xFFE9E0C6,0xFFC8C0A5,0xFF45482E,0xFFE7DFC2,0xFFBDA66A,0xFF343B29};
    }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable shape(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke); return d;
    }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setShadowLayer(0,0,0,Color.TRANSPARENT); return t;
    }
    private Button makeButton(String label, int bg, int fg) {
        Button b = new Button(this); b.setText(label); b.setTextColor(fg);
        b.setShadowLayer(0,0,0,Color.TRANSPARENT); b.setTypeface(Typeface.create(fontFamilies[font],Typeface.NORMAL));
        b.setAllCaps(false); b.setBackground(shape(bg,18,0)); b.setPadding(dp(12),dp(4),dp(12),dp(4)); return b;
    }
    private void hideSystemBars() {
        getWindow().getDecorView().setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
            | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }
    @Override public void onWindowFocusChanged(boolean hasFocus) { super.onWindowFocusChanged(hasFocus); if (hasFocus) hideSystemBars(); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state); hideSystemBars(); preparePrayerData();
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        language = p.getInt(LANG_KEY,-1); theme = p.getInt(THEME_KEY,0); font = p.getInt(FONT_KEY,0);
        if (font < 0 || font >= fontNames.length) font = 0;
        if (theme < 0 || theme >= themeNames.length) theme = 0;
        if (language < 0 || language >= languageNames.length) { language = 0; chooseLanguage(true); } else showPrayerScreen();
    }
    private String s(int index) { return ui[language][index]; }
    private void chooseLanguage(boolean first) {
        String dialogTitle = first ? "Выберите язык молитв" : s(5);
        new AlertDialog.Builder(this).setTitle(dialogTitle)
            .setSingleChoiceItems(languageNames,language,(dialog,which)->{
                language=which; getSharedPreferences(PREFS,MODE_PRIVATE).edit().putInt(LANG_KEY,language).apply();
                dialog.dismiss(); showPrayerScreen();
            }).setCancelable(!first).show();
    }
    private void chooseFont() {
        new AlertDialog.Builder(this).setTitle(s(11)).setSingleChoiceItems(fontNames,font,(d,w)->{
            font=w; getSharedPreferences(PREFS,MODE_PRIVATE).edit().putInt(FONT_KEY,font).apply(); d.dismiss(); showSettingsScreen();
        }).setNegativeButton(s(8),null).show();
    }
    private void chooseTheme() {
        new AlertDialog.Builder(this).setTitle(s(10)).setSingleChoiceItems(themeNames,theme,(d,w)->{
            theme=w; getSharedPreferences(PREFS,MODE_PRIVATE).edit().putInt(THEME_KEY,theme).apply(); d.dismiss(); showPrayerScreen();
        }).setNegativeButton(s(8),null).show();
    }

    private void showPrayerScreen() {
        int[] c=palette();
        LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18),0,dp(18),dp(12)); page.setBackgroundColor(c[0]);
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18),dp(42),dp(18),dp(28)); root.setBackgroundColor(c[0]);
        scroll.addView(root,new ScrollView.LayoutParams(-1,-2)); page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView title=text(appTitle,30,c[1]); title.setTypeface(Typeface.create(fontFamilies[font],Typeface.BOLD));
        title.setGravity(Gravity.CENTER); root.addView(title);
        TextView greeting=text(s(1),16,c[2]); greeting.setGravity(Gravity.CENTER);
        greeting.setTypeface(Typeface.create(fontFamilies[font],Typeface.NORMAL)); greeting.setPadding(dp(10),dp(10),dp(10),dp(14)); root.addView(greeting);
        if (language == 3) {
            TextView glyphSample = text("Ⰰ Ⰱ Ⰲ Ⰳ Ⰴ Ⰵ Ⰶ Ⰷ Ⰸ Ⰹ Ⰺ Ⰻ", 24, c[1]);
            glyphSample.setGravity(Gravity.CENTER);
            glyphSample.setTypeface(glagoliticFont());
            glyphSample.setPadding(0, 0, 0, dp(12));
            root.addView(glyphSample);
        }
        Button themeButton=makeButton(s(2)+": "+themeNames[theme]+"  ·  "+s(3),c[3],c[4]);
        themeButton.setOnClickListener(v->chooseTheme()); root.addView(themeButton,new LinearLayout.LayoutParams(-1,-2));
        content=root;
        for(int i=0;i<10;i++) addCategory(i,c);
        page.addView(makeNavigation(false,c),new LinearLayout.LayoutParams(-1,-2)); setContentView(page);
    }

    private void addCategory(int index,int[] c) {
        LinearLayout section=new LinearLayout(this); section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(14),dp(12),dp(14),dp(5)); section.setBackground(shape(c[3],22,c[6]));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.topMargin=dp(14); content.addView(section,sp);
        TextView heading=text((expanded[index]?"⌄  ":"›  ")+categories[language][index],22,c[1]);
        heading.setTypeface(Typeface.create(fontFamilies[font],Typeface.BOLD)); heading.setPadding(dp(2),dp(4),dp(2),dp(9));
        heading.setOnClickListener(v->{expanded[index]=!expanded[index];showPrayerScreen();}); section.addView(heading);
        if(!expanded[index]) return;
        ArrayList<Prayer> list=prayerData[language];
        if(index >= list.size()) {
            section.addView(text(s(12),16,c[2]));
            return;
        }
        Prayer p=list.get(index);
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14),dp(13),dp(14),dp(13)); card.setBackground(shape(c[0],18,c[6]));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.bottomMargin=dp(9); section.addView(card,cp);
        TextView pt=text(p.title,17,c[1]); pt.setTypeface(language == 3 ? glagoliticFont() : Typeface.create(fontFamilies[font],Typeface.BOLD)); card.addView(pt);
        TextView body=text(p.text,18,c[4]);
        body.setTypeface(language == 3 ? glagoliticFont() : Typeface.create(fontFamilies[font],Typeface.NORMAL));
        body.setLineSpacing(dp(4),1.0f); body.setIncludeFontPadding(false); body.setPadding(0,dp(7),0,dp(8)); card.addView(body);
        TextView src=text(s(13)+": "+p.source,12,c[2]); card.addView(src);
    }

    private void addSpecialThanks(int[] c) {
        LinearLayout section=new LinearLayout(this); section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(14),dp(12),dp(14),dp(10)); section.setBackground(shape(c[3],22,c[6]));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.topMargin=dp(14); content.addView(section,sp);
        TextView heading=text((specialThanksExpanded?"⌄  ":"›  ")+s(14),22,c[1]);
        heading.setTypeface(Typeface.create(fontFamilies[font],Typeface.BOLD)); heading.setOnClickListener(v->{specialThanksExpanded=!specialThanksExpanded;showSettingsScreen();});
        section.addView(heading);
        if(specialThanksExpanded) section.addView(text("Разработка приложения и проверка источников.",16,c[4]));
    }
    private void showSettingsScreen() {
        int[] c=palette(); LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18),dp(42),dp(18),dp(12)); page.setBackgroundColor(c[0]);
        TextView title=text(s(4),28,c[1]); title.setTypeface(Typeface.create(fontFamilies[font],Typeface.BOLD)); title.setGravity(Gravity.CENTER); page.addView(title);
        Button lb=makeButton(s(5)+": "+languageNames[language]+"  ·  "+s(3),c[3],c[4]);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(20); page.addView(lb,lp); lb.setOnClickListener(v->chooseLanguage(false));
        Button fb=makeButton(s(6)+": "+fontNames[font]+"  ·  "+s(3),c[3],c[4]);
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2); fp.topMargin=dp(12); page.addView(fb,fp); fb.setOnClickListener(v->chooseFont());
        content=page; addSpecialThanks(c); page.addView(new android.view.View(this),new LinearLayout.LayoutParams(1,0,1));
        page.addView(makeNavigation(true,c),new LinearLayout.LayoutParams(-1,-2)); setContentView(page);
    }
    private LinearLayout makeNavigation(boolean selected,int[] c) {
        LinearLayout nav=new LinearLayout(this); nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setPadding(dp(8),dp(6),dp(8),dp(6)); nav.setBackground(shape(c[3],18,c[6]));
        Button prayers=makeButton(s(7),selected?c[3]:c[5],selected?c[4]:Color.WHITE);
        Button settings=makeButton(s(4),selected?c[5]:c[3],selected?Color.WHITE:c[4]);
        prayers.setElevation(0f); settings.setElevation(0f); prayers.setStateListAnimator(null); settings.setStateListAnimator(null);
        nav.addView(prayers,new LinearLayout.LayoutParams(0,dp(48),1));
        LinearLayout.LayoutParams sl=new LinearLayout.LayoutParams(0,dp(48),1); sl.leftMargin=dp(8); nav.addView(settings,sl);
        prayers.setOnClickListener(v->showPrayerScreen()); settings.setOnClickListener(v->showSettingsScreen()); return nav;
    }
}
