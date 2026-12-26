package ru.gospodu.poslanie;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.Rect;
import android.graphics.Outline;
import android.view.ViewOutlineProvider;
import android.os.Bundle;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.PathInterpolator;
import android.animation.ValueAnimator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.VideoView;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.net.Uri;

import java.util.ArrayList;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
    private static final String PREFS = "prayerbook_settings";
    private static final String LANG_KEY = "language";
    private static final String THEME_KEY = "theme";
    private static final String FONT_KEY = "font";
    private static final String TEXT_SIZE_KEY = "text_size";

    // 0 Russian, 1 pre-reform Russian, 2 Old Church Slavonic Cyrillic,
    // 3 Old Church Slavonic Glagolitic, 4 Church Slavonic.
    private int language = 0, theme = 0, font = 0, textSizeChoice = 1, textWidthChoice = 1;
    private LinearLayout content;
    private boolean[] expanded = new boolean[10];
    private boolean specialThanksExpanded = false;
    private boolean pendingNavigationAnimation = false;
    private boolean lastNavigationSelected = false;
    private boolean animatePrayerReveal = false;
    private int prayerScrollY = 0;
    private boolean restoringPrayerScreen = false;
    private int animatingCategoryIndex = -1;

    private final String[] languageNames = {
        "Русский", "Дореформенный русский", "Старославянский — кириллица",
        "Старославянский — глаголица", "Церковнославянский", "Українська"
    };
    // Theme names and the app brand are product UI, not historical source text.
    private final String[] themeNames = {"Монастырская", "Тёмная", "ЛГБТ (временно)"};
    private boolean prideThemeUnlocked = false;
    private final String appTitle = "Господу Посланіе";
    private Typeface glagoliticTypeface;

    private Typeface glagoliticFont() {
        if (glagoliticTypeface == null) {
            try { glagoliticTypeface = Typeface.createFromAsset(getAssets(), "fonts/NotoSansGlagolitic-Regular.ttf"); }
            catch (RuntimeException ignored) { glagoliticTypeface = Typeface.DEFAULT; }
        }
        return glagoliticTypeface;
    }
    private final String[] textSizeNames = {"Маленький", "Обычный", "Крупный", "Очень крупный"};
    private final int[] prayerTextSizes = {16, 18, 21, 24};
    private final String[] textWidthNames = {"Узкая", "Обычная", "Широкая"};
    private final int[] pageSideMargins = {34, 18, 8};
    private static final String TEXT_WIDTH_KEY = "text_width";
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
         "Для этой рубрики отдельный текст ещё не подготовлен.",
         "Памятник", "Благодарности"},
        {"Молитвослов", "Глаголическое письмо. Молитва Господня дана в современной глаголической транслитерации чтения Codex Zographensis; это не дипломатическое воспроизведение листа.",
         "Тема", "Изменить", "Настройки", "Язык текста", "Шрифт", "Тексты",
         "Отмена", "Выберите вариант письма", "Цветовая тема", "Шрифт приложения",
         "Для этой рубрики глаголическая транскрипция ещё не подготовлена.",
         "Рукопись", "Благодарности"},
        {"Молитвословъ", "Миръ вамъ! Да будутъ молитвы сія во славу Божію.",
         "Тема", "Изменити", "Наставленія", "Языкъ молитвъ", "Начертаніе", "Молитвы",
         "Отмѣна", "Изберите языкъ молитвъ", "Цвѣтовая тема", "Начертаніе приложенія",
         "Провѣренный текстъ для сего раздѣла пока не внесенъ.",
         "Источникъ", "Особая благодарность"},
        {"Молитовник", "Мир вам! Тут зібрані молитви з традиційних молитовних текстів.",
         "Тема", "Змінити", "Налаштування", "Мова молитов", "Шрифт", "Молитви",
         "Скасувати", "Оберіть мову молитов", "Кольорова тема", "Шрифт застосунку",
         "Перевірений текст для цього історичного розділу ще не додано.",
         "Джерело", "Особлива подяка"}
    };

    // Editorial navigation labels, not manuscript transcriptions.
    private final String[][] categories = {
        {"Молитва Господня", "Молитва мытаря", "Молитва Святому Духу", "Трисвятое", "Псалом покаяния", "Символ веры", "Молитва Богородице", "Иисусова молитва", "Молитва перед трапезой", "Дополнительные тексты"},
        {"Молитва Господня", "Молитва мытаря", "Молитва Святому Духу", "Трисвятое", "Псаломъ покаянія", "Символъ вѣры", "Молитва Богородицѣ", "Іисусова молитва", "Молитва предъ трапезою", "Дополнительные тексты"},
        {"Молитва Господня", "Азбучная молитва", "Молитва Святому Духу", "Трисвятое", "Псалом покаяния", "Символ веры", "Молитва Богородице", "Иисусова молитва", "Молитва перед трапезой", "Дополнительные тексты"},
        {"Молитва Господня", "Молитва мытаря", "Молитва Святому Духу", "Трисвятое", "Псалом покаяния", "Символ веры", "Молитва Богородице", "Иисусова молитва", "Молитва перед трапезой", "Дополнительные тексты"},
        {"Молитва Господня", "Молитва мытаря", "Молитва ко Святому Духу", "Трисвятое", "Псалом покаянный", "Символ веры", "Молитва Богородице", "Иисусова молитва", "Молитва перед трапезой", "Дополнительные тексты"},
        {"Молитва Господня", "Молитва митаря", "Молитва Святому Духові", "Трисвяте", "Псалом покаяння", "Символ віри", "Молитва Богородиці", "Ісусова молитва", "Молитва перед трапезою", "Додаткові тексти"}
    };

    private static class Prayer {
        String title, text, source;
        Prayer(String title, String text, String source) {
            this.title = title; this.text = text; this.source = source;
        }
    }

    private final ArrayList<Prayer>[] prayerData = new ArrayList[6];

    private void preparePrayerData() {
        for (int i = 0; i < 6; i++) prayerData[i] = new ArrayList<>();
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
        prayerData[0].add(new Prayer("Молитва после трапезы", "Благодарим Тя, Христе Боже наш, яко насытил еси нас земных Твоих благ; не лиши нас и Небеснаго Твоего Царствия, но якоже посреде учеников Твоих пришел еси, Спасе, мир дая им, прииди к нам и спаси нас.", "Традиционная благодарственная молитва после вкушения пищи; русский молитвенный перевод."));

        prayerData[1].add(new Prayer("Отче нашъ", "Отче нашъ, сущій на небесѣхъ! да святится имя Твое; да пріидетъ Царствіе Твое; да будетъ воля Твоя и на земли, яко на небеси. Хлѣбъ нашъ насущный даждь намъ днесь; и остави намъ долги наша, якоже и мы оставляемъ должникомъ нашимъ; и не введи насъ во искушеніе, но избави насъ отъ лукаваго. Аминь.", "Дореформенная орфографическая передача традиционного текста; требует сверки с конкретным изданием."));
        prayerData[1].add(new Prayer("Молитва мытаря", "Боже, милостивъ буди мнѣ грѣшному.", "Евангеліе отъ Луки 18:13; дореформенная орфографическая передача."));
        prayerData[1].add(new Prayer("Царю Небесный", "Царю Небесный, Утѣшителю, Душе истины, Иже вездѣ сый и вся исполняяй, Сокровище благихъ и жизни Подателю, пріиди и вселися въ ны, и очисти ны отъ всякія скверны, и спаси, Блаже, души наша.", "Традиционный богослужебный текст; дореформенная орфографическая передача."));
        prayerData[1].add(new Prayer("Трисвятое", "Святый Боже, Святый Крѣпкій, Святый Безсмертный, помилуй насъ. (Трижды.)", "Традиционный богослужебный текстъ; дореформенная орѳографія."));
        prayerData[1].add(new Prayer("Псаломъ покаянія", "Помилуй мя, Боже, по велицѣй милости Твоей, и по множеству щедротъ Твоихъ очисти беззаконіе мое.", "Пс. 50:3; дореформенная орѳографическая передача."));
        prayerData[1].add(new Prayer("Символъ вѣры", "Вѣрую во единаго Бога Отца, Вседержителя, Творца небу и земли, видимымъ же всѣмъ и невидимымъ.", "Начало Никео-Цареградскаго Символа вѣры; дореформенная орѳографія."));
        prayerData[1].add(new Prayer("Богородице Дѣво", "Богородице Дѣво, радуйся, Благодатная Маріе, Господь съ Тобою; благословена Ты въ женахъ, и благословенъ плодъ чрева Твоего, яко Спаса родила еси душъ нашихъ.", "Традиціонная молитва; дореформенная орѳографія."));
        prayerData[1].add(new Prayer("Іисусова молитва", "Господи Іисусе Христе, Сыне Божій, помилуй мя грѣшнаго.", "Традиціонная Іисусова молитва."));
        prayerData[1].add(new Prayer("Молитва предъ трапезою", "Очи всѣхъ на Тя уповаютъ, Господи, и Ты даеши имъ пищу во благовременіи. Отверзаеши Ты руку Твою, и исполняеши всяко животно благоволенія.", "Пс. 144:15–16; дореформенная орѳографическая передача."));
        prayerData[1].add(new Prayer("Молитва ко Пресвятѣй Троицѣ", "Пресвятая Троице, помилуй насъ; Господи, очисти грѣхи наша; Владыко, прости беззаконія наша; Святый, посѣти и исцѣли немощи наша, имене Твоего ради. Господи, помилуй. (Трижды.)", "Традиціонная молитва ко Пресвятѣй Троицѣ."));

        // Old Church Slavonic: two distinct manuscript traditions, not later Church Slavonic.
        prayerData[2].add(new Prayer("Отче нашь",
            "о꙯че нашь · и҅же е҅си на н꙯бсхъ · да с҅титъ сѧ и҅мѧ твое҅ · да придетъ ц҅рствие҅ твое҅ · да бѫдетъ волѣ твоꙗ · ꙗко на н꙯бси и҅ земи · хлѣбъ нашъ наставъшаго дн҅е · даждъ намъ дьньсъ · и҅ о҅стави намъ длъгꙑ нашѧ · ꙗко и҅ мꙑ о҅ставлѣе҅мъ длъжъникомъ нашимъ · и҅ не вьведи насъ въ напасть · нъ и҅збави насъ о҅тъ неприꙗзни · ꙗко твое҅ е҅стъ ц҃рствие҅ · и҅ сила и҅ слава · вь вѣкꙑ · аминъ",
            "Саввина книга, кириллический список, XI век; Мф. 6:9–13. Нормализованная передача; орфография требует построчной сверки с изданием В. Щепкина (1903)."));

        String zographGlagolitic =
            "Ⱉ҃ⱍⰵ ⱀⰰⱎⱐ · ⰺ҅ⰶⰵ ⰵⱄⰻ ⱀⰰ ⱀⰵⰱⰵⱄⰵⱈⱏ · ⰴⰰ ⱄ҃ⱅⰻⱅⱏ ⱄⱔ ⰺ҅ⰿⱔ ⱅⰲⱁⰵ · " +
            "ⰴⰰ ⱂⱃⰻⰴⰵⱅⱏ ⱌ҃ⱃⱄⱅⰲⰻⰵ ⱅⰲⱁⰵ · ⰴⰰ ⰱⱘⰴⰵⱅⱏ ⰲⱁⰾ҅ⱑ ⱅⰲⱁⱑ · ⱑⰽⱁ ⱀⰰ ⱀ҃ⱄⰻ ⰺ ⱀⰰ ⰸⰵⰿⰾ҅ⰻ · " +
            "ⱈⰾⱑⰱⱏ ⱀⰰⱎⱐ ⱀⰰⱄⱅⱁⱗⱎⱅ[ⱐⱀⱏⰻⰻ] ⰴⰰⰶⰴⱐ ⱀⰰⰿⱏ ⰴⱀⰵⱄⱐ · " +
            "ⰺ҅ ⱁⱅⱏⱂⱆⱄⱅⰻ ⱀⰰⰿⱏ ⰴⰾⱐⰳⱏⰹ ⱀⰰⱎⱔ · ⱑⰽⱁ ⰺ҅ ⰿⱏⰹ ⱁⱅⱏⱂⱆⱎⱅⰰⰵⰿⱏ ⰴⰾⱐⰶⱐⱀⰻⰽⱁⰿⱏ ⱀⰰⱎⰻⰿⱏ · " +
            "ⰺ҅ ⱀⰵ ⰲⱏⰲⰵⰴⰻ ⱀⰰⱄⱏ ⰲⱏ ⱀⰰⱂⰰⱄⱅⱐ · ⱀⱏ ⰺ҅ⰸⰱⰰⰲⰻ ⱀⱏⰹ ⱁⱅⱏ ⱀⰵⱂⱃⰻⱑⰸⱀⰻ · " +
            "ⱑⰽⱁ ⱅⰲⱁⰵ ⰵⱄⱅⱏ ⱌ҃ⱃⱄⱅⰲⰻⰵ · ⰺ҅ ⱄⰻⰾⰰ ⰺ҅ ⱄ҃ⰾⰰⰲⱏ ⰲⱑⰽ ⰲⱑⰽⱁⰿⱏ · ⰰⰿⰻⱀⱐ";
        prayerData[3].add(new Prayer("Ⱉ҃ⱍⰵ ⱀⰰⱎⱐ", zographGlagolitic,
            "Codex Zographensis, Евангелие от Матфея 6:9–13, листы 8v–9r. Прямая Unicode-передача глаголического текста по дипломатическому электронному изданию Софийского университета; квадратные скобки обозначают восстановление повреждённого/неразборчивого места."));
        String csSource = "Церковнославянский молитвенный текст; традиционная богослужебная редакция.";
        prayerData[4].add(new Prayer("Отче нашъ", "Отче нашъ, Иже еси на небесѣхъ, да святится имя Твое, да пріидетъ Царствіе Твое, да будетъ воля Твоя, яко на небеси и на земли. Хлѣбъ нашъ насущный даждь намъ днесь; и остави намъ долги наша, якоже и мы оставляемъ должникомъ нашимъ; и не введи насъ во искушеніе, но избави насъ отъ лукаваго. Аминь.", csSource));
        prayerData[4].add(new Prayer("Молитва мытаря", "Боже, милостивъ буди мнѣ грѣшнику.", "Лк. 18:13; церковнославянский текст."));
        prayerData[4].add(new Prayer("Царю Небесный", "Царю Небесный, Утѣшителю, Душе истины, Иже вездѣ сый и вся исполняяй, Сокровище благихъ и жизни Подателю, пріиди и вселися въ ны, и очисти ны отъ всякія скверны, и спаси, Блаже, души наша.", csSource));
        prayerData[4].add(new Prayer("Трисвятое", "Святый Боже, Святый Крѣпкій, Святый Безсмертный, помилуй насъ. (Трижды.) Слава Отцу и Сыну и Святому Духу, и нынѣ и присно и во вѣки вѣковъ. Аминь.", csSource));
        prayerData[4].add(new Prayer("Псаломъ покаянный", "Помилуй мя, Боже, по велицѣй милости Твоей, и по множеству щедротъ Твоихъ очисти беззаконіе мое.", "Пс. 50:3; церковнославянский Псалтирь."));
        prayerData[4].add(new Prayer("Символъ вѣры", "Вѣрую во единаго Бога Отца, Вседержителя, Творца небу и земли, видимымъ же всѣмъ и невидимымъ. И во единаго Господа Іисуса Христа, Сына Божія, Единороднаго.", "Начало Никео-Цареградскаго Символа вѣры."));
        prayerData[4].add(new Prayer("Богородице Дѣво", "Богородице Дѣво, радуйся, Благодатная Маріе, Господь съ Тобою: благословена Ты въ женахъ, и благословенъ плодъ чрева Твоего, яко Спаса родила еси душъ нашихъ.", csSource));
        prayerData[4].add(new Prayer("Іисусова молитва", "Господи Іисусе Христе, Сыне Божій, помилуй мя грѣшнаго.", csSource));
        prayerData[4].add(new Prayer("Молитва предъ трапезою", "Очи всѣхъ на Тя уповаютъ, Господи, и Ты даеши имъ пищу во благовременіи. Отверзаеши Ты руку Твою, и исполняеши всяко животно благоволенія.", "Пс. 144:15–16; церковнославянский Псалтирь."));
        prayerData[4].add(new Prayer("Молитва ко Пресвятѣй Троицѣ", "Пресвятая Троице, помилуй насъ; Господи, очисти грѣхи наша; Владыко, прости беззаконія наша; Святый, посѣти и исцѣли немощи наша, имене Твоего ради. Господи, помилуй. (Трижды.)", csSource));

        prayerData[5].add(new Prayer("Отче наш", "Отче наш, що єси на небесах! Нехай святиться Ім’я Твоє, нехай прийде Царство Твоє, нехай буде воля Твоя, як на небі, так і на землі. Хліб наш щоденний дай нам сьогодні. І прости нам провини наші, як і ми прощаємо винуватцям нашим. І не введи нас у спокусу, але визволи нас від злого. Бо Твоє є Царство, і сила, і слава навіки. Амінь.", "Традиційний український переклад молитви Господньої; формулювання можуть відрізнятися в церковних виданнях."));
        prayerData[5].add(new Prayer("Молитва митаря", "Боже, будь милостивий до мене, грішного.", "Євангеліє від Луки 18:13; український переклад."));
        prayerData[5].add(new Prayer("Царю Небесний", "Царю Небесний, Утішителю, Душе істини, що всюди єси і все наповнюєш, Скарбе благ і Подателю життя, прийди і вселися в нас, і очисти нас від усякої скверни, і спаси, Благий, душі наші.", "Традиційна молитва до Святого Духа; український переклад."));
        prayerData[5].add(new Prayer("Трисвяте", "Святий Боже, Святий Кріпкий, Святий Безсмертний, помилуй нас. (Тричі.)", "Традиційний богослужбовий текст українською."));
        prayerData[5].add(new Prayer("Псалом покаяння", "Помилуй мене, Боже, з великої милості Твоєї і з великого милосердя Твого очисти беззаконня моє.", "Псалом 50:3; український переклад."));
        prayerData[5].add(new Prayer("Символ віри", "Вірую в єдиного Бога Отця, Вседержителя, Творця неба і землі, всього видимого й невидимого. І в єдиного Господа Ісуса Христа, Сина Божого, Єдинородного, від Отця народженого перед усіма віками.", "Початок Нікейсько-Царгородського Символу віри; український переклад."));
        prayerData[5].add(new Prayer("Богородице Діво", "Богородице Діво, радуйся, Благодатна Маріє, Господь з Тобою; благословенна Ти між жінками, і благословенний плід лона Твого, бо Ти породила Спасителя душ наших.", "Традиційна молитва до Богородиці; український переклад."));
        prayerData[5].add(new Prayer("Ісусова молитва", "Господи Ісусе Христе, Сину Божий, помилуй мене, грішного.", "Традиційна Ісусова молитва українською."));
        prayerData[5].add(new Prayer("Молитва перед трапезою", "Очі всіх уповають на Тебе, Господи, і Ти даєш їм поживу своєчасно. Ти відкриваєш руку Твою і насичуєш усе живе благоволінням.", "Псалом 144:15–16; український переклад."));
        prayerData[5].add(new Prayer("Молитва після трапези", "Дякуємо Тобі, Христе Боже наш, що Ти наситив нас земними Твоїми благами; не позбав нас і Небесного Твого Царства, але, як посеред учнів Твоїх прийшов Ти, Спасителю, мир даючи їм, прийди до нас і спаси нас.", "Традиційна подячна молитва після трапези; український переклад."));
    }

    private int[] palette() {
        if (theme == 1) return new int[]{0xFF17191B,0xFFE8E1D2,0xFFB7A58A,0xFF25292D,0xFFF4EBDD,0xFFC5A66B,0xFF34383B};
        if (theme == 2) return new int[]{0xFF211A2B,0xFFFFF0F7,0xFFD8B8D8,0xFF39243F,0xFFFFF4FA,0xFFFF83B8,0xFF80518B};
        return new int[]{0xFF11180F,0xFFE9E0C6,0xFFC8C0A5,0xFF45482E,0xFFE7DFC2,0xFFBDA66A,0xFF343B29};
    }
    private GradientDrawable prideSelection() {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{0xFFE84A75,0xFFFF984E,0xFFFFD65A,0xFF65C98A,0xFF55A8E8,0xFF9A72D5});
        d.setCornerRadius(dp(16));
        return d;
    }
    private Drawable prideFlagBackground() {
        final int[] stripes = {0xFF078D70,0xFF26CEAA,0xFF98E8C1,0xFFFFFFFF,0xFF7BADE2,0xFF4A6FE3,0xFF3D1A78};
        return new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override public void draw(Canvas canvas) {
                android.graphics.Rect b = getBounds();
                float stripeHeight = b.height() / (float)stripes.length;
                for (int i=0;i<stripes.length;i++) {
                    paint.setColor(stripes[i]);
                    paint.setAlpha(255);
                    canvas.drawRect(b.left,b.top+i*stripeHeight,b.right,
                        i==5?b.bottom:b.top+(i+1)*stripeHeight,paint);
                }
            }
            @Override public void setAlpha(int alpha) {}
            @Override public void setColorFilter(android.graphics.ColorFilter filter) {}
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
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
        super.onCreate(state); hideSystemBars(); preparePrayerData(); preloadIntroVideos();
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        language = p.getInt(LANG_KEY,-1); theme = p.getInt(THEME_KEY,0); font = p.getInt(FONT_KEY,0);
        prideThemeUnlocked = p.getBoolean("pride_theme_unlocked", false);
        if (language == 5 && !prideThemeUnlocked) {
            prideThemeUnlocked = true;
            p.edit().putBoolean("pride_theme_unlocked", true).apply();
        }
        textSizeChoice = p.getInt(TEXT_SIZE_KEY,1);
        textWidthChoice = p.getInt(TEXT_WIDTH_KEY,1);
        if (textWidthChoice < 0 || textWidthChoice >= textWidthNames.length) textWidthChoice = 1;
        if (textSizeChoice < 0 || textSizeChoice >= textSizeNames.length) textSizeChoice = 1;
        if (font < 0 || font >= fontNames.length) font = 0;
        if (theme < 0 || theme >= themeNames.length) theme = 0;
        if (language < 0 || language >= languageNames.length) { language = 0; chooseLanguage(true); } else showPrayerScreen();
    }
    private String s(int index) { return ui[language][index]; }
    private void chooseLanguage(boolean first) {
        String dialogTitle = first ? "Выберите язык молитв" : s(5);
        new AlertDialog.Builder(this).setTitle(dialogTitle)
            .setSingleChoiceItems(languageNames,language,(dialog,which)->{
                language=which;
                SharedPreferences prefs=getSharedPreferences(PREFS,MODE_PRIVATE);
                boolean ancientLanguage = which >= 1 && which <= 4;
                boolean showAncientIntro = ancientLanguage && !prefs.getBoolean("old_russian_intro_seen",false);
                boolean showUkrainianIntro = which == 5;
                SharedPreferences.Editor editor=prefs.edit().putInt(LANG_KEY,language);
                if (language == 5) { prideThemeUnlocked=true; editor.putBoolean("pride_theme_unlocked",true); }
                if (showAncientIntro) editor.putBoolean("old_russian_intro_seen",true);
                editor.apply();
                dialog.dismiss();
                showPrayerScreen();
                if (showAncientIntro) playOldRussianIntro();
                else if (showUkrainianIntro) playFullscreenIntro("ukrainian_intro.mp4");
            }).setCancelable(!first).show();
    }
    private void chooseFont() {
        new AlertDialog.Builder(this).setTitle(s(11)).setSingleChoiceItems(fontNames,font,(d,w)->{
            font=w; getSharedPreferences(PREFS,MODE_PRIVATE).edit().putInt(FONT_KEY,font).apply(); d.dismiss(); showSettingsScreen();
        }).setNegativeButton(s(8),null).show();
    }
    private void chooseTextSize() {
        new AlertDialog.Builder(this).setTitle("Размер текста молитв").setSingleChoiceItems(textSizeNames,textSizeChoice,(d,w)->{
            textSizeChoice=w; getSharedPreferences(PREFS,MODE_PRIVATE).edit().putInt(TEXT_SIZE_KEY,textSizeChoice).apply();
            d.dismiss(); showSettingsScreen();
        }).setNegativeButton(s(8),null).show();
    }

    private void chooseTextWidth() {
        new AlertDialog.Builder(this).setTitle("Ширина текстовой области").setSingleChoiceItems(textWidthNames,textWidthChoice,(d,w)->{
            textWidthChoice=w; getSharedPreferences(PREFS,MODE_PRIVATE).edit().putInt(TEXT_WIDTH_KEY,textWidthChoice).apply();
            d.dismiss(); showSettingsScreen();
        }).setNegativeButton(s(8),null).show();
    }

    private void chooseTheme() {
        new AlertDialog.Builder(this).setTitle(s(10)).setSingleChoiceItems(themeNames,theme,(d,w)->{
            d.dismiss();
            if (w == 2 && language != 5) { playPrideIntro(); return; }
            theme=w;
            getSharedPreferences(PREFS,MODE_PRIVATE).edit().putInt(THEME_KEY,theme).apply();
            showPrayerScreen();
        }).setNegativeButton(s(8),null).show();
    }

    private volatile boolean introVideosPreloading = false;

    private void preloadIntroVideos() {
        if (introVideosPreloading) return;
        introVideosPreloading = true;
        new Thread(() -> {
            try {
                downloadIntroVideo("pride_intro.mp4");
                downloadIntroVideo("old_russian_intro.mp4");
            } finally {
                introVideosPreloading = false;
            }
        }, "intro-video-preload").start();
    }

    private void downloadIntroVideo(String fileName) {
        File target = new File(getCacheDir(), fileName);
        if (target.isFile() && target.length() > 0) return;
        File temporary = new File(getCacheDir(), fileName + ".part");
        HttpURLConnection connection = null;
        try {
            URL url = new URL("https://raw.githubusercontent.com/mihabaraskov-rgb/gospodu-poslanie/main/" + fileName);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(7000);
            connection.setReadTimeout(10000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", "Gospodu-Poslanie-Android");
            connection.connect();
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) return;
            try (InputStream input = connection.getInputStream(); FileOutputStream output = new FileOutputStream(temporary)) {
                byte[] buffer = new byte[16384];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                output.flush();
            }
            if (temporary.length() > 0) {
                if (target.exists()) target.delete();
                temporary.renameTo(target);
            }
        } catch (Exception ignored) {
            temporary.delete();
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private FrameLayout activeVideoOverlay;
    private int introResetTapCount = 0;

    private void playFullscreenIntro(String fileName) {
        if (activeVideoOverlay != null) return;
        FrameLayout host = findViewById(android.R.id.content);
        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.BLACK);
        overlay.setAlpha(0f);
        overlay.setClickable(true);

        VideoView video = new VideoView(this);
        File cachedVideo = new File(getCacheDir(), fileName);
        if (cachedVideo.isFile() && cachedVideo.length() > 0) {
            video.setVideoURI(Uri.fromFile(cachedVideo));
        } else {
            video.setVideoURI(Uri.parse("https://raw.githubusercontent.com/mihabaraskov-rgb/gospodu-poslanie/main/" + fileName));
        }
        overlay.addView(video,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));

        LinearLayout loading = new LinearLayout(this);
        loading.setOrientation(LinearLayout.VERTICAL);
        loading.setGravity(Gravity.CENTER);
        ProgressBar spinner = new ProgressBar(this);
        loading.addView(spinner,new LinearLayout.LayoutParams(dp(48),dp(48)));
        TextView loadingText = text("Загрузка видео…",16,Color.WHITE);
        loadingText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams loadingTextParams=new LinearLayout.LayoutParams(-2,-2);
        loadingTextParams.topMargin=dp(14);
        loading.addView(loadingText,loadingTextParams);
        overlay.addView(loading,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));

        host.addView(overlay,new FrameLayout.LayoutParams(-1,-1));
        activeVideoOverlay = overlay;
        overlay.animate().alpha(1f).setDuration(180).start();

        final boolean[] closing = {false};
        Runnable closeVideo = () -> {
            if (activeVideoOverlay != overlay || closing[0]) return;
            closing[0]=true;
            overlay.animate().alpha(0f).setDuration(220).withEndAction(() -> {
                video.stopPlayback();
                host.removeView(overlay);
                activeVideoOverlay = null;
                hideSystemBars();
            }).start();
        };
        video.setOnCompletionListener(player -> closeVideo.run());
        video.setOnPreparedListener(player -> {
            loading.setVisibility(View.GONE);
            video.start();
        });
        video.setOnErrorListener((player,what,extra) -> {
            loadingText.setText("Не удалось загрузить видео");
            spinner.setVisibility(View.GONE);
            overlay.postDelayed(closeVideo,1100);
            return true;
        });
    }

    private void playPrideIntro() {
        playFullscreenIntro("pride_intro.mp4");
    }

    private void playOldRussianIntro() {
        playFullscreenIntro("old_russian_intro.mp4");
    }

    @Override public void onBackPressed() {
        if (activeVideoOverlay != null) {
            activeVideoOverlay.performClick();
            return;
        }
        super.onBackPressed();
    }

    private void showPrayerScreen() {
        int[] c=palette();
        LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(pageSideMargins[textWidthChoice]),0,dp(pageSideMargins[textWidthChoice]),dp(12)); page.setBackground(theme == 2 ? prideFlagBackground() : new android.graphics.drawable.ColorDrawable(c[0]));
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(pageSideMargins[textWidthChoice]),dp(42),dp(pageSideMargins[textWidthChoice]),dp(28)); root.setBackgroundColor(Color.TRANSPARENT);
        scroll.setFillViewport(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOnScrollChangeListener((View v,int x,int y,int oldX,int oldY)->{ if (!restoringPrayerScreen) prayerScrollY=y; });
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
        if (language == 2 || language == 3) {
            addGroupLabel("Текст добавлен", c);
            addCategory(0,c);
            addGroupLabel("Текст пока не добавлен", c);
            for (int i=1;i<10;i++) addCategory(i,c);
        } else {
            for(int i=0;i<10;i++) addCategory(i,c);
        }
        page.addView(makeNavigation(false,c),new LinearLayout.LayoutParams(-1,-2)); setContentView(page);
        restoringPrayerScreen=true;
        final boolean runRevealAnimation = animatePrayerReveal;
        animatePrayerReveal = false;
        root.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                if (root.getViewTreeObserver().isAlive()) root.getViewTreeObserver().removeOnPreDrawListener(this);
                // Restore the previous scroll position before the first frame is drawn.
                scroll.scrollTo(0, prayerScrollY);
                restoringPrayerScreen=false;
                if (runRevealAnimation) animatePrayerCards(root);
                return true;
            }
        });
    }

    private void setRoundedRevealClip(android.view.ViewGroup section, int visibleHeight) {
        final int clipHeight = Math.max(0, visibleHeight);
        section.setClipToOutline(true);
        section.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View view, Outline outline) {
                int bottom = Math.min(view.getHeight(), clipHeight);
                outline.setRoundRect(0, 0, view.getWidth(), bottom, dp(18));
            }
        });
        section.invalidateOutline();
    }

    private void clearRoundedRevealClip(android.view.ViewGroup section) {
        section.setClipToOutline(false);
        section.setOutlineProvider(null);
        section.invalidateOutline();
    }

    private void animatePrayerCards(LinearLayout root) {
        int[] order = {0};
        animatePrayerCardsRecursive(root, order);
    }
    private void animatePrayerCardsRecursive(android.view.ViewGroup parent, int[] order) {
        for (int i=0;i<parent.getChildCount();i++) {
            View v=parent.getChildAt(i);
            if (("prayer_section_"+animatingCategoryIndex).equals(v.getTag())) {
                final android.view.ViewGroup section=(android.view.ViewGroup)v;
                int w=section.getWidth(), h=section.getHeight();
                View header=section.getChildAt(0);
                int headerBottom=header==null?0:header.getBottom();
                if (w<=0 || h<=headerBottom) continue;
                setRoundedRevealClip(section,headerBottom);
                ValueAnimator reveal=ValueAnimator.ofInt(headerBottom,h);
                reveal.setDuration(700);
                reveal.setStartDelay(order[0]++ * 25L);
                reveal.setInterpolator(new PathInterpolator(0.22f,0.68f,0.18f,1f));
                reveal.addUpdateListener(a->setRoundedRevealClip(section,(int)a.getAnimatedValue()));
                reveal.addListener(new android.animation.AnimatorListenerAdapter(){
                    @Override public void onAnimationEnd(android.animation.Animator animation){clearRoundedRevealClip(section);}
                });
                reveal.start();
            } else if (v instanceof android.view.ViewGroup) {
                animatePrayerCardsRecursive((android.view.ViewGroup)v, order);
            }
        }
    }

    private void addGroupLabel(String label, int[] c) {
        TextView group = text(label, 14, c[2]);
        group.setTypeface(Typeface.create(fontFamilies[font], Typeface.BOLD));
        group.setLetterSpacing(0.06f);
        group.setPadding(dp(4), dp(18), dp(4), dp(2));
        content.addView(group);
    }

    private void addCategory(int index,int[] c) {
        LinearLayout section=new LinearLayout(this); section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(14),dp(12),dp(14),dp(5)); section.setBackground(shape(c[3],22,c[6]));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.topMargin=dp(14); content.addView(section,sp);
        section.setPadding(0,0,0,0);
        section.setTag("prayer_section_"+index);
        section.setBackground(theme == 2 ? new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT) : shape(c[3],18,c[6]));
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setMinimumHeight(dp(62));
        heading.setPadding(dp(16),dp(8),dp(16),dp(8));
        heading.setBackground(shape(0xC0181820,18,0));
        TextView arrow = text("›",27,c[1]);
        arrow.setGravity(Gravity.CENTER);
        arrow.setRotation(expanded[index] ? 90f : 0f);
        heading.addView(arrow,new LinearLayout.LayoutParams(dp(28),-1));
        TextView label = text(categories[language][index],18,c[1]);
        label.setGravity(Gravity.CENTER);
        label.setTypeface(Typeface.create(fontFamilies[font],Typeface.BOLD));
        heading.addView(label,new LinearLayout.LayoutParams(0,-2,1));
        heading.setOnClickListener(v->{
            boolean closing=expanded[index];
            float target=closing?0f:90f;
            arrow.animate().rotation(target)
                .setDuration(360)
                .setInterpolator(new PathInterpolator(0.20f,0.72f,0.28f,1f)).start();
            if (closing) {
                int w=section.getWidth(), h=section.getHeight();
                View header=section.getChildAt(0);
                int headerBottom=header==null?0:header.getBottom();
                if (w<=0 || h<=headerBottom) { expanded[index]=false; showPrayerScreen(); return; }
                android.view.ViewGroup.LayoutParams sectionParams=section.getLayoutParams();
                int collapsedHeight=header.getMeasuredHeight();
                section.setClipToOutline(false);
                section.setOutlineProvider(null);
                ValueAnimator hide=ValueAnimator.ofInt(h,collapsedHeight);
                hide.setDuration(440);
                hide.setInterpolator(new PathInterpolator(0.22f,0.0f,0.25f,1f));
                hide.addUpdateListener(a->{
                    sectionParams.height=(int)a.getAnimatedValue();
                    section.setLayoutParams(sectionParams);
                });
                hide.addListener(new android.animation.AnimatorListenerAdapter(){
                    @Override public void onAnimationEnd(android.animation.Animator animation){
                        sectionParams.height=-2;
                        section.setLayoutParams(sectionParams);
                        expanded[index]=false;
                        animatingCategoryIndex=-1;
                        showPrayerScreen();
                    }
                });
                hide.start();
            } else {
                expanded[index]=true;
                animatingCategoryIndex=index;
                animatePrayerReveal=true;
                showPrayerScreen();
            }
        });
        section.addView(heading,new LinearLayout.LayoutParams(-1,-2));
        if(!expanded[index]) return;
        ArrayList<Prayer> list=prayerData[language];
        if(index >= list.size()) {
            section.addView(text(s(12),16,c[2]));
            return;
        }
        Prayer p=list.get(index);
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(44),dp(2),dp(18),dp(18));
        card.setBackgroundColor(Color.TRANSPARENT);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);
        cp.topMargin=0; cp.bottomMargin=0; section.addView(card,cp);
        TextView pt=text(p.title,Math.min(24, prayerTextSizes[textSizeChoice]),c[1]); pt.setTypeface(language == 3 ? glagoliticFont() : Typeface.create(fontFamilies[font],Typeface.BOLD)); card.addView(pt);
        TextView body=text(p.text,prayerTextSizes[textSizeChoice],c[4]);
        body.setTypeface(language == 3 ? glagoliticFont() : Typeface.create(fontFamilies[font],Typeface.NORMAL));
        body.setLineSpacing(dp(4),1.0f); body.setIncludeFontPadding(false);
        if (language == 5) {
            body.setPadding(dp(12),dp(10),dp(12),dp(10));
            body.setBackground(shape(0xC0181820,14,0));
        } else {
            body.setPadding(0,dp(7),0,dp(8));
        }
        card.addView(body);
        TextView src=text(s(13)+": "+p.source,12,c[2]); card.addView(src);
        card.setTag("prayer_card_"+index);
        card.setAlpha(1f);
        section.setClipChildren(false);
        section.setClipToPadding(false);
    }

    private void addSpecialThanks(int[] c) {
        LinearLayout section=new LinearLayout(this); section.setOrientation(LinearLayout.VERTICAL);
        section.setPadding(dp(14),dp(12),dp(14),dp(10)); section.setBackground(shape(c[3],22,c[6]));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.topMargin=dp(14); content.addView(section,sp);
        TextView heading=text((specialThanksExpanded?"⌄  ":"›  ")+s(14),22,c[1]);
        heading.setTypeface(Typeface.create(fontFamilies[font],Typeface.BOLD)); heading.setOnClickListener(v->{specialThanksExpanded=!specialThanksExpanded;showSettingsScreen();});
        section.addView(heading);
        if(specialThanksExpanded) {
            String thanks = "Кодер: Чат ЖПТ.\\nГлавный дед который ничего не делал: Огрызок.\\nПопавшие по блату:\\n\\nКакой то мужик, случайно попал, я его даже не знаю:\\nСтепаныч";
            android.text.SpannableString styled = new android.text.SpannableString(thanks);
            int ogrStart = thanks.indexOf("Огрызок.");
            int ogrEnd = ogrStart + "Огрызок.".length();
            styled.setSpan(new android.text.style.ClickableSpan() {
                @Override public void onClick(View widget) {
                    introResetTapCount++;
                    if(introResetTapCount>=10) {
                        introResetTapCount=0;
                        playFullscreenIntro("ogryzok_intro.mp4");
                    }
                }
                @Override public void updateDrawState(android.text.TextPaint ds) {
                    ds.setColor(c[4]);
                    ds.setUnderlineText(false);
                }
            }, ogrStart, ogrEnd, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            TextView thanksView=text("",16,c[4]);
            thanksView.setText(styled);
            thanksView.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
            thanksView.setHighlightColor(Color.TRANSPARENT);
            section.addView(thanksView);
        }
    }
    private void showSettingsScreen() {
        int[] c=palette(); LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(pageSideMargins[textWidthChoice]),dp(42),dp(pageSideMargins[textWidthChoice]),dp(12)); page.setBackground(theme == 2 ? prideFlagBackground() : new android.graphics.drawable.ColorDrawable(c[0]));
        TextView title=text(s(4),28,c[1]); title.setTypeface(Typeface.create(fontFamilies[font],Typeface.BOLD)); title.setGravity(Gravity.CENTER); page.addView(title);
        title.setOnClickListener(v->{
            introResetTapCount++;
            if (introResetTapCount >= 10) {
                introResetTapCount=0;
                getSharedPreferences(PREFS,MODE_PRIVATE).edit().putBoolean("old_russian_intro_seen",false).apply();
            }
        });
        Button lb=makeButton(s(5)+": "+languageNames[language]+"  ·  "+s(3),c[3],c[4]);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(20); page.addView(lb,lp); lb.setOnClickListener(v->chooseLanguage(false));
        Button fb=makeButton(s(6)+": "+fontNames[font]+"  ·  "+s(3),c[3],c[4]);
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2); fp.topMargin=dp(12); page.addView(fb,fp); fb.setOnClickListener(v->chooseFont());
        content=page;
        Button sizeButton = makeButton("Размер текста молитв: "+textSizeNames[textSizeChoice]+"  ·  Изменить",c[3],c[4]);
        LinearLayout.LayoutParams sizeLp=new LinearLayout.LayoutParams(-1,-2); sizeLp.topMargin=dp(12); page.addView(sizeButton,sizeLp);
        sizeButton.setOnClickListener(v->chooseTextSize());
        Button widthButton=makeButton("Ширина текста: "+textWidthNames[textWidthChoice]+"  ·  Изменить",c[3],c[4]);
        LinearLayout.LayoutParams widthLp=new LinearLayout.LayoutParams(-1,-2); widthLp.topMargin=dp(12); page.addView(widthButton,widthLp);
        widthButton.setOnClickListener(v->chooseTextWidth());
        addSpecialThanks(c);
        page.addView(new android.view.View(this),new LinearLayout.LayoutParams(1,0,1));
        page.addView(makeNavigation(true,c),new LinearLayout.LayoutParams(-1,-2)); setContentView(page);
    }
    private LinearLayout makeNavigation(boolean selected,int[] c) {
        LinearLayout bar=new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(6),dp(6),dp(6),dp(6));
        bar.setBackground(theme == 2 ? new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT) : shape(c[3],20,c[6]));
        bar.setFocusable(false);
        bar.setFocusableInTouchMode(false);

        TextView prayers=text(s(7),18,c[4]);
        TextView settings=text(s(4),18,c[4]);
        prayers.setGravity(Gravity.CENTER);
        settings.setGravity(Gravity.CENTER);
        prayers.setPadding(dp(8),0,dp(8),0);
        settings.setPadding(dp(8),0,dp(8),0);
        prayers.setMinHeight(dp(50));
        settings.setMinHeight(dp(50));
        prayers.setFocusable(false);
        settings.setFocusable(false);
        prayers.setFocusableInTouchMode(false);
        settings.setFocusableInTouchMode(false);
        prayers.setClickable(true);
        settings.setClickable(true);
        prayers.setStateListAnimator(null);
        settings.setStateListAnimator(null);
        if (Build.VERSION.SDK_INT >= 26) {
            prayers.setDefaultFocusHighlightEnabled(false);
            settings.setDefaultFocusHighlightEnabled(false);
        }

        // selected=true means the Settings screen is currently open.
        prayers.setBackground(!selected ? (theme == 2 ? prideSelection() : shape(c[5],16,0)) : new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        settings.setBackground(selected ? (theme == 2 ? prideSelection() : shape(c[5],16,0)) : new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        if (pendingNavigationAnimation) {
            TextView active = selected ? settings : prayers;
            active.setAlpha(0.35f);
            active.setScaleY(0.86f);
            active.animate().alpha(1f).scaleY(1f).setDuration(280)
                .setInterpolator(new PathInterpolator(0.2f,0.7f,0.2f,1f)).start();
            pendingNavigationAnimation = false;
        }
        prayers.setOnClickListener(v->{
            if (!selected) return;
            pendingNavigationAnimation=true;
            showPrayerScreen();
        });
        settings.setOnClickListener(v->{
            if (selected) return;
            pendingNavigationAnimation=true;
            showSettingsScreen();
        });

        bar.addView(prayers,new LinearLayout.LayoutParams(0,-1,1));
        bar.addView(settings,new LinearLayout.LayoutParams(0,-1,1));
        LinearLayout wrapper=new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(bar,new LinearLayout.LayoutParams(-1,dp(62)));
        return wrapper;
    }
    private LinearLayout wrapNavigation(FrameLayout frame,LinearLayout.LayoutParams ignored) {
        LinearLayout wrapper=new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.addView(frame,new LinearLayout.LayoutParams(-1,dp(62)));
        return wrapper;
    }}
