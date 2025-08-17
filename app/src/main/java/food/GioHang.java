package food;

public class GioHang {
    private String tenGH;
    private String giaGH;
    private String hinhGH;
    private int slGH;
    public GioHang(String tenGH, String giaGH, String hinhGH, int slGH) {
        this.tenGH = tenGH;
        this.giaGH = giaGH;
        this.hinhGH = hinhGH;
        this.slGH = slGH;
    }
    public String getTenGH() {
        return tenGH;
    }

    public void setTenGH(String tenGH) {
        this.tenGH = tenGH;
    }

    public String getGiaGH() {
        return giaGH;
    }

    public void setGiaGH(String giaGH) {
        this.giaGH = giaGH;
    }

    public String getHinhGH() {
        return hinhGH;
    }

    public void setHinhGH(String hinhGH) {
        this.hinhGH = hinhGH;
    }

    public int getSlGH() {
        return slGH;
    }

    public void setSlGH(int slGH) {
        this.slGH = slGH;
    }

    public GioHang() {
    }
}
