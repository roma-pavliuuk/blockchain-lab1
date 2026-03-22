package edu.pzks;

import edu.pzks.service.MemberService;
import edu.pzks.service.ReportService;
import edu.pzks.service.TransactionService;
import edu.pzks.util.JpaUtil;


public class Main {
    public static void main(String[] args) {
        MemberService     memberService     = new MemberService();
        TransactionService txService        = new TransactionService();
        ReportService     reportService     = new ReportService();

        try {
            System.out.println("\nРЕЄСТРАЦІЯ УЧАСНИКІВ");
            String aliceId = memberService.register("Alice",  100.0, false);
            String bobId   = memberService.register("Bob",     50.0, false);
            String carolId = memberService.register("Carol",  200.0, false);
            String minerId = memberService.register("MinerX",   0.0, true);

            reportService.printMembers();

            System.out.println("\nТРАНЗАКЦІЇ");

            long tx1 = txService.makeTransaction(aliceId, bobId, 30.0);
            if (tx1 > 0) txService.approveTransaction(tx1, minerId);

            long tx2 = txService.makeTransaction(carolId, aliceId, 50.0);
            if (tx2 > 0) txService.approveTransaction(tx2, minerId);

            long tx3 = txService.makeTransaction(bobId, carolId, 15.0);
            if (tx3 > 0) txService.approveTransaction(tx3, minerId);

            System.out.println("\nФІНАЛЬНИЙ ЗВІТ");
            reportService.printMembers();
            reportService.printTransactions();
            reportService.printBlockChain();

            System.out.println("Лабораторна робота №1 виконана успішно!");

        } catch (Exception e) {
            System.err.println("Помилка: " + e.getMessage());
            e.printStackTrace();
        } finally {
            JpaUtil.close();
        }
    }
}