package com.example.dorkar.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.dorkar.R;
import com.example.dorkar.adapters.ServiceAdapter;
import com.example.dorkar.models.Service;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private RecyclerView featuredServicesRecyclerView;
    private ServiceAdapter serviceAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);
        
        // Initialize RecyclerView
        featuredServicesRecyclerView = root.findViewById(R.id.featured_services_recycler_view);
        featuredServicesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        // Setup adapter with dummy data
        List<Service> services = getDummyServices();
        serviceAdapter = new ServiceAdapter(services);
        featuredServicesRecyclerView.setAdapter(serviceAdapter);
        
        return root;
    }

    private List<Service> getDummyServices() {
        List<Service> services = new ArrayList<>();
        services.add(new Service("House Cleaning", "Professional house cleaning services", 50.0));
        services.add(new Service("Plumbing", "Expert plumbing repairs and installations", 75.0));
        services.add(new Service("Electrical", "Electrical repairs and installations", 65.0));
        return services;
    }
} 