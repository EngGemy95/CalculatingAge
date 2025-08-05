package com.fci_zu_eng_gemy_95.getmyage;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.chrono.HijrahChronology;
import java.time.chrono.HijrahDate;
import java.time.chrono.IsoChronology;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import com.fci_zu_eng_gemy_95.getmyage.databinding.DialogOfGeneralSettingsBinding;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.android.play.core.tasks.OnSuccessListener;
import com.google.android.play.core.tasks.Task;
import com.sanojpunchihewa.updatemanager.UpdateManager;

import static com.google.android.play.core.install.model.AppUpdateType.IMMEDIATE;

public class Home extends AppCompatActivity {

    private static final int UPDATE_REQUEST_CODE = 6001;
    TextView tv_day, tv_month, tv_year;
    TextView tv_result_day, tv_result_month, tv_result_year;
    TextView hijri_day, hijri_month, hijri_year;
    TextView tv_result_elborg;
    TextView showDayBorn;
    private int day, month, year;
    int finalDay, finalMonth, finalYear;
    private InterstitialAd mInterstitialAd;

    Button calculateBtn;
    ImageButton datePickerBtn;
    DatePickerDialog.OnDateSetListener mDateSetListener;

    String[] monthHijri;

    AppUpdateManager appUpdateManager;

    SharedPreferences preferences;
    SharedPreferences.Editor editor;
    Methods methods;
    private int selected_color;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences("StyleColor", MODE_PRIVATE);
        editor = preferences.edit();

        if (preferences != null) {
            GeneralSettingsData.color = preferences.getInt("color", 0xff50C191);
            GeneralSettingsData.theme = preferences.getInt("theme", R.style.GreenAppTheme);
            //GeneralSettingsData.linear_drawable_background = preferences.getInt("linear_background", 0);
            GeneralSettingsData.selected_languages = preferences.getString("language", "en");
        } else {
            GeneralSettingsData.color = 0xff50C191;
            GeneralSettingsData.theme = R.style.GreenAppTheme;
            //GeneralSettingsData.linear_drawable_background = preferences.getInt("linear_background", 0);
            GeneralSettingsData.selected_languages = Locale.getDefault().getLanguage();
        }

        methods = new Methods();
        setTheme(GeneralSettingsData.theme);

        setContentView(R.layout.activity_home);

        TextView titleView = findViewById(R.id.textView);
        titleView.setText(R.string.home);

        //getSupportActionBar().setTitle(getString(R.string.home));

        appUpdateManager = AppUpdateManagerFactory.create(this);
        callingAppUpdate();

        // Create a full screen content callback.
        FullScreenContentCallback fullScreenContentCallback = new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                mInterstitialAd = null;
            }
        };

        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {

            }
        });

        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(this,"ca-app-pub-9768024421342512/5521970096", adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mInterstitialAd = interstitialAd;
                        interstitialAd.setFullScreenContentCallback(fullScreenContentCallback);
                        Log.i("TAG", "onAdLoaded");
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        Log.i("TAG", loadAdError.getMessage());
                        mInterstitialAd = null;
                    }
                });


     /*   mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback(){
            @Override
            public void onAdDismissedFullScreenContent() {
                // Called when fullscreen content is dismissed.
                Log.d("TAG", "The ad was dismissed.");
            }

            @Override
            public void onAdFailedToShowFullScreenContent(AdError adError) {
                // Called when fullscreen content failed to show.
                Log.d("TAG", "The ad failed to show.");
            }

            @Override
            public void onAdShowedFullScreenContent() {
                // Called when fullscreen content is shown.
                // Make sure to set your reference to null so you don't
                // show it a second time.
                mInterstitialAd = null;
                Log.d("TAG", "The ad was shown.");
            }
        });*/


        // Sample AdMob app ID: ca-app-pub-3940256099942544~3347511713
        //MobileAds.initialize(this, "ca-app-pub-9768024421342512~1673212662");

       /* mInterstitialAd = new InterstitialAd(this);
        mInterstitialAd.setAdUnitId("ca-app-pub-9768024421342512/5521970096");
        */


    /*    mInterstitialAd.loadAd(new AdRequest.Builder().build());

        mInterstitialAd.setAdListener(new AdListener() {
            @Override
            public void onAdClosed() {
                // Load the next interstitial.
                mInterstitialAd.loadAd(new AdRequest.Builder().build());
            }

        });*/

       /* mInterstitialAd.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                // Code to be executed when an ad finishes loading.
                Log.i("Ads", "onAdLoaded");
            }

            @Override
            public void onAdFailedToLoad(int errorCode) {
                // Code to be executed when an ad request fails.
                Log.i("Ads", "onAdFailedToLoad");
            }

            @Override
            public void onAdOpened() {
                // Code to be executed when the ad is displayed.
                Log.i("Ads", "onAdOpened");
            }

            @Override
            public void onAdLeftApplication() {
                // Code to be executed when the user has left the app.
                Log.i("Ads", "onAdLeftApplication");
            }

            @Override
            public void onAdClosed() {
                // Code to be executed when when the interstitial ad is closed.
                Log.i("Ads", "onAdClosed");
            }
        });*/

