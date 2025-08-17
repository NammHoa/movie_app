package food;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.store5ae.R;

import java.util.ArrayList;
import java.util.List;

public class MyFoodUserAdapter extends RecyclerView.Adapter<MyViewFoodUserHolder> {
    private Context context;
    private List<DataFoodClass> dataListFood;
    //Xử lý constructor
    public MyFoodUserAdapter(Context context, List<DataFoodClass> dataListFood) {
        this.context = context;
        this.dataListFood = dataListFood;
    }
    @NonNull
    @Override
    //Khởi tạo viewHolder để khởi tạo để hiển thị từng danh mục trong dánh sách
    public MyViewFoodUserHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food_user,parent,false);
        return new MyViewFoodUserHolder(view);
    }
    //
    @Override
    public void onBindViewHolder(@NonNull MyViewFoodUserHolder holder, int position) {
        Glide.with(context).load(dataListFood.get(position).getDataFoodImage()).into(holder.recFoodImage);//Sử dụng thư viện glide để tải và hiển thị hình ảnh
        //Hiển thị tiêu đề và món ăn
        holder.recFoodTitle.setText(dataListFood.get(position).getDataFoodTitle());
        holder.recFoodPrice.setText(dataListFood.get(position).getGetDataFoodPrice());
        //Xử lý khi nhấn vào cardView
        holder.recCardFoodUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, DetailFoodUser.class);//Chuyển đến trang chi tiết đồ ăn thức uống
                intent.putExtra("Image", dataListFood.get(holder.getAdapterPosition()).getDataFoodImage());//Truyền dữ liệu hình ảnh
                intent.putExtra("Title", dataListFood.get(holder.getAdapterPosition()).getDataFoodTitle());//Tên
                intent.putExtra("Price", dataListFood.get(holder.getAdapterPosition()).getGetDataFoodPrice());//Giá
                intent.putExtra("Key", dataListFood.get(holder.getAdapterPosition()).getKey());//Khóa của sản phẩm đó
                context.startActivity(intent);
            }
        });
    }
    //Xử lý trả về số lượng trong danh sách
    @Override
    public int getItemCount() {
        return dataListFood.size();    }
    //Cập nhật danh sách hiển thị kết quả tìm kiếm
    public void searchDataListFood(ArrayList<DataFoodClass> searchListFood){
        dataListFood = searchListFood; //Thay thế
        notifyDataSetChanged();
    }
}
//Lữu trữ
class MyViewFoodUserHolder extends RecyclerView.ViewHolder{
    ImageView recFoodImage;//Hiển thị hình ảnh
    TextView recFoodTitle, recFoodPrice;//Hiển thị giá và tên
    CardView recCardFoodUser; //Tất cả mục và giúp sử lý sự kiện nhấn

    public MyViewFoodUserHolder(@NonNull View itemView) {
        super(itemView);
        //Ánh xạ itemview từ giao diện
        recFoodImage = itemView.findViewById(R.id.recFoodImage);
        recFoodTitle = itemView.findViewById(R.id.recFoodTitle);
        recFoodPrice = itemView.findViewById(R.id.recFoodPrice);
        recCardFoodUser = itemView.findViewById(R.id.recCardFoodUser);
    }
}