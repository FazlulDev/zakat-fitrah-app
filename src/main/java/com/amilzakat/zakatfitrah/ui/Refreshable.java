package com.amilzakat.zakatfitrah.ui;

import java.sql.SQLException;

/**
 * Panel yang perlu memuat ulang data dari database saat ditampilkan.
 */
public interface Refreshable {

    void refreshData() throws SQLException;
}
