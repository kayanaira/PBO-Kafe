import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class KatalogKafeApp extends JFrame implements ActionListener {
    private ArrayList<Kafe> daftarKafe = new ArrayList<>();
    private JTextField txtNama, txtArea, txtHarga;
    private JComboBox<String> cbWifi, cbColokan;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnTambah, btnUpdate, btnHapus, btnSimpanCSV;

    private String namaFile = "katalog_kafe.csv";

    public KatalogKafeApp() {
        setTitle("Katalog Kafe & Tempat Nugas");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridLayout(5, 2, 8, 8));
        panelForm.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));

        panelForm.add(new JLabel("Nama Kafe:"));
        txtNama = new JTextField();
        panelForm.add(txtNama);

        panelForm.add(new JLabel("Area / Lokasi:"));
        txtArea = new JTextField();
        panelForm.add(txtArea);

        panelForm.add(new JLabel("Kecepatan Wi-Fi:"));
        cbWifi = new JComboBox<>(new String[]{"Kencang", "Sedang", "Lambat"});
        panelForm.add(cbWifi);

        panelForm.add(new JLabel("Colokan Listrik:"));
        cbColokan = new JComboBox<>(new String[]{"Banyak", "Sedikit"});
        panelForm.add(cbColokan);

        panelForm.add(new JLabel("Harga Kopi Termurah (Rp):"));
        txtHarga = new JTextField();
        panelForm.add(txtHarga);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnTambah = new JButton("Tambah");
        btnUpdate = new JButton("Update");
        btnHapus = new JButton("Hapus");
        btnSimpanCSV = new JButton("Simpan ke CSV");

        btnTambah.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnHapus.addActionListener(this);
        btnSimpanCSV.addActionListener(this);

        panelTombol.add(btnTambah);
        panelTombol.add(btnUpdate);
        panelTombol.add(btnHapus);
        panelTombol.add(btnSimpanCSV);

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);
        add(panelAtas, BorderLayout.NORTH);

        String[] kolom = {"Nama Kafe", "Area / Lokasi", "Wi-Fi", "Colokan", "Harga Kopi (Rp)"};
        tableModel = new DefaultTableModel(kolom, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int baris = table.getSelectedRow();
                if (baris >= 0) {
                    txtNama.setText(tableModel.getValueAt(baris, 0).toString());
                    txtArea.setText(tableModel.getValueAt(baris, 1).toString());
                    cbWifi.setSelectedItem(tableModel.getValueAt(baris, 2).toString());
                    cbColokan.setSelectedItem(tableModel.getValueAt(baris, 3).toString());
                    txtHarga.setText(tableModel.getValueAt(baris, 4).toString());
                }
            }
        });

        loadDataAwal();
    }

    private void loadDataAwal() {
        File file = new File(namaFile);
        if (file.exists()) {
            try {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                String line = reader.readLine();
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] data = line.split(",");
                    if (data.length == 5) {
                        String nama = data[0].trim();
                        String area = data[1].trim();
                        String wifi = data[2].trim();
                        String colokan = data[3].trim();
                        int harga = Integer.parseInt(data[4].trim());
                        daftarKafe.add(new Kafe(nama, area, wifi, colokan, harga));
                    }
                }
                reader.close();
            } catch (IOException | NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Gagal memuat file CSV: " + e.getMessage());
            }
        } else {
            daftarKafe.add(new Kafe("Cold n Brew", "Solo Balapan", "Kencang", "Banyak", 18000));
            daftarKafe.add(new Kafe("Bento", "Jebres", "Sedang", "Banyak", 15000));
            daftarKafe.add(new Kafe("Hiatus", "Jebres", "Sedang", "Banyak", 3000));
        }
        tampilkanKeTabel();
    }

    private void tampilkanKeTabel() {
        tableModel.setRowCount(0);
        for (Kafe k : daftarKafe) {
            Object[] row = {
                k.getNama(),
                k.getArea(),
                k.getWifi(),
                k.getColokan(),
                k.getHargaKopi()
            };
            tableModel.addRow(row);
        }
    }

    private void bersihkanForm() {
        txtNama.setText("");
        txtArea.setText("");
        txtHarga.setText("");
        cbWifi.setSelectedIndex(0);
        cbColokan.setSelectedIndex(0);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnTambah) {
            tambahData();
        } else if (e.getSource() == btnUpdate) {
            updateData();
        } else if (e.getSource() == btnHapus) {
            hapusData();
        } else if (e.getSource() == btnSimpanCSV) {
            simpanKeCSV();
        }
    }

    private void tambahData() {
        String nama = txtNama.getText().trim().replace(",", " ");
        String area = txtArea.getText().trim().replace(",", " ");
        String hargaText = txtHarga.getText().trim();

        if (nama.isEmpty() || area.isEmpty() || hargaText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi");
            return;
        }

        nama = nama.substring(0, 1).toUpperCase() + nama.substring(1);

        try {
            int harga = Integer.parseInt(hargaText);
            if (harga < 0) {
                JOptionPane.showMessageDialog(this, "Harga tidak boleh negatif");
                return;
            }

            String wifi = cbWifi.getSelectedItem().toString();
            String colokan = cbColokan.getSelectedItem().toString();

            daftarKafe.add(new Kafe(nama, area, wifi, colokan, harga));
            tampilkanKeTabel();
            bersihkanForm();
            JOptionPane.showMessageDialog(this, "Data berhasil ditambahkan");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga kopi harus berupa angka");
        }
    }

    private void updateData() {
        int baris = table.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel yang ingin diubah");
            return;
        }

        String nama = txtNama.getText().trim().replace(",", " ");
        String area = txtArea.getText().trim().replace(",", " ");
        String hargaText = txtHarga.getText().trim();

        if (nama.isEmpty() || area.isEmpty() || hargaText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi");
            return;
        }

        nama = nama.substring(0, 1).toUpperCase() + nama.substring(1);

        try {
            int harga = Integer.parseInt(hargaText);
            if (harga < 0) {
                JOptionPane.showMessageDialog(this, "Harga tidak boleh negatif");
                return;
            }

            String wifi = cbWifi.getSelectedItem().toString();
            String colokan = cbColokan.getSelectedItem().toString();

            Kafe k = daftarKafe.get(baris);
            k.setNama(nama);
            k.setArea(area);
            k.setWifi(wifi);
            k.setColokan(colokan);
            k.setHargaKopi(harga);

            tampilkanKeTabel();
            bersihkanForm();
            JOptionPane.showMessageDialog(this, "Data berhasil diupdate");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga kopi harus berupa angka");
        }
    }

    private void hapusData() {
        int baris = table.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel yang ingin dihapus");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this, "Yakin hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            daftarKafe.remove(baris);
            tampilkanKeTabel();
            bersihkanForm();
        }
    }

    private void simpanKeCSV() {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(namaFile));
            writer.write("Nama Kafe,Area,Wi-Fi,Colokan,Harga Kopi");
            writer.newLine();
            for (Kafe k : daftarKafe) {
                writer.write(k.toCSV());
                writer.newLine();
            }
            writer.close();
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan ke " + namaFile);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan CSV: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new KatalogKafeApp().setVisible(true);
    }
}
