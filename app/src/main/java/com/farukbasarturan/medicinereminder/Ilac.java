package com.farukbasarturan.medicinereminder;

public class Ilac {
    private int id;
    private String ad;
    private String dozaj;
    private String saat;
    private int stok;
    private int ilkStok;

    public Ilac(int id, String ad, String dozaj, String saat, int stok, int ilkStok) {
        this.id = id;
        this.ad = ad;
        this.dozaj = dozaj;
        this.saat = saat;
        this.stok = stok;
        this.ilkStok = ilkStok;
    }

    public int getId() { return id; }
    public String getAd() { return ad; }
    public String getSaat() { return saat; }
    public int getStok() { return stok; }
    public int getIlkStok() { return ilkStok; }
}