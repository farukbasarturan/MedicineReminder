package com.farukbasarturan.medicinereminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    EditText editIlacAd, editSaat, editStok;
    Button btnKaydet;
    TextView txtToplamSayac, txtYuzde, txtBosDurum;
    ProgressBar mainProgressBar;
    RecyclerView recyclerView;
    DatabaseHelper db;
    int sH = -1, sM = -1;
    int seciliIlacId = -1; // Düzenleme için gerekli

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        editIlacAd = findViewById(R.id.editIlacAd);
        editSaat = findViewById(R.id.editSaat);
        editStok = findViewById(R.id.editStok);
        btnKaydet = findViewById(R.id.btnKaydet);
        txtToplamSayac = findViewById(R.id.txtToplamSayac);
        txtYuzde = findViewById(R.id.txtYuzde);
        txtBosDurum = findViewById(R.id.txtBosDurum);
        mainProgressBar = findViewById(R.id.mainProgressBar);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        editSaat.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this, (view, h, m) -> {
                editSaat.setText(String.format("%02d:%02d", h, m));
                sH = h; sM = m;
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        });

        btnKaydet.setOnClickListener(v -> {
            String ad = editIlacAd.getText().toString().trim();
            String st = editStok.getText().toString().trim();

            if (!ad.isEmpty() && !st.isEmpty() && sH != -1) {
                if (seciliIlacId == -1) {
                    db.ilacEkle(ad, "1 Doz", editSaat.getText().toString(), Integer.parseInt(st));
                    Toast.makeText(this, "Yeni İlaç Eklendi!", Toast.LENGTH_SHORT).show();
                } else {
                    db.ilacGuncelle(seciliIlacId, ad, editSaat.getText().toString(), Integer.parseInt(st));
                    Toast.makeText(this, "İlaç Güncellendi!", Toast.LENGTH_SHORT).show();
                    seciliIlacId = -1;
                    btnKaydet.setText("HATIRLATICIYI KAYDET");
                    btnKaydet.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#BB86FC")));
                }

                alarmKur(ad, sH, sM);
                listeyiYenile();
                editIlacAd.setText(""); editStok.setText(""); editSaat.setText("");
                sH = -1; sM = -1;
            } else {
                Toast.makeText(this, "Lütfen alanları doldurun!", Toast.LENGTH_SHORT).show();
            }
        });

        listeyiYenile();
    }

    public void ilacDuzenleHazirla(Ilac ilac) {
        seciliIlacId = ilac.getId();
        editIlacAd.setText(ilac.getAd());
        editSaat.setText(ilac.getSaat());
        editStok.setText(String.valueOf(ilac.getStok()));

        String[] parca = ilac.getSaat().split(":");
        sH = Integer.parseInt(parca[0]);
        sM = Integer.parseInt(parca[1]);

        btnKaydet.setText("GÜNCELLEMEYİ ONAYLA");
        btnKaydet.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#03DAC6")));
    }

    public void listeyiYenile() {
        List<Ilac> tazeListe = db.tumIlaclariGetir();
        recyclerView.setAdapter(new IlacAdapter(tazeListe, this));
        txtBosDurum.setVisibility(tazeListe.isEmpty() ? View.VISIBLE : View.GONE);
        txtToplamSayac.setText(tazeListe.size() + " İLAÇ");

        if (tazeListe.size() > 0) {
            int suan = 0, ilk = 0;
            for (Ilac i : tazeListe) { suan += i.getStok(); ilk += i.getIlkStok(); }
            if (ilk > 0) {
                int y = (suan * 100) / ilk;
                mainProgressBar.setProgress(y);
                txtYuzde.setText("%" + y);
            }
        } else {
            mainProgressBar.setProgress(0); txtYuzde.setText("%0");
        }
    }

    private void alarmKur(String ilacAdi, int saat, int dakika) {
        try {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            Intent intent = new Intent(this, AlarmReceiver.class);
            intent.putExtra("ilacAdi", ilacAdi);
            int id = (saat * 60) + dakika;
            PendingIntent pi = PendingIntent.getBroadcast(this, id, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, saat);
            cal.set(Calendar.MINUTE, dakika);
            cal.set(Calendar.SECOND, 0);
            if (cal.before(Calendar.getInstance())) cal.add(Calendar.DATE, 1);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}