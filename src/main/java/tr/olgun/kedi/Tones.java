package tr.olgun.kedi;
import android.app.*;
import android.os.*;
import android.media.*;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import android.view.*;

public class Tones extends Activity {
    final int[] rateTenths={20,24,28,32,36,40,45,50,55,60};
    final String[] names={"Yumuşak çağrı","Pes tril","Yükselen çağrı","Alçalan çağrı","Kısa tril","Kuş cıvıltısı","Yükselen tril","İnen ıslık","İnce tril","Hızlı cıvıltı"};
    final Button[] buttons=new Button[rateTenths.length];
    final int ink=0xff153b35, green=0xff126858, paper=0xfff2f7f3;
    MediaPlayer player;
    int active=-1;
    TextView status;
    int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
    GradientDrawable box(int color,int border){
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(color); bg.setCornerRadius(dp(12)); bg.setStroke(dp(1),border);return bg;
    }
    TextView label(String s,int size){
        TextView t=new TextView(this);t.setText(s);t.setTextColor(ink);t.setTextSize(size);return t;
    }
    String name(int i){return names[i];}
    public void onCreate(Bundle state){
        super.onCreate(state);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        getWindow().setStatusBarColor(ink);getWindow().setNavigationBarColor(ink);
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(paper);
        if (android.os.Build.VERSION.SDK_INT >= 35) {
            scroll.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return insets;
            });
        }
        LinearLayout col=new LinearLayout(this);col.setOrientation(1);
        col.setPadding(dp(20),dp(24),dp(20),dp(18));scroll.addView(col);setContentView(scroll);
        TextView heading=label("Kedi",32);heading.setTypeface(Typeface.DEFAULT,1);col.addView(heading);
        TextView hint=label("Bir ses seçin. Her çağrı iki saniye sürer. Durdurmak için aynı düğmeye tekrar dokunun.",16);
        hint.setPadding(0,dp(6),0,dp(16));col.addView(hint);
        status=label("Ses seçin",18);status.setTextColor(-1);status.setBackground(box(ink,ink));
        status.setPadding(dp(16),dp(12),dp(12),dp(12));status.setAccessibilityLiveRegion(1);col.addView(status);
        for(int j=0;j<rateTenths.length;j+=2){
            LinearLayout row=new LinearLayout(this);col.addView(row);
            for(int k=0;k<2;k++){
                final int i=j+k;Button b=new Button(this);buttons[i]=b;b.setText(name(i));b.setTextSize(17);b.setAllCaps(false);
                b.setOnClickListener(v->play(i));b.setSoundEffectsEnabled(false);
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(58),1);
                p.setMargins(k*dp(5),dp(10),(1-k)*dp(5),0);row.addView(b,p);style(i,false);
            }
        }
        TextView note=label("Düşük sesle deneyin. Kedi uzaklaşırsa sesi durdurun.",14);
        note.setPadding(0,dp(18),0,0);col.addView(note);
    }
    void style(int i,boolean on){
        buttons[i].setBackground(box(on?green:-1,on?green:0xffc4d9d0));buttons[i].setTextColor(on?-1:ink);buttons[i].setSelected(on);
    }
    void stopTone(){
        if(player!=null){player.release();player=null;}
        if(active>=0){style(active,false);active=-1;}
        status.setText("Ses seçin");
    }
    void play(int i){
        boolean same=active==i;stopTone();if(same)return;
        try{
            int id=getResources().getIdentifier("pulse"+rateTenths[i],"raw",getPackageName());
            player=MediaPlayer.create(this,id);
            if(player==null)throw new IllegalStateException();
            AudioManager audio=(AudioManager)getSystemService(AUDIO_SERVICE);
            for(AudioDeviceInfo out:audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS)){
                if(out.getType()==AudioDeviceInfo.TYPE_BUILTIN_SPEAKER){player.setPreferredDevice(out);break;}
            }
            player.setOnCompletionListener(p->{if(p==player)stopTone();});
            player.setOnErrorListener((p,a,b)->{if(p==player){stopTone();status.setText("Ses çalınamadı");}return true;});
            player.start();active=i;style(i,true);status.setText(name(i)+" çalıyor");
        }catch(RuntimeException error){stopTone();status.setText("Ses çalınamadı");}
    }
    protected void onPause(){stopTone();super.onPause();}
}
