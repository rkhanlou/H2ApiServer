package com.mofidglass.h2apiserver;

import com.mofidglass.database.H2JDBCUtils;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.sql.*;
import java.util.*;

public class Main {

    public static class Sale {

        public String taxid, indatim, invoiceno, irtaxid, monthnumber, monthname, inp, ins, maliyear;
        public String nationalcode, customername, setm, sstid, sstt, mutitle;
        public Long prdis, dis, adis, vam, tsstam, am, fee;

        public Sale(ResultSet rs) throws SQLException {
            this.taxid = rs.getString("شماره مالیاتی");
            this.indatim = rs.getString("تاریخ صورتحساب");
            this.maliyear = rs.getString("maliyear");
            this.invoiceno = rs.getString("شماره صورتحساب");
            this.irtaxid = rs.getString("شماره مالیاتی صورتحساب مرجع");
            this.monthnumber = rs.getString("monthnumber");
            this.monthname = rs.getString("monthname");
            this.inp = rs.getString("الگوی صورتحساب");
            this.ins = rs.getString("موضوع صورتحساب");
            this.nationalcode = rs.getString("شناسه ملی خریدار");
            this.customername = rs.getString("مشتری");
            this.setm = rs.getString("نوع تسویه");
            this.sstid = rs.getString("شناسه کالا");
            this.sstt = rs.getString("عنوان کالا");
            this.am = rs.getLong("تعداد");
            this.fee = rs.getLong("مبلغ واحد");
            this.mutitle = rs.getString("واحد کالا");
            this.prdis = rs.getLong("مبلغ قبل از تخفیف");
            this.dis = rs.getLong("مبلغ تخفیف");
            this.adis = rs.getLong("مبلغ بعد از تخفیف");
            this.vam = rs.getLong("ارزش افزوده");
            this.tsstam = rs.getLong("مجموع");
        }
    }

    public static class SaleSummary {

        public String taxid, indatim, invoiceno, irtaxid, monthnumber, monthname, inp, ins, maliyear;
        public String nationalcode, customername;
        public Long tprdis, tdis, tadis, tvam, tbill;

        public SaleSummary(ResultSet rs) throws SQLException {
            this.taxid = rs.getString("taxid");
            this.indatim = rs.getString("indatim");
            this.maliyear = rs.getString("maliyear");
            this.invoiceno = rs.getString("inno");
            this.irtaxid = rs.getString("irtaxid");
            this.monthnumber = rs.getString("monthnumber");
            this.monthname = rs.getString("monthname");
            this.ins = rs.getString("ins");
            this.nationalcode = rs.getString("tinb");
            this.customername = rs.getString("title");
            this.tprdis = rs.getLong("tprdis");
            this.tdis = rs.getLong("tdis");
            this.tadis = rs.getLong("tadis");
            this.tvam = rs.getLong("tvam");
            this.tbill = rs.getLong("tbill");
        }
    }

    public static class Summary {

        public String title, nationalcode, monthnumber, monthname, percent_of_total_sale, ins, maliyear;
        public Long totalamount, totalvam, totalbill, mycount;

        public Summary(ResultSet rs) throws SQLException {
            this.title = rs.getString("title");
            this.percent_of_total_sale = rs.getString("percent_of_total_sale");
            this.monthname = rs.getString("monthname");
            this.monthnumber = rs.getString("monthnumber");
            this.ins = rs.getString("institle");
            this.mycount = rs.getLong("mycount");
            this.totalbill = rs.getLong("TOTAL_BILL");
            this.totalamount = rs.getLong("total_amount");
            this.nationalcode = rs.getString("nationalcode");
            this.totalvam = rs.getLong("TOTAL_VAM");
            this.maliyear = rs.getString("maliyear");

        }
    }

    public static class Sstid {

        public String monthnumber, monthname, percent_of_total_sale, ins, maliyear, sstid, sstt;
        public Long adis, mycount, am;

