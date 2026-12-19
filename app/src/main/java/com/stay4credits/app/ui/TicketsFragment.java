package com.stay4credits.app.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.stay4credits.app.R;
import com.stay4credits.app.data.WatchlistStorage;
import com.stay4credits.app.model.TicketEntry;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * 1-to-1 Figma Tickets screen using built-in Android Camera via implicit
 * MediaStore.ACTION_IMAGE_CAPTURE with runtime CAMERA permission and
 * startActivityForResult() / onActivityResult().
 */
@SuppressWarnings("deprecation")
public class TicketsFragment extends Fragment {
    private static final int REQUEST_CAMERA_PERMISSION = 301;
    private static final int REQUEST_IMAGE_CAPTURE = 302;

    private WatchlistStorage storage;
    private EditText etTicketMovieTitle;
    private ImageView ivTicketPreview;
    private MaterialButton btnAddTicketPhoto;
    private TextView tvTicketValidationError;
    private LinearLayout ticketsListContainer;

    private String pendingPhotoBase64 = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tickets, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        storage = new WatchlistStorage(requireContext());

        etTicketMovieTitle = view.findViewById(R.id.etTicketMovieTitle);
        ivTicketPreview = view.findViewById(R.id.ivTicketPreview);
        btnAddTicketPhoto = view.findViewById(R.id.btnAddTicketPhoto);
        tvTicketValidationError = view.findViewById(R.id.tvTicketValidationError);
        MaterialButton btnSaveTicket = view.findViewById(R.id.btnSaveTicket);
        ticketsListContainer = view.findViewById(R.id.ticketsListContainer);

        btnAddTicketPhoto.setOnClickListener(v -> {
            tvTicketValidationError.setVisibility(View.GONE);
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
            } else {
                launchCameraCapture();
            }
        });

        btnSaveTicket.setOnClickListener(v -> {
            String title = etTicketMovieTitle.getText() != null
                    ? etTicketMovieTitle.getText().toString().trim()
                    : "";
            if (title.isEmpty() || pendingPhotoBase64.isEmpty()) {
                tvTicketValidationError.setText("Add a movie title and a ticket photo.");
                tvTicketValidationError.setVisibility(View.VISIBLE);
                return;
            }
            tvTicketValidationError.setVisibility(View.GONE);
            String dateStr = new SimpleDateFormat("MMM d, yyyy", Locale.US).format(new Date());
            TicketEntry entry = new TicketEntry(
                    UUID.randomUUID().toString(),
                    title,
                    dateStr,
                    pendingPhotoBase64
            );
            storage.addTicket(entry);

            etTicketMovieTitle.setText("");
            pendingPhotoBase64 = "";
            ivTicketPreview.setImageDrawable(null);
            ivTicketPreview.setVisibility(View.GONE);
            btnAddTicketPhoto.setText("Add photo");
            renderTicketsList();
        });

        renderTicketsList();
    }

    private void launchCameraCapture() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "No camera app available.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchCameraCapture();
            } else {
                tvTicketValidationError.setText("Camera permission is needed to add a ticket photo.");
                tvTicketValidationError.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK) {
            Bitmap captured = null;
            if (data != null && data.getExtras() != null) {
                Object raw = data.getExtras().get("data");
                if (raw instanceof Bitmap) {
                    captured = (Bitmap) raw;
                }
            }
            if (captured != null) {
                pendingPhotoBase64 = WatchlistStorage.encodeBitmapToBase64(captured);
                ivTicketPreview.setImageBitmap(captured);
                ivTicketPreview.setVisibility(View.VISIBLE);
                btnAddTicketPhoto.setText("Replace photo");
                tvTicketValidationError.setVisibility(View.GONE);
            }
        }
    }

    private void renderTicketsList() {
        if (!isAdded()) return;
        ticketsListContainer.removeAllViews();
        List<TicketEntry> tickets = storage.getTickets();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (TicketEntry entry : tickets) {
            View card = inflater.inflate(R.layout.item_ticket_card, ticketsListContainer, false);
            ImageView ivPhoto = card.findViewById(R.id.ivSavedTicketImage);
            TextView tvTitle = card.findViewById(R.id.tvTicketTitle);
            TextView tvDate = card.findViewById(R.id.tvTicketDate);
            ImageButton btnDelete = card.findViewById(R.id.btnDeleteTicket);

            tvTitle.setText(entry.getMovieTitle());
            tvDate.setText(entry.getDateFormatted());

            Bitmap bmp = WatchlistStorage.decodeBase64ToBitmap(entry.getPhotoBase64());
            if (bmp != null) {
                ivPhoto.setImageBitmap(bmp);
            }

            btnDelete.setOnClickListener(v -> {
                storage.deleteTicket(entry.getId());
                renderTicketsList();
            });

            ticketsListContainer.addView(card);
        }
    }
}
