package system.utils;

import system.entity.ReserveRecord;
import system.entity.ReserveStatus;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 预约记录文件操作工具类
 * 职责：仅做文件读写，不涉及业务逻辑
 */
public class ReserveFileUtil {
    private static final String PATH = "reserve.txt";

    public static List<ReserveRecord> loadReserves() {
        List<ReserveRecord> list = new ArrayList<>();
        File f = new File(PATH);
        if (!f.exists()) return list;

        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 7) {
                    list.add(new ReserveRecord(d[0], d[1], d[2],
                            LocalDateTime.parse(d[3]), LocalDateTime.parse(d[4]), LocalDateTime.parse(d[5]),
                            ReserveStatus.valueOf(d[6]), d.length == 8 ? d[7] : ""));
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return list;
    }

    public static void saveReserves(List<ReserveRecord> list) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(PATH, false))) {
            for (ReserveRecord r : list) {
                w.write(r.getRecordId() + "," + r.getResourceId() + "," + r.getApplicantUsername() + ","
                        + r.getApplyTime() + "," + r.getReserveStartTime() + "," + r.getReserveEndTime() + ","
                        + r.getStatus().name() + "," + (r.getRemark() == null ? "" : r.getRemark()) + "\n");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}