        public Sstid(ResultSet rs) throws SQLException {
            this.sstid = rs.getString("sstid");
            this.sstt = rs.getString("sstt");
            this.percent_of_total_sale = rs.getString("percent_of_total_sale");
            this.monthname = rs.getString("monthname");
            this.monthnumber = rs.getString("monthnumber");
            this.ins = rs.getString("ins");
            this.mycount = rs.getLong("mycount");
            this.adis = rs.getLong("adis");
            this.am = rs.getLong("am");
            this.maliyear = rs.getString("maliyear");

        }
    }

    private static void addFilter(List<String> filters, List<Object> params, String field, List<String> values) {
        if (values != null && !values.isEmpty()) {

            String placeholders = String.join(",", Collections.nCopies(values.size(), "?"));

            filters.add(field + " IN (" + placeholders + ")");
            params.addAll(values);
        }
    }

    private static void setParameters(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    public static void main(String[] args) {
        Javalin app = Javalin.create().start("0.0.0.0", 7000);

        app.get("/hello", ctx -> ctx.result("From javalin Hello!"));

        app.get("/Sales", (Context ctx) -> {
            List<Sale> Sales = new ArrayList<>();
            List<String> filters = new ArrayList<>();
            List<Object> params = new ArrayList<>();

            List<String> years = new ArrayList<>();
            years.addAll(ctx.queryParams("maliyear"));
            years.addAll(ctx.queryParams("MALIYEAR"));
            // گرفتن پارامترهای کوئری
            addFilter(filters, params, "tii.taxno", ctx.queryParams("taxno"));
            addFilter(filters, params, "tii.Taxid", ctx.queryParams("taxid"));
            addFilter(filters, params, "tii.maliyear", years);
            addFilter(filters, params, "tii.inno", ctx.queryParams("inno"));
            addFilter(filters, params, "tii.inp", ctx.queryParams("inp"));
            addFilter(filters, params, "tii.ins", ctx.queryParams("ins"));
            addFilter(filters, params, "tii.Indatim", ctx.queryParams("indatim")); // اگر تاریخ بخوای

            StringBuilder query = new StringBuilder()
                    .append("SELECT tii.taxno,tii.maliyear,")
                    .append("tii.Taxid AS \"شماره مالیاتی\", ")
                    .append("tii.Indatim AS \"تاریخ صورتحساب\", ")
                    .append("tii.inno AS \"شماره صورتحساب\", ")
                    .append("tii.irtaxid AS \"شماره مالیاتی صورتحساب مرجع\", ")
                    .append(" SUBSTRING(indatim, 6, 2) AS monthnumber,")
                    .append(" CASE SUBSTRING(indatim, 6, 2) WHEN '01' THEN 'فروردین'  WHEN '02' THEN 'اردیبهشت'  WHEN '03' THEN 'خرداد'  WHEN '04' THEN 'تیر' ")
                    .append("  WHEN '05' THEN 'مرداد' WHEN '06' THEN 'شهریور'  WHEN '07' THEN 'مهر' WHEN '08' THEN 'آبان' WHEN '09' THEN 'آذر' WHEN '10' THEN 'دی' ")
                    .append(" WHEN '11' THEN 'بهمن' WHEN '12' THEN 'اسفند' END AS monthname, ")
                    .append("CASE tii.ins WHEN 1 THEN 'اصلی' WHEN 2 THEN 'اصلاحی' WHEN 3 THEN 'ابطالی' ELSE 'اصلی' END AS \"موضوع صورتحساب\", ")
                    .append("CASE tii.inp WHEN 1 THEN 'فروش' WHEN 2 THEN 'فروش نوع دوم' WHEN 7 THEN 'صادرات' ELSE 'فروش' END AS \"الگوی صورتحساب\", ")
                    .append("tii.tinb AS \"شناسه ملی خریدار\", ")
                    .append("tci.title AS \"مشتری\", ")
                    .append("CASE tii.setm WHEN 1 THEN 'نقدی' WHEN 2 THEN 'نسیه' WHEN 3 THEN 'نقدی/نسیه' ELSE 'نقدی' END AS \"نوع تسویه\", ")
                    .append("tii.sstid AS \"شناسه کالا\", tii.sstt AS \"عنوان کالا\", tii.am AS \"تعداد\", ")
                    .append("tmi.TITLE AS \"واحد کالا\", tii.fee AS \"مبلغ واحد\", tii.prdis AS \"مبلغ قبل از تخفیف\", ")
                    .append("tii.dis AS \"مبلغ تخفیف\", tii.adis AS \"مبلغ بعد از تخفیف\", tii.vam AS \"ارزش افزوده\", tii.tsstam AS \"مجموع\" ")
                    .append("FROM TAX_INVOICE_INFO tii ")
                    .append("LEFT JOIN TAX_CUSTOMER_INFO tci ON tci.NATIONALCODE = tii.tinb ")
                    .append("LEFT JOIN TAX_MU_INFO tmi ON tmi.MUCODE = tii.MU");

            if (!filters.isEmpty()) {
                query.append(" WHERE ").append(String.join(" AND ", filters));
            }

            try (Connection conn = H2JDBCUtils.getConnection(); PreparedStatement stmt = conn.prepareStatement(query.toString())) {

                setParameters(stmt, params);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Sales.add(new Sale(rs));
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                ctx.status(500).json("خطا در خواندن اطلاعات: " + e.getMessage());
                return;
            }

            if (Sales.isEmpty()) {
                ctx.status(404).json("هیچ رکوردی با شرایط مشخص‌شده پیدا نشد.");
                return;
            }

            ctx.json(Sales);
        });

        app.get("/salessummary", (Context ctx) -> {
            List<SaleSummary> saleSummary = new ArrayList<>();
            List<String> filters = new ArrayList<>();
            List<Object> params = new ArrayList<>();

            List<String> years = new ArrayList<>();
            years.addAll(ctx.queryParams("maliyear"));
            years.addAll(ctx.queryParams("MALIYEAR"));
            // گرفتن پارامترهای کوئری
            addFilter(filters, params, "taxno", ctx.queryParams("taxno"));
            addFilter(filters, params, "Taxid", ctx.queryParams("taxid"));
            addFilter(filters, params, "maliyear", years);
            addFilter(filters, params, "inno", ctx.queryParams("inno"));
            addFilter(filters, params, "inp", ctx.queryParams("inp"));
            addFilter(filters, params, "ins", ctx.queryParams("ins"));
            addFilter(filters, params, "Indatim", ctx.queryParams("indatim")); // اگر تاریخ بخوای

            StringBuilder query = new StringBuilder()
                    .append("""
                SELECT 
                    Taxid,
                    indatim,
                    inno,
                    irtaxid,
                    CASE INS 
                        WHEN 1 THEN 'اصلی'
                        WHEN 2 THEN 'اصلاحی'
                        WHEN 3 THEN 'ابطالی'
                    END AS INS
                    , """)
                    .append(" SUBSTRING(indatim, 6, 2) AS monthnumber,")
                    .append(" CASE SUBSTRING(indatim, 6, 2) WHEN '01' THEN 'فروردین'  WHEN '02' THEN 'اردیبهشت'  WHEN '03' THEN 'خرداد'  WHEN '04' THEN 'تیر' ")
                    .append("  WHEN '05' THEN 'مرداد' WHEN '06' THEN 'شهریور'  WHEN '07' THEN 'مهر' WHEN '08' THEN 'آبان' WHEN '09' THEN 'آذر' WHEN '10' THEN 'دی' ")
                    .append(" WHEN '11' THEN 'بهمن' WHEN '12' THEN 'اسفند' END AS monthname, ")
                    .append("""
                        tinb,
                        title,
                        tprdis,
                        tdis,
                        tadis,
                        tvam,
                        tbill,
                        maliyear
                        FROM TAX_INVOICE_INFO a
                        LEFT JOIN tax_customer_info b ON a.TINB = b.NATIONALCODE  """);

            if (!filters.isEmpty()) {
                query.append(" WHERE ").append(String.join(" AND ", filters));
            }

            query.append("""
                           GROUP BY Taxid, a.indatim, a.inno,maliyear, a.irtaxid,  a.TINB, a.TPRDIS, a.TDIS, a.TADIS, a.TVAM, a.TBILL, a.INS, b.title
                           ORDER BY CAST(inno AS NUMBER)""");
            try (Connection conn = H2JDBCUtils.getConnection(); PreparedStatement stmt = conn.prepareStatement(query.toString())) {

                setParameters(stmt, params);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        saleSummary.add(new SaleSummary(rs));
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                ctx.status(500).json("خطا در خواندن اطلاعات: " + e.getMessage());
                return;
            }

            if (saleSummary.isEmpty()) {
                ctx.status(404).json("هیچ رکوردی با شرایط مشخص‌شده پیدا نشد.");
                return;
            }

            ctx.json(saleSummary);
        });

        // به تفکیک مشتری
        app.get("/summary", (Context ctx) -> {
            List<Summary> summarys = new ArrayList<>();
            List<String> filters = new ArrayList<>();
            List<Object> params = new ArrayList<>();

            List<String> years = new ArrayList<>();
            years.addAll(ctx.queryParams("maliyear"));
            years.addAll(ctx.queryParams("MALIYEAR"));
            // گرفتن پارامترهای کوئری
            addFilter(filters, params, "tii.taxno", ctx.queryParams("taxno"));
            addFilter(filters, params, "tii.maliyear", years);
            addFilter(filters, params, "tii.inp", ctx.queryParams("inp"));
            addFilter(filters, params, "tii.ins", ctx.queryParams("ins"));

            StringBuilder query = new StringBuilder()
                    .append("SELECT  b.TITLE ,tii.taxno,tii.maliyear,")
                    .append(" b.NATIONALCODE, ")
                    .append(" SUBSTRING(tii.indatim, 6, 2) AS monthnumber,")
                    .append(" CASE SUBSTRING(tii.indatim, 6, 2) WHEN '01' THEN 'فروردین'  WHEN '02' THEN 'اردیبهشت'  WHEN '03' THEN 'خرداد'  WHEN '04' THEN 'تیر' ")
                    .append("  WHEN '05' THEN 'مرداد' WHEN '06' THEN 'شهریور'  WHEN '07' THEN 'مهر' WHEN '08' THEN 'آبان' WHEN '09' THEN 'آذر' WHEN '10' THEN 'دی' ")
                    .append(" WHEN '11' THEN 'بهمن' WHEN '12' THEN 'اسفند' END AS monthname, ")
                    .append(" SUM(ADIS) AS TOTAL_AMOUNT, ")
                    .append(" SUM(VAM) AS TOTAL_VAM, ")
                    .append(" SUM(TSSTAM)  AS TOTAL_BILL, ")
                    .append(" COUNT(DISTINCT INNO) as mycount, ")
                    .append(" CASE ins  WHEN 1 THEN 'اصلی'  WHEN 2 THEN 'اصلاحی'  WHEN 3 THEN 'ابطالی'  END AS institle,")
                    .append("""
                        ROUND(
                        (SUM(ADIS) * 100.0) / SUM(SUM(ADIS)) OVER (), 
                         3
                        )||'%' AS percent_of_total_sale """)
                    .append(" FROM  tax_invoice_info tii ")
                    .append(" LEFT JOIN tax_customer_info b ON b.NATIONALCODE = tii.TINb ");

            if (!filters.isEmpty()) {
                query.append(" WHERE ").append(String.join(" AND ", filters));
            }
            // Group By 
            query.append(" Group by  b.title, b.nationalcode,taxno,maliyear,inp,ins,tii.indatim Order By Sum(Adis) desc");
            try (Connection conn = H2JDBCUtils.getConnection(); PreparedStatement stmt = conn.prepareStatement(query.toString())) {

                setParameters(stmt, params);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        summarys.add(new Summary(rs));
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                ctx.status(500).json("خطا در خواندن اطلاعات: " + e.getMessage());
                return;
            }

            if (summarys.isEmpty()) {
                ctx.status(404).json("هیچ رکوردی با شرایط مشخص‌شده پیدا نشد.");
                return;
            }

            ctx.json(summarys);
        });

        app.get("/sstid", (Context ctx) -> {
            List<Sstid> Sstids = new ArrayList<>();
            List<String> filters = new ArrayList<>();
            List<Object> params = new ArrayList<>();

            List<String> years = new ArrayList<>();
            years.addAll(ctx.queryParams("maliyear"));
            years.addAll(ctx.queryParams("MALIYEAR"));
            // گرفتن پارامترهای کوئری
            addFilter(filters, params, "taxno", ctx.queryParams("taxno"));
            addFilter(filters, params, "maliyear", years);
            addFilter(filters, params, "inp", ctx.queryParams("inp"));
            addFilter(filters, params, "ins", ctx.queryParams("ins"));

            StringBuilder query = new StringBuilder()
                    .append("SELECT  a.maliyear,")
                    .append(" CASE ins  WHEN 1 THEN 'اصلی'  WHEN 2 THEN 'اصلاحی'  WHEN 3 THEN 'ابطالی'  END AS ins,")
                    .append(" SUBSTRING(indatim, 6, 2) AS monthnumber,")
                    .append(" CASE SUBSTRING(indatim, 6, 2) WHEN '01' THEN 'فروردین'  WHEN '02' THEN 'اردیبهشت'  WHEN '03' THEN 'خرداد'  WHEN '04' THEN 'تیر' ")
                    .append("  WHEN '05' THEN 'مرداد' WHEN '06' THEN 'شهریور'  WHEN '07' THEN 'مهر' WHEN '08' THEN 'آبان' WHEN '09' THEN 'آذر' WHEN '10' THEN 'دی' ")
                    .append(" WHEN '11' THEN 'بهمن' WHEN '12' THEN 'اسفند' END AS monthname, ")
                    .append(" a.Sstid, a.Sstt, ")
                    .append(" SUM(a.am) AS am,")
                    .append(" SUM(a.adis) AS adis,")
                    .append("""
                    COUNT(DISTINCT a.INNO) AS mycount,
                    CONCAT(
                        ROUND(
                            (SUM(a.am) * 100.0) / SUM(SUM(a.am)) OVER (), 
                            3
                        ), '%'
                    ) AS percent_of_total_sale
                  """)
                    .append("FROM tax_invoice_info a ")
                    .append(" LEFT JOIN tax_customer_info b ON b.NATIONALCODE = a.TINb ");
            if (!filters.isEmpty()) {
                query.append(" WHERE ").append(String.join(" AND ", filters));
            }
            // Group By 
            query.append(" GROUP BY   a.maliyear, ins,indatim,a.Sstid,a.Sstt Order By sum(am) desc,Sum(a.adis) asc");
            try (Connection conn = H2JDBCUtils.getConnection(); PreparedStatement stmt = conn.prepareStatement(query.toString())) {
                setParameters(stmt, params);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Sstids.add(new Sstid(rs));
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                ctx.status(500).json("خطا در خواندن اطلاعات: " + e.getMessage());
                return;
            }

            if (Sstids.isEmpty()) {
                ctx.status(404).json("هیچ رکوردی با شرایط مشخص‌شده پیدا نشد.");
                return;
            }

            ctx.json(Sstids);
        });

    }
}
