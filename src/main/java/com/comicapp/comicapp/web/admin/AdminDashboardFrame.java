package com.comicapp.comicapp.web.admin;

import org.springframework.context.annotation.Lazy;
import jakarta.annotation.PostConstruct;
import com.comicapp.comicapp.model.Comic;
import com.comicapp.comicapp.model.Purchase;
import com.comicapp.comicapp.model.User;
import com.comicapp.comicapp.reports.PurchaseReportPdf;
import com.comicapp.comicapp.service.ComicService;
import com.comicapp.comicapp.service.PurchaseService;
import com.comicapp.comicapp.web.auth.LoginForm;
import com.comicapp.comicapp.util.ImageUtil;
import com.comicapp.comicapp.util.SessionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;

@Component
@Lazy // <--- Tambahkan anotasi ini agar tidak dimuat terlalu dini
public class AdminDashboardFrame extends JFrame {

    @Autowired
    private ComicService comicService;
    @Autowired
    private PurchaseService purchaseService;
    @Autowired
    private LoginForm loginForm;

    private JTable tableComic;
    private DefaultTableModel modelComic;

    public AdminDashboardFrame() {
        setTitle("Dashboard Admin - Penjualan Komik Digital");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    @PostConstruct
    private void initialize() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        User user = SessionManager.getLoggedInUser();
        JLabel lblWelcome = new JLabel("  Admin Panel: " + (user != null ? user.getUsername() : "Admin"));
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(lblWelcome, BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        topPanel.add(btnLogout, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Center Panel: Comic Table
        modelComic = new DefaultTableModel(new String[]{"ID", "Gambar", "Judul", "Genre", "Penulis/Ilustrator", "Harga", "Stock", "Sinopsis"}, 0) {
            // Kolom Gambar berisi ImageIcon agar JTable memakai renderer gambar, bukan teks.
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 1 ? ImageIcon.class : Object.class;
            }
        };
        tableComic = new JTable(modelComic);
        tableComic.setRowHeight(72);
        add(new JScrollPane(tableComic), BorderLayout.CENTER);

        // Bottom Panel: CRUD Buttons
        JPanel panelButtons = new JPanel();
        JButton btnAddComic = new JButton("Tambah Komik");
        JButton btnEditComic = new JButton("Ubah Komik");
        JButton btnDeleteComic = new JButton("Hapus Komik");
        JButton btnSales = new JButton("Data Penjualan");

        panelButtons.add(btnAddComic);
        panelButtons.add(btnEditComic);
        panelButtons.add(btnDeleteComic);
        panelButtons.add(btnSales);
        add(panelButtons, BorderLayout.SOUTH);

        loadComicData();

        // Event Listeners
        btnLogout.addActionListener(e -> {
            SessionManager.logout();
            this.dispose();
            loginForm.setVisible(true);
        });

        btnAddComic.addActionListener(e -> showComicForm(null));

        btnEditComic.addActionListener(e -> {
            int row = tableComic.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih komik yang ingin diubah!");
                return;
            }
            Long id = (Long) modelComic.getValueAt(row, 0);
            Comic comic = comicService.getComicById(id).orElse(null);
            if (comic != null) {
                showComicForm(comic);
            }
        });

        btnDeleteComic.addActionListener(e -> {
            int row = tableComic.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih komik yang ingin dihapus!");
                return;
            }
            Long id = (Long) modelComic.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus komik ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                comicService.deleteComic(id);
                JOptionPane.showMessageDialog(this, "Komik berhasil dihapus!");
                loadComicData();
            }
        });

        btnSales.addActionListener(e -> showSalesDialog());
    }

    public void loadComicData() {
        modelComic.setRowCount(0);
        List<Comic> comics = comicService.getAllComics();
        for (Comic c : comics) {
            modelComic.addRow(new Object[]{
                c.getId(),
                ImageUtil.toIcon(c.getCoverImage(), 56, 64),
                c.getTitle(), c.getGenre(), c.getAuthorOrIllustrator(),
                formatHarga(c.getPrice()), c.getStock(), c.getSynopsis()
            });
        }
    }

    private void showComicForm(Comic existingComic) {
        JDialog dialog = new JDialog(this, existingComic == null ? "Tambah Komik" : "Ubah Komik", true);
        dialog.setSize(540, 700);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(8, 8));

        JTextField txtTitle = new JTextField(existingComic != null ? existingComic.getTitle() : "");
        JTextField txtGenre = new JTextField(existingComic != null ? existingComic.getGenre() : "");
        JTextField txtAuthor = new JTextField(existingComic != null ? existingComic.getAuthorOrIllustrator() : "");
        JTextField txtPrice = new JTextField(existingComic != null ? String.valueOf(existingComic.getPrice()) : "");
        JTextField txtStock = new JTextField(existingComic != null ? String.valueOf(existingComic.getStock()) : "");
        JTextArea txtSynopsis = new JTextArea(existingComic != null ? existingComic.getSynopsis() : "");

        final String[] coverImage = { existingComic != null ? existingComic.getCoverImage() : null };
        JLabel lblCoverPreview = new JLabel("Belum ada gambar", SwingConstants.CENTER);
        lblCoverPreview.setPreferredSize(new Dimension(150, 190));
        lblCoverPreview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        refreshPreview(lblCoverPreview, coverImage[0]);
        JButton btnChooseCover = new JButton("Pilih Gambar...");
        JPanel coverPanel = new JPanel(new BorderLayout(4, 4));
        coverPanel.add(lblCoverPreview, BorderLayout.CENTER);
        coverPanel.add(btnChooseCover, BorderLayout.SOUTH);

        JPanel coverRow = new JPanel(new BorderLayout(8, 4));
        JLabel lblCover = new JLabel("Gambar Cover:");
        lblCover.setPreferredSize(new Dimension(130, 24));
        coverRow.add(lblCover, BorderLayout.WEST);
        coverRow.add(coverPanel, BorderLayout.CENTER);
        coverRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));
        formPanel.add(fieldRow("Judul:", txtTitle));
        formPanel.add(fieldRow("Genre:", txtGenre));
        formPanel.add(fieldRow("Penulis/Ilustrator:", txtAuthor));
        formPanel.add(coverRow);
        formPanel.add(fieldRow("Harga (Rp):", txtPrice));
        formPanel.add(fieldRow("Stok:", txtStock));

        JLabel lblSynopsis = new JLabel("Sinopsis:");
        lblSynopsis.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        formPanel.add(lblSynopsis);
        JScrollPane synopsisScroll = new JScrollPane(txtSynopsis);
        synopsisScroll.setPreferredSize(new Dimension(0, 80));
        synopsisScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        synopsisScroll.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        formPanel.add(synopsisScroll);
        dialog.add(formPanel, BorderLayout.CENTER);

        JButton btnSave = new JButton("Simpan");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnSave);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        btnChooseCover.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Pilih Gambar Cover");
            chooser.setFileFilter(new FileNameExtensionFilter(
                    "Gambar (JPG, JPEG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
            if (chooser.showOpenDialog(dialog) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            File file = chooser.getSelectedFile();
            if (file.length() > 5L * 1024 * 1024) {
                JOptionPane.showMessageDialog(dialog, "Ukuran gambar maksimal 5 MB!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                coverImage[0] = ImageUtil.readAsDataUri(file);
                refreshPreview(lblCoverPreview, coverImage[0]);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnSave.addActionListener(e -> {
            Comic comic = existingComic != null ? existingComic : new Comic();

            double price;
            try {
                price = Double.parseDouble(txtPrice.getText().trim());
                if (price < 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Harga harus berupa angka dan tidak boleh negatif!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            comic.setTitle(txtTitle.getText().trim());
            comic.setGenre(txtGenre.getText().trim());
            comic.setAuthorOrIllustrator(txtAuthor.getText().trim());
            comic.setCoverImage(coverImage[0]);
            comic.setPrice(price);
            comic.setStock(Integer.parseInt(txtStock.getText().trim()));
            comic.setSynopsis(txtSynopsis.getText().trim());

            comicService.saveComic(comic);
            JOptionPane.showMessageDialog(dialog, "Data komik berhasil disimpan!");
            dialog.dispose();
            loadComicData();
        });

        dialog.setVisible(true);
    }

    private void showSalesDialog() {
        JDialog dialog = new JDialog(this, "Data Penjualan Komik", true);
        dialog.setSize(700, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        DefaultTableModel salesModel = new DefaultTableModel(new String[]{"ID", "Pembeli", "Judul Komik", "Harga", "Jumlah", "Tanggal Pembelian"}, 0);
        JTable salesTable = new JTable(salesModel);
        dialog.add(new JScrollPane(salesTable), BorderLayout.CENTER);

        List<Purchase> purchases = purchaseService.getAllPurchases();
        double total = 0;
        for (Purchase p : purchases) {
            salesModel.addRow(new Object[]{
                p.getId(),
                p.getUser().getUsername(),
                p.getComic().getTitle(),
                formatHarga(p.getPrice()),
                p.getQuantity(),
                p.getPurchasedAt().toString()
            });
            if (p.getPrice() != null) {
                total += p.getPrice();
            }
        }

        JLabel lblTotal = new JLabel("  Total Pendapatan: " + formatHarga(total) + "  (" + purchases.size() + " transaksi)");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 13));
        lblTotal.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));

        // Tombol print riwayat pembelian: membuat PDF dari template reports/template_purchase.jrxml
        JButton btnPrint = new JButton("Print (PDF)");
        JPanel panelPrint = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelPrint.add(btnPrint);

        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.add(lblTotal, BorderLayout.WEST);
        panelBawah.add(panelPrint, BorderLayout.EAST);
        dialog.add(panelBawah, BorderLayout.SOUTH);

        btnPrint.addActionListener(e -> PurchaseReportPdf.save(dialog, purchases));

        dialog.setVisible(true);
    }

    private static JPanel fieldRow(String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(8, 4));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(130, 24));
        row.add(lbl, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        return row;
    }

    private static void refreshPreview(JLabel label, String dataUri) {
        ImageIcon icon = ImageUtil.toIcon(dataUri, 150, 190);
        if (icon != null) {
            label.setText(null);
            label.setIcon(icon);
        } else {
            label.setIcon(null);
            label.setText("Belum ada gambar");
        }
    }

    private static String formatHarga(Double harga) {
        double nilai = harga != null ? harga : 0.0;
        return "Rp " + String.format("%,.0f", nilai);
    }
}
