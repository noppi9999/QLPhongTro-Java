package com.qlphongtro.model;
import java.time.LocalDateTime;
public class ThietBi {
    private String MaTB;
    private String MP;
    private String TTP;
    private int SL;
    private String TT;
    private LocalDateTime NN;
    private String GC;
    
    
    public String getMaTB() { return MaTB; }
    public void setMaTB(String MaTB) { this.MaTB = MaTB; }

    public String getMP() { return MP; }
    public void setMP(String MP) { this.MP = MP; }

    public String getTTP() { return TTP; }
    public void setTTP(String TTP) { this.TTP = TTP; }

    public int getSL() { return SL; }
    public void setSL(int SL) { this.SL = SL; }

    public String getTT() { return TT; }
    public void setTT(String TT) { this.TT = TT; }

    public LocalDateTime getNN() { return NN; }
    public void setNN(LocalDateTime NN) { this.NN = NN; }

    public String getGC() { return GC; }
    public void setGC(String GC) { this.GC = GC; }
}
