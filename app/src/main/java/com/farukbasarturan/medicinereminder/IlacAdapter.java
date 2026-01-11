package com.farukbasarturan.medicinereminder;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class IlacAdapter extends RecyclerView.Adapter<IlacAdapter.ViewHolder> {
    private List<Ilac> ilacListesi;
    private MainActivity mainActivity;

    public IlacAdapter(List<Ilac> ilacListesi, MainActivity mainActivity) {
        this.ilacListesi = ilacListesi;
        this.mainActivity = mainActivity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ilac, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Ilac ilac = ilacListesi.get(position);
        holder.txtAd.setText(ilac.getAd());
        holder.txtSaat.setText(ilac.getSaat());
        holder.txtStok.setText("Kalan: " + ilac.getStok() + " / " + ilac.getIlkStok());

        if (ilac.getIlkStok() > 0) {
            holder.stokBar.setProgress((ilac.getStok() * 100) / ilac.getIlkStok());
        }

        // TIKLANDIĞINDA DÜZENLEME MODUNA GEÇ
        holder.itemView.setOnClickListener(v -> {
            mainActivity.ilacDuzenleHazirla(ilac);
        });

        holder.btnIctim.setOnClickListener(v -> {
            if (ilac.getStok() > 0) {
                new DatabaseHelper(mainActivity).stokDusur(ilac.getId());
                mainActivity.listeyiYenile();
                Toast.makeText(mainActivity, "Şifa olsun!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(mainActivity, "Stok bitti!", Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnSil.setOnClickListener(v -> {
            new DatabaseHelper(mainActivity).ilacSil(ilac.getId());
            mainActivity.listeyiYenile();
        });
    }

    @Override
    public int getItemCount() { return ilacListesi.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtAd, txtSaat, txtStok;
        ImageButton btnSil;
        Button btnIctim;
        ProgressBar stokBar;

        public ViewHolder(@NonNull View v) {
            super(v);
            txtAd = v.findViewById(R.id.txtListeAd);
            txtSaat = v.findViewById(R.id.txtListeSaat);
            txtStok = v.findViewById(R.id.txtListeStok);
            btnSil = v.findViewById(R.id.btnSil);
            btnIctim = v.findViewById(R.id.btnIctim);
            stokBar = v.findViewById(R.id.stokProgressBar);
        }
    }
}