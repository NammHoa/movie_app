package food;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.example.store5ae.R;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class GioHangAdapter extends BaseAdapter {
    private final Context context;
    private ArrayList<GioHang> arr_giohang;
    //Xử lý constructor
    public GioHangAdapter(Context context, ArrayList<GioHang> arr_giohang) {
        this.context = context;
        this.arr_giohang = arr_giohang != null ? arr_giohang : new ArrayList<>();
    }
    @Override
    //trả về số lượng tồn tại
    public int getCount() {
        return arr_giohang.size();
    }
    @Override
    public Object getItem(int position) {
        return arr_giohang.get(position);
    }
    @Override
    //Trả về làm id cho mỗi item
    public long getItemId(int position) {
        return position;
    }
    @Override
    //Tạo và hiển thị giao diện từng mục
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            //Ánh xạ convertView
            convertView = LayoutInflater.from(context).inflate(R.layout.item_giohang, parent, false);
            holder = new ViewHolder();
            //Phụ giúp lưu trữ các view
            holder.ivhinhGH = convertView.findViewById(R.id.ivHinhGioHang);
            holder.txttenGH = convertView.findViewById(R.id.txttenSPGH);
            holder.txtgiaSPGH = convertView.findViewById(R.id.txtgiaSPGH);
            holder.btntru = convertView.findViewById(R.id.btnTru);
            holder.btngiatri = convertView.findViewById(R.id.btngiatri);
            holder.btncong = convertView.findViewById(R.id.btnCong);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        GioHang gioHang = arr_giohang.get(position);
        holder.txttenGH.setText(gioHang.getTenGH());
        DecimalFormat decimalFormat = new DecimalFormat("###,###,###");
        // Chuyển đổi giá từ String sang long
        long giaLong = Long.parseLong(gioHang.getGiaGH().replace(".", ""));
        holder.txtgiaSPGH.setText(decimalFormat.format(giaLong) + " vnđ");
        holder.btngiatri.setText(String.valueOf(gioHang.getSlGH()));
        if (gioHang.getHinhGH() != null && !gioHang.getHinhGH().isEmpty()) {
            Glide.with(context)
                    .load(gioHang.getHinhGH()) //gioHang.getHinhSP() là đường dẫn hình ảnh của sản phẩm
                    .into(holder.ivhinhGH);
        } else {
            holder.ivhinhGH.setImageResource(R.drawable.img_1); //Đặt hình ảnh placeholder nếu không có hình
        }
        int sl = gioHang.getSlGH();
        if (sl >= 10) {
            //Tăng sản phẩm tối đa 10 sản phẩm thì ngừng
            holder.btncong.setVisibility(View.INVISIBLE);
            holder.btntru.setVisibility(View.VISIBLE);
        } else if (sl <= 1) {
            //Ấn nút giảm sản phẩm nếu bé hơn 1 thì dưng
            holder.btntru.setVisibility(View.INVISIBLE);
        } else {
            holder.btncong.setVisibility(View.VISIBLE);
            holder.btntru.setVisibility(View.VISIBLE);
        }
        holder.btncong.setTag(position);
        holder.btntru.setTag(position);
        holder.btncong.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int position = (int) v.getTag();
                GioHang gioHang = arr_giohang.get(position);
                int slmoi = gioHang.getSlGH() + 1;//Tăng số lượng sản phẩm
                gioHang.setSlGH(slmoi);
                notifyDataSetChanged();//cập nhật đữ liệu và làm mới giao diện
                GioHangActivity.TongTien();

                if (slmoi > 9) {
                    //Nếu sl hơn 10 thì báo lỗi và số lượng tôi dda la 10
                    holder.btncong.setVisibility(View.INVISIBLE);
                    holder.btntru.setVisibility(View.VISIBLE);
                    holder.btngiatri.setText(String.valueOf(slmoi));
                } else {
                    //Ngược lại thì cập nhật số lượng mới
                    holder.btncong.setVisibility(View.VISIBLE);
                    holder.btntru.setVisibility(View.VISIBLE);
                    holder.btngiatri.setText(String.valueOf(slmoi));
                }
            }
        });
        //Xử lý nút giảm sản phẩm
        holder.btntru.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int position = (int) v.getTag();
                GioHang gioHang = arr_giohang.get(position);
                int slmoi = gioHang.getSlGH() - 1;//Giảm số lượng xuống 1
                if (slmoi >= 1) {
                    gioHang.setSlGH(slmoi);
                    notifyDataSetChanged();
                    GioHangActivity.TongTien();
                    if(slmoi < 2){
                        //Nếu  sl giảm xuống 1 thì tiếp tục
                        holder.btntru.setVisibility(View.INVISIBLE);
                        holder.btncong.setVisibility(View.VISIBLE);
                        holder.btngiatri.setText(String.valueOf(slmoi));
                    }
                    else{
                        //Ngược lại
                        holder.btncong.setVisibility(View.VISIBLE);
                        holder.btntru.setVisibility(View.VISIBLE);
                        holder.btngiatri.setText(String.valueOf(slmoi));
                    }
                }
            }
        });
        return convertView;
    }
    static class ViewHolder {
        //Lưu trữ các view của từng mục trong danh sách
        ImageView ivhinhGH;
        TextView txttenGH;
        TextView txtgiaSPGH;
        Button btntru;
        Button btngiatri;
        Button btncong;
    }

    public void updateData(ArrayList<GioHang> newGioHangList) {
        this.arr_giohang = newGioHangList != null ? newGioHangList : new ArrayList<>();
        notifyDataSetChanged();//Cập nhật danh sách giỏ hàng và làm mới giao diện
    }
}