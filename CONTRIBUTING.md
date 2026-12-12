# Panduan Kontribusi

Terima kasih sudah ingin berkontribusi pada aplikasi ini.

## Melaporkan bug / mengusulkan fitur

Buka **Issue** baru dan sertakan:

- Versi Java dan sistem operasi
- Langkah untuk mereproduksi masalah
- Pesan error lengkap (stack trace) bila ada
- Screenshot bila menyangkut tampilan

## Mengirim perubahan (Pull Request)

1. Fork repository ini, lalu clone hasil fork.
2. Buat branch baru dari `main`:
   ```bash
   git checkout -b fitur/nama-perubahan
   ```
3. Pastikan project bisa di-build:
   ```bash
   mvn clean compile
   ```
4. Jaga agar perubahan tetap fokus pada satu topik, dan ikuti gaya kode yang
   sudah ada (penamaan Bahasa Indonesia untuk domain, komponen UI di `ui/theme`).
5. Commit dengan pesan yang jelas, lalu push dan buka Pull Request ke `main`.

## Aturan data & keamanan

- Jangan meng-commit kredensial database, file `.env`, atau data warga asli.
  Gunakan system property / environment variable (`DB_HOST`, `DB_USER`, dst.).
- Jangan menambahkan data contoh palsu yang tampil seolah-olah statistik nyata.

## Lisensi kontribusi

Dengan mengirim Pull Request, kamu setuju bahwa kontribusimu dilisensikan di
bawah **MIT License** yang sama dengan project ini.
