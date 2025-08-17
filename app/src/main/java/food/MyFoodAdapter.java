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
    import com.example.store5ae.DataClass;
    import com.example.store5ae.R;

    import java.util.ArrayList;
    import java.util.List;

    public class MyFoodAdapter extends RecyclerView.Adapter<MyViewFoodHolder> {
        private Context context;
        private List<DataFoodClass> dataListFood;
        //Xử lý constructor
        public MyFoodAdapter(Context context, List<DataFoodClass> dataListFood) {
            this.context = context;
            this.dataListFood = dataListFood;
        }
        @NonNull
        @Override
        //Khởi tạo viewHolder để khởi tạo để hiển thị từng danh mục trong dánh sách
        public MyViewFoodHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food, parent, false);
            return new MyViewFoodHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MyViewFoodHolder holder, int position) {
            //Hiển thị tiêu đề và món ăn
            Glide.with(context).load(dataListFood.get(position).getDataFoodImage()).into(holder.recFoodImage);//Sử dụng thư viện glide để tải và hiển thị hình ảnh
            holder.recFoodTitle.setText(dataListFood.get(position).getDataFoodTitle());
            holder.recFoodPrice.setText(dataListFood.get(position).getGetDataFoodPrice());
            //Xử lý khi nhấn vào cardView
            holder.recCardFood.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, DetailFood.class);//Chuyển đến trang chi tiết đồ ăn thức uống của admin
                    intent.putExtra("Image", dataListFood.get(holder.getAdapterPosition()).getDataFoodImage());//Truyền dữ liệu hình ảnh
                    intent.putExtra("Title", dataListFood.get(holder.getAdapterPosition()).getDataFoodTitle());//Truyền tên
                    intent.putExtra("Price", dataListFood.get(holder.getAdapterPosition()).getGetDataFoodPrice());//Giá
                    intent.putExtra("Key", dataListFood.get(holder.getAdapterPosition()).getKey());//Khóa của sản phẩm đó
                    context.startActivity(intent);
                }
            });

        }
        @Override
        //Xử lý trả về số lượng trong danh sách
        public int getItemCount() {
            return dataListFood.size();
        }
        //Cập nhật danh sách hiển thị kết quả tìm keieems
     public void searchDataListFood(ArrayList<DataFoodClass> searchListFood){
    dataListFood = searchListFood;
    notifyDataSetChanged();
    }
    }
    //Lưu trữ
    class MyViewFoodHolder extends RecyclerView.ViewHolder {
        ImageView recFoodImage;
        TextView recFoodTitle, recFoodPrice;
        CardView recCardFood; //Tất cả mục và giúp sử lý sự kiện nhấn

        public MyViewFoodHolder(@NonNull View itemView) {
            super(itemView);
            //Xử lý ánh xạ itemview từ giao diện
            recFoodImage = itemView.findViewById(R.id.recFoodImage);
            recFoodTitle = itemView.findViewById(R.id.recFoodTitle);
            recFoodPrice = itemView.findViewById(R.id.recFoodPrice);
            recCardFood = itemView.findViewById(R.id.recCardFood);
        }
    }
