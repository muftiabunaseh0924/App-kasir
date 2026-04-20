/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package config;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SchedulerBackup {
    public static void startBackupScheduler() {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

        scheduler.scheduleAtFixedRate(() -> {
            String filePath = "C:/backup/kasir_" + System.currentTimeMillis() + ".sql";
            BackupDatabase.backup(filePath);
        }, 0, 1, TimeUnit.DAYS); // backup setiap 1 hari
    }
}

