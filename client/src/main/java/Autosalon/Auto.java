package Autosalon;

import java.io.Serializable;

public class Auto implements Serializable {
    private int id_auto;
    private String lastmodel;
    private String marka;
    private String model;
    private String god_vypuska;
    private String cvet;
    private String tip_topliva;
    private String cena;
    private String status;



    // Геттеры и сеттеры
    public int getId_auto() {
        return id_auto;
    }

    public void setId_auto(int id_auto) {
        this.id_auto = id_auto;
    }

    public String getMarka() {
        return marka;
    }

    public void setMarka(String marka) {
        this.marka = marka;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getGod_vypuska() {
        return god_vypuska;
    }

    public void setGod_vypuska(String god_vypuska) {
        this.god_vypuska = god_vypuska;
    }

    public String getCvet() {
        return cvet;
    }

    public void setCvet(String cvet) {
        this.cvet = cvet;
    }

    public String getTip_topliva() {
        return tip_topliva;
    }

    public void setTip_topliva(String tip_topliva) {
        this.tip_topliva = tip_topliva;
    }

    public String getCena() {
        return cena;
    }

    public void setCena(String cena) {
        this.cena = cena;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLastModel() {
        return lastmodel;
    }

    public void setLastModel(String lastmodel) {
        this.lastmodel = lastmodel;
    }


    @Override
    public String toString() {
        return "Auto{" +
                "id_auto=" + id_auto +
                ", lastmodel='" + lastmodel + '\'' +
                ", marka='" + marka + '\'' +
                ", model='" + model + '\'' +
                ", god_vypuska=" + god_vypuska +
                ", cvet='" + cvet + '\'' +
                ", tip_topliva='" + tip_topliva + '\'' +
                ", cena=" + cena +
                ", status='" + status +
                '}';
    }
}