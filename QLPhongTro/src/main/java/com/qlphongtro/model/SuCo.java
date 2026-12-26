package com.qlphongtro.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public class SuCo {
    private String MSC;
    private String MP;
    private String MN;
    private String TD;
    private String MT;
    private LocalDateTime NB;
    private LocalDateTime NX;
    private BigDecimal CP;
    private String TT;
    public String getMSC() { return MSC; }
    public void setMSC(String MSC) { this.MSC = MSC; }
    public String getMP() { return MP; }
    public void setMP(String MP) { this.MP = MP; }
    public String getMN() { return MN; }
    public void setMN(String MN) { this.MN = MN; }
    public String getTD() { return TD; }
    public void setTD(String TD) { this.TD = TD; }
    public String getMT() { return MT; }
    public void setMT(String MT) { this.MT = MT; }
    public LocalDateTime getNB() { return NB; }
    public void setNB(LocalDateTime NB) { this.NB = NB; }
    public LocalDateTime getNX() { return NX; }
    public void setNX(LocalDateTime NX) { this.NX = NX; }
    public BigDecimal getCP() { return CP; }
    public void setCP(BigDecimal CP) { this.CP = CP; }
    public String getTT() { return TT; }
    public void setTT(String TT) { this.TT = TT; }
}