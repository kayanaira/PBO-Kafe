public class Kafe {
    private String nama;
    private String area;
    private String wifi;
    private String colokan;
    private int hargaKopi;

    public Kafe(String nama, String area, String wifi, String colokan, int hargaKopi) {
        this.nama = nama;
        this.area = area;
        this.wifi = wifi;
        this.colokan = colokan;
        this.hargaKopi = hargaKopi;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getWifi() {
        return wifi;
    }

    public void setWifi(String wifi) {
        this.wifi = wifi;
    }

    public String getColokan() {
        return colokan;
    }

    public void setColokan(String colokan) {
        this.colokan = colokan;
    }

    public int getHargaKopi() {
        return hargaKopi;
    }

    public void setHargaKopi(int hargaKopi) {
        this.hargaKopi = hargaKopi;
    }

    public String toCSV() {
        return nama + "," + area + "," + wifi + "," + colokan + "," + hargaKopi;
    }
}
