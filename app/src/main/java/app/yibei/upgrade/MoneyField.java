package app.yibei.upgrade;

import android.graphics.*;
import android.text.*;
import android.util.TypedValue;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;

final class MoneyField extends LinearLayout {
    final EditText editor;
    final Ui ui;
    MoneyField(Ui ui, int id, boolean full) {
        super(ui);
        this.ui=ui;
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        ui.pad(this,12,0,10,0);
        setBackground(ui.box(Ui.PAGE,14,Ui.TAN,1.4f));
        ui.add(this,ui.label("¥",25,Ui.INK,true),Ui.AUTO,40);
        ui.gap(this,6);
        editor=ui.stretch(this,new EditText(ui),54);
        editor.setId(id);
        editor.setHint("输入金额");
        editor.setContentDescription("电脑升级目标金额，单位元");
        editor.setHintTextColor(0xff9B8060);
        editor.setTextColor(Ui.INK);
        editor.setSingleLine(true);
        editor.setIncludeFontPadding(false);
        editor.setPadding(0,0,0,0);
        editor.setBackground(null);
        editor.setTypeface(Typeface.DEFAULT_BOLD);
        editor.setGravity(Gravity.CENTER_VERTICAL);
        editor.setTextSize(TypedValue.COMPLEX_UNIT_PX,(ui.compact?18:20)*ui.scale);
        // Preserve pasted input for validation rather than silently stripping bad characters or minus signs.
        editor.setRawInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        editor.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        if(android.os.Build.VERSION.SDK_INT>=26) editor.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        editor.setOnFocusChangeListener((v,focused)->setBackground(ui.box(focused?Ui.PAPER:Ui.PAGE,14,
            focused?Ui.GREEN:Ui.TAN,focused?1.8f:1.4f)));
        editor.addTextChangedListener(new TextWatcher(){
            public void afterTextChanged(Editable text){
                float max=(full?23:ui.compact?18:21)*ui.scale;
                float measured=editor.getPaint().measureText(text.toString());
                if(editor.getWidth()>0 && measured>0) max=Math.min(max,Math.max(14*ui.scale,
                        (editor.getWidth()-ui.dp(4))*editor.getTextSize()/measured));
                if(Math.abs(editor.getTextSize()-max)>.1f) editor.setTextSize(TypedValue.COMPLEX_UNIT_PX,max);
            }
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
        });
    }
    long value() { return Goal.parse(editor.getText().toString()); }
    void listen(Runnable update, Runnable submit) {
        editor.setOnEditorActionListener((v,a,e)->{
            if(a==EditorInfo.IME_ACTION_DONE || (e!=null && e.getKeyCode()==KeyEvent.KEYCODE_ENTER && e.getAction()==KeyEvent.ACTION_UP)) {
                submit.run();return true;
            }
            return false;
        });
        editor.addTextChangedListener(new TextWatcher(){
            public void afterTextChanged(Editable t){ update.run(); }
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
        });
    }
    String issue() {
        String s=editor.getText().toString().trim();
        if(s.isEmpty() || s.matches("0+(\\.0*)?")) return "请输入大于 0 的金额";
        return "请输入有效金额，最多 7 位整数、2 位小数";
    }
}
