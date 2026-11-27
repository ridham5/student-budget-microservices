package business;

import messaging.TipPublisher;
import persistence.ReportTips_CRUD;
import helper.ReportTip;
import java.util.List;

public class ReportTipsBusiness {
    public static boolean addReport(String email, String reportText, String tip) {
        boolean saved = ReportTips_CRUD.insertReport(email, reportText, tip);
        if (saved && tip != null && !tip.trim().isEmpty()) {
            TipPublisher.publish(email, tip); // asynchronous: Budget picks it up from the channel
        }
        return saved;
    }

    public static List<ReportTip> getReports(String email) {
        return ReportTips_CRUD.fetchReports(email);
    }
}
