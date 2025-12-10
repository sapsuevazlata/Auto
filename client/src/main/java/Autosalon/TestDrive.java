package Autosalon;

import java.io.Serializable;

public class TestDrive implements Serializable {
    private int id;
    private String marka;
    private String model;
    private String god_vypuska;
    private String phoneNumber;
    private String day;
    private String status;
    private String time;
    private String pay;

    private int paidCount;
    private int unpaidCount;



    // геттеры и сеттеры
    public int getPaidCount() {
        return paidCount;
    }

    public void setPaidCount(int paidCount) {
        this.paidCount = paidCount;
    }

    public int getUnpaidCount() {
        return unpaidCount;
    }

    public void setUnpaidCount(int unpaidCount) {
        this.unpaidCount = unpaidCount;
    }

    public static final String STATUS_PENDING = "ожидание";
    public static final String STATUS_CONFIRMED = "подтверждено";
    public static final String STATUS_CANCELED = "отменено";
    public static final String STATUS_COMPLETED = "завершено";


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMarka() { return marka; }
    public void setMarka(String marka) { this.marka = marka; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getGod_vypuska() { return god_vypuska; }
    public void setGod_vypuska(String god_vypuska) { this.god_vypuska = god_vypuska; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getPay() { return pay; }
    public void setPay(String pay) { this.pay = pay; }


    @Override
    public String toString() {
        return String.format("%s %s (%s) - %s, тел.: %s, статус: %s, , время: %s, оплата: %s",
                marka, model, god_vypuska, day, phoneNumber, status, time, pay);
    }
}
