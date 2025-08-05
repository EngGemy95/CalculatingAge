package com.fci_zu_eng_gemy_95.getmyage;

public class Methods {
    public void setThemeStyle() {
        switch (GeneralSettingsData.color) {

            case 0xff64706D:
                GeneralSettingsData.theme = R.style.GrayAppTheme;
                //GeneralSettingsData.linear_drawable_background = R.drawable.custom_background_gray;
                break;
            default:
                GeneralSettingsData.theme = R.style.GreenAppTheme;
                //GeneralSettingsData.linear_drawable_background = R.drawable.custom_background_green;
                break;
        }
    }
}
