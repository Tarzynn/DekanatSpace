package model;

public record RingkasanPeminjaman(String idPeminjaman, String ruangan, String keperluan,
                                  String tanggal, String jam, String status,
                                  boolean bisaDibatalkan) {}
