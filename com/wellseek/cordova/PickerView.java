package com.wellseek.cordova;

import android.app.Activity;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import java.util.Arrays;
import org.json.JSONArray;

/* JADX INFO: compiled from: SelectorCordovaPlugin.java */
/* JADX INFO: loaded from: classes.dex */
class PickerView {
    private Activity activity;
    private String[] dataToShow;
    private String defaultSelectedItemValue;
    private LinearLayout.LayoutParams numPicerParams;
    private NumberPicker picker;

    public PickerView(Activity activity, JSONArray jSONArray, String str) {
        this.dataToShow = SelectorCordovaPlugin.toStringArray(jSONArray);
        this.defaultSelectedItemValue = str;
        this.activity = activity;
    }

    public NumberPicker getNumberPicker() {
        if (this.picker == null) {
            NumberPicker numberPicker = new NumberPicker(this.activity);
            this.picker = numberPicker;
            numberPicker.setMinValue(0);
            this.picker.setMaxValue(this.dataToShow.length - 1);
            String str = this.defaultSelectedItemValue;
            int iIndexOf = (str == null || str.length() <= 0) ? -1 : Arrays.asList(this.dataToShow).indexOf(this.defaultSelectedItemValue);
            if (iIndexOf < 0) {
                this.picker.setValue(0);
            } else {
                this.picker.setValue(iIndexOf);
            }
            this.picker.setDisplayedValues(this.dataToShow);
            this.picker.setWrapSelectorWheel(SelectorCordovaPlugin.WHEEL_WRAP);
            this.picker.setFocusable(false);
            this.picker.setFocusableInTouchMode(true);
            this.picker.setDescendantFocusability(393216);
            SelectorCordovaPlugin.setNumberPickerTextColor(this.picker, SelectorCordovaPlugin.SELECTOR_THEME.getNumberPickerTextColor());
        }
        return this.picker;
    }

    public LinearLayout.LayoutParams getLayoutParams() {
        if (this.numPicerParams == null) {
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            this.numPicerParams = layoutParams;
            layoutParams.weight = 1.0f;
        }
        return this.numPicerParams;
    }

    public String getDataToShow(int i) {
        return this.dataToShow[i];
    }
}