/*
        ed_day = (EditText) findViewById(R.id.ed_day);
        ed_month = (EditText) findViewById(R.id.ed_month);
        ed_year = (EditText) findViewById(R.id.ed_year);*/

        monthHijri = getResources().getStringArray(R.array.hijriMonths);

        showDayBorn = (TextView) findViewById(R.id.showDayBorn);
        tv_result_elborg = (TextView) findViewById(R.id.tv_result_elborg);

        tv_day = (TextView) findViewById(R.id.dayTV);
        tv_month = (TextView) findViewById(R.id.monthTV);
        tv_year = (TextView) findViewById(R.id.yearTv);

        tv_result_day = (TextView) findViewById(R.id.tv_result_day);
        tv_result_month = (TextView) findViewById(R.id.tv_result_month);
        tv_result_year = (TextView) findViewById(R.id.tv_result_year);

        hijri_day = findViewById(R.id.showHijriDayTV);
        hijri_month = findViewById(R.id.showHijriMonthTV);
        hijri_year = findViewById(R.id.showHijriYearTv);

        calculateBtn = findViewById(R.id.calculate_btn);
        calculateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkDate();
            }
        });

        datePickerBtn = findViewById(R.id.imgBtn);
        datePickerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Calendar calendar = Calendar.getInstance();
                day = calendar.get(Calendar.DAY_OF_MONTH);
                month = calendar.get(Calendar.MONTH);
                year = calendar.get(Calendar.YEAR);

                DatePickerDialog dialog = new DatePickerDialog(
                        Home.this,
                        android.R.style.Theme_Holo_Light_Dialog_MinWidth,
                        mDateSetListener, year, month, day);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.show();
            }
        });

        mDateSetListener = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker datePicker, int year, int month, int day) {

                String dayTxtV = String.format("%02d", day);
                String monthTxtV = String.format("%02d", month + 1);

                tv_day.setText(dayTxtV);
                // we increase month +1
                tv_month.setText(monthTxtV);
                tv_year.setText(year + "");
            }
        };

        //Toast.makeText(getApplicationContext(), day + " / " + month + " / " + year + " ", Toast.LENGTH_SHORT).show();


    }

    public void checkDate() {
        if (mInterstitialAd != null) {
            mInterstitialAd.show(Home.this);
        } else {
            Log.d("TAG", "The interstitial ad wasn't ready yet.");
        }

        if (tv_day.getText().toString().equals("")
                || tv_month.getText().toString().equals("")
                || tv_year.getText().toString().equals("")) {
            Toast.makeText(getApplicationContext(), R.string.please_enter_all_data, Toast.LENGTH_LONG).show();
        } else {
            int dayValue = Integer.parseInt(tv_day.getText().toString());
            int monthValue = Integer.parseInt(tv_month.getText().toString());
            int yearValue = Integer.parseInt(tv_year.getText().toString());

            int[] newArr = getNewDate(
                    Integer.parseInt(tv_day.getText().toString()), day,
                    Integer.parseInt(tv_month.getText().toString()), month + 1,
                    Integer.parseInt(tv_year.getText().toString()), year);
            //Toast.makeText(getApplicationContext(), newArr[0] + " / " + newArr[1] + " / " + newArr[2], Toast.LENGTH_LONG).show();

            tv_result_day.setText(String.format("%02d", newArr[0]));
            tv_result_month.setText(String.format("%02d", newArr[1]));
            tv_result_year.setText(String.format("%02d", newArr[2]));

            showDayBorn.setText(getBirthDay(yearValue, monthValue, dayValue));
            tv_result_elborg.setText(getElborg(dayValue, monthValue));


            getHijriDate(
                    Integer.parseInt(tv_day.getText().toString()),
                    Integer.parseInt(tv_month.getText().toString()),
                    Integer.parseInt(tv_year.getText().toString())
            );

            /*tv_day.setText("");
            tv_month.setText("");
            tv_year.setText("");*/

        }

    }

    private int[] getNewDate(int oldDay, int nowDay, int oldMonth, int nowMonth, int oldYear, int nowYear) {
        int[] arr = new int[3];

        int newDay = nowDay - oldDay;
        if (newDay < 0) {
            nowDay = nowDay + 30;
            newDay = nowDay - oldDay;
            nowMonth = nowMonth - 1;
            finalDay = newDay;
        }
        finalDay = newDay;
        int newMonth = nowMonth - oldMonth;
        if (newMonth < 0) {
            nowMonth = nowMonth + 12;
            newMonth = nowMonth - oldMonth;
            nowYear = nowYear - 1;
            finalMonth = newMonth;
        }
        finalMonth = newMonth;
        finalYear = nowYear - oldYear;
        arr[0] = finalDay;
        arr[1] = finalMonth;
        arr[2] = finalYear;
        return arr;
    }

    private String getBirthDay(int year, int month, int day) {
        String input_date = day + "/" + month + "/" + year;
        SimpleDateFormat format1 = new SimpleDateFormat("dd/MM/yyyy");
        Date dt1 = null;
        try {
            dt1 = format1.parse(input_date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        DateFormat format2 = new SimpleDateFormat("EEEE");
        String finalDays = format2.format(dt1);
        return finalDays;
    }


    private String getElborg(int day, int month) {
        if ((day >= 21 && day <= 31 && month == 3) || (day >= 1 && day <= 19 && month == 4)) {
            return getString(R.string.el7aml);
        }
        if ((day >= 20 && day <= 30 && month == 4) || (day >= 1 && day <= 20 && month == 5)) {
            return getString(R.string.elthor);
        }
        if ((day >= 21 && day <= 31 && month == 5) || (day >= 1 && day <= 20 && month == 6)) {
            return getString(R.string.gawzaa);
        }
        if ((day >= 21 && day <= 30 && month == 6) || (day >= 1 && day <= 22 && month == 7)) {
            return getString(R.string.saratan);
        }
        if ((day >= 23 && day <= 30 && month == 6) || (day >= 1 && day <= 22 && month == 8)) {
            return getString(R.string.asd);
        }
        if ((day >= 23 && day <= 31 && month == 8) || (day >= 1 && day <= 22 && month == 9)) {
            return getString(R.string.azraa);
        }
        if ((day >= 23 && day <= 30 && month == 9) || (day >= 1 && day <= 23 && month == 10)) {
            return getString(R.string.mezan);
        }
        if ((day >= 24 && day <= 31 && month == 10) || (day >= 1 && day <= 21 && month == 11)) {
            return getString(R.string.akrab);
        }
        if ((day >= 22 && day <= 30 && month == 11) || (day >= 1 && day <= 21 && month == 12)) {
            return getString(R.string.kos);
        }
        if ((day >= 22 && day <= 31 && month == 12) || (day >= 1 && day <= 19 && month == 1)) {
            return getString(R.string.gady);
        }
        if ((day >= 20 && day <= 31 && month == 1) || (day >= 1 && day <= 18 && month == 2)) {
            return getString(R.string.dalw);
        }
        if ((day >= 19 && day <= 29 && month == 2) || (day >= 1 && day <= 20 && month == 3)) {
            return getString(R.string.hoot);
        }
        return "";
    }

    private void doExit() {

        AlertDialog.Builder alertDialog = new AlertDialog.Builder(
                Home.this);

        alertDialog.setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                finish();
            }
        });

        alertDialog.setNegativeButton(R.string.no, null);

        alertDialog.setMessage(R.string.exit_app);
        alertDialog.setTitle(R.string.exit_page);
        alertDialog.show();
    }


    private void goToMoreApps() {
        Intent moreApp = new Intent(Intent.ACTION_VIEW);
        moreApp.setData(Uri.parse("https://play.google.com/store/apps/developer?id=ElarabyApps"));
        startActivity(moreApp);
    }

    @Override
    public void onBackPressed() {
        doExit();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {

        if (keyCode == KeyEvent.KEYCODE_BACK) {
            doExit();
        }

        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.home_menu, menu);
        return true;
        //return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case R.id.menu_share: {
                String appName = "حساب عمرك , واليوم الذى ولدت فيه ,  والبرج الخاص بك ";
                String appLink = "https://play.google.com/store/apps/details?id=com.fci_zu_eng_gemy_95.getmyage";
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT, appName + " \n " + appLink);
                startActivity(Intent.createChooser(share, "Share"));
                break;
            }
            case R.id.menu_moreApps: {
                goToMoreApps();
                break;
            }
            case R.id.change_lang: {
                chooseLanguage();
                break;
            }
            default:
                return super.onOptionsItemSelected(item);
        }
        return true;
    }

    private void chooseLanguage() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        DialogOfGeneralSettingsBinding dialogOfGeneralSettingsBinding = DataBindingUtil
                .inflate(LayoutInflater.from(Home.this), R.layout.dialog_of_general_settings,
                        null, false);

        builder.setView(dialogOfGeneralSettingsBinding.getRoot());
        AlertDialog custom_dialog = builder.create();
        custom_dialog.show();

        switch (GeneralSettingsData.color) {
            case 0xff64706D:
                dialogOfGeneralSettingsBinding.linearHeader.setBackgroundResource(R.drawable.custom_background_gray);
                break;
            default:
                dialogOfGeneralSettingsBinding.linearHeader.setBackgroundResource(R.drawable.custom_background_green);
                break;
        }
        switch (preferences.getString("language", "en")) {
            case "en":
                GeneralSettingsData.selected_languages = "en";
                editor.putString("language", GeneralSettingsData.selected_languages);
                break;

            case "ar":
                GeneralSettingsData.selected_languages = "ar";
                editor.putString("language", GeneralSettingsData.selected_languages);
                break;
        }
        switch (GeneralSettingsData.color) {
            case 0xff64706D:
                dialogOfGeneralSettingsBinding.linearHeader.setBackgroundResource(R.drawable.custom_background_gray);
                dialogOfGeneralSettingsBinding.btnSave.setBackgroundResource(R.drawable.custom_background_gray);
                break;
            default:
                dialogOfGeneralSettingsBinding.linearHeader.setBackgroundResource(R.drawable.custom_background_green);
                dialogOfGeneralSettingsBinding.btnSave.setBackgroundResource(R.drawable.custom_background_green);
                break;
        }

        dialogOfGeneralSettingsBinding.greenColor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //GeneralSettingsData.linear_drawable_background = R.drawable.custom_background_green;
                dialogOfGeneralSettingsBinding.greenColor.setBackgroundResource(R.drawable.circle_green_border);

                //selected_color = 0xff59B7A4;
                selected_color = 0xff50C191;
            }
        });
        dialogOfGeneralSettingsBinding.grayColor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //GeneralSettingsData.linear_drawable_background = R.drawable.custom_background_gray;
                dialogOfGeneralSettingsBinding.grayColor.setBackgroundResource(R.drawable.circle_green_border);

                selected_color = 0xff64706D;
            }
        });
        dialogOfGeneralSettingsBinding.saudiArabicLanguage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GeneralSettingsData.selected_languages = "ar";
                editor.putString("language", GeneralSettingsData.selected_languages);
                dialogOfGeneralSettingsBinding.saudiArabicLanguage.setBackgroundResource(R.drawable.circle_green_border);
            }
        });

        dialogOfGeneralSettingsBinding.englishLanguage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GeneralSettingsData.selected_languages = "en";
                editor.putString("language", GeneralSettingsData.selected_languages);
                dialogOfGeneralSettingsBinding.englishLanguage.setBackgroundResource(R.drawable.circle_green_border);
            }
        });

        dialogOfGeneralSettingsBinding.btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                GeneralSettingsData.color = selected_color;

                methods.setThemeStyle();

                editor.putInt("color", selected_color);
                editor.putInt("theme", GeneralSettingsData.theme);
                editor.apply();

                setLocaleLanguage(preferences.getString("language", "en"), getBaseContext());

                custom_dialog.dismiss();

                Intent intent = new Intent(Home.this, Home.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });

    }

    public static void setLocaleLanguage(String language, Context context) {
        Resources resources = context.getResources();
        DisplayMetrics dm = resources.getDisplayMetrics();
        Configuration config = resources.getConfiguration();
        //if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
        config.setLocale(new Locale(language.toLowerCase()));
       /* } else {
            config.locale = new Locale(language.toLowerCase());
        }*/
        resources.updateConfiguration(config, dm);
    }
    public void getHijriDate(int d, int m, int y) {

        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            LocalDate da = IsoChronology.INSTANCE.date(y, m, d);
            HijrahDate date = HijrahChronology.INSTANCE.date(da);

            String finalDate = (String) date.toString().subSequence(19, 29);
            String year = finalDate.substring(0, 4);
            String month = finalDate.substring(5, 7);
            String day = finalDate.substring(8, 10);

            hijri_day.setText(day);
            hijri_month.setText(monthHijri[Integer.parseInt(month) - 1]);
            hijri_year.setText(year);

        } else {
            // do something for phones running an SDK before lollipop
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage(R.string.warning_sdk)
                    .setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.dismiss();

                        }
                    })
                    .setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.dismiss();
                        }
                    });
            // Create the AlertDialog object and return it
            builder.show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (data == null) return;

        // if (data != null) {
        if (requestCode == UPDATE_REQUEST_CODE) {
            //Toast.makeText(this, "Downloading Start", Toast.LENGTH_SHORT).show();
            if (resultCode != RESULT_OK) {
                //Toast.makeText(this, "Update flow failed", Toast.LENGTH_SHORT).show();
            }
        }
        /*} else {
            return;
        }*/
    }


    @Override
    protected void onResume() {
        super.onResume();
        //callingAppUpdate();
        appUpdateManager.getAppUpdateInfo().addOnSuccessListener(new OnSuccessListener<AppUpdateInfo>() {
            @Override
            public void onSuccess(AppUpdateInfo appUpdateInfo) {
                if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                    // If an in-app update is already running, resume the update.
                    try {
                        appUpdateManager.startUpdateFlowForResult(
                                appUpdateInfo,
                                IMMEDIATE,
                                Home.this,
                                UPDATE_REQUEST_CODE);
                    } catch (IntentSender.SendIntentException e) {
                        e.printStackTrace();
                    }
                }
            }
        });

    }

    public void callingAppUpdate() {

        // Returns an intent object that you use to check for an update.
        Task<AppUpdateInfo> appUpdateInfoTask = appUpdateManager.getAppUpdateInfo();

        // Checks that the platform will allow the specified type of update.
        appUpdateInfoTask.addOnSuccessListener(new OnSuccessListener<AppUpdateInfo>() {
            @Override
            public void onSuccess(AppUpdateInfo result) {
                if (result.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                        // This example applies an immediate update. To apply a flexible update
                        // instead, pass in AppUpdateType.FLEXIBLE
                        && result.isUpdateTypeAllowed(IMMEDIATE)) {
                    // Request the update.
                    try {
                        appUpdateManager.startUpdateFlowForResult(
                                result,
                                IMMEDIATE
                                , Home.this,
                                UPDATE_REQUEST_CODE);
                    } catch (IntentSender.SendIntentException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

}
