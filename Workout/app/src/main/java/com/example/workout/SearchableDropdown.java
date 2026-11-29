package com.example.workout;

import android.content.Context;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatAutoCompleteTextView;

public class SearchableDropdown extends AppCompatAutoCompleteTextView {

    public SearchableDropdown(Context context) {
        super(context);
    }

    public SearchableDropdown(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SearchableDropdown(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    //the whole point of this class was to override this function, so that when no text is there
    // it shows everything instead of nothing
    @Override
    public boolean enoughToFilter() {
        return true;
    }
}