package myRehab.RehabTrack.y2024v1;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class appointmentsAdapter extends RecyclerView.Adapter<appointmentsAdapter.MyViewHolder> {

    ArrayList<String> data1; // names
    ArrayList<String> data2; // bookingMethod
    ArrayList<String> data3; // emails
    ArrayList<String> data4; // passport
    ArrayList<String> data5; // ids
    int images[];
    Context context;
    Button btn;

    public appointmentsAdapter(Context ct, ArrayList<String> names, ArrayList<String> bookingMethod,
                               ArrayList<String> emails, ArrayList<String> date, ArrayList<String> ids, int img[]){
        context = ct;
        data1 = names;
        data2 = bookingMethod;
        data3 = emails;
        data4 = date;
        data5 = ids;
        images = img;
    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.appointments_layout_rows, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.name.setText(data1.get(position));
        holder.method.setText(data2.get(position));
        holder.email.setText(data3.get(position));
        holder.date.setText(data4.get(position));
        holder.id.setText(data5.get(position));

        if (data2.get(position).contains("Video Call Appointment")){
            holder.img.setImageResource(images[0]);
        }else {
            holder.img.setImageResource(images[1]);
        }
    }

    @Override
    public int getItemCount() {
        return data1.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView name;
        TextView email;
        TextView id;
        TextView method;
        TextView date;
        ImageView img;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.name);
            id = itemView.findViewById(R.id.ids);
            email = itemView.findViewById(R.id.email);
            method = itemView.findViewById(R.id.method);
            date = itemView.findViewById(R.id.date);
            img = itemView.findViewById(R.id.imageView);
//            btn = itemView.findViewById(R.id.button2);
        }
    }

    public void startConsultation(View view){

    }
}